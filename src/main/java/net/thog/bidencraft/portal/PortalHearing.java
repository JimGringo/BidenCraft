package net.thog.bidencraft.portal;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PortalHearing {
    private static final int MAX_PORTALS = 3;
    private static final int SWEEPS = 24;
    private static final int REFRESH_TICKS = 5;

    private static final Map<RegistryKey<World>, List<Opening>> OPENINGS = new ConcurrentHashMap<>();

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getTime() % REFRESH_TICKS == 0 || !OPENINGS.containsKey(world.getRegistryKey())) {
                OPENINGS.put(world.getRegistryKey(), findOpenings(world.iterateEntities()));
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> OPENINGS.clear());
    }

    public static List<Opening> getOpenings(ServerWorld world) {
        return OPENINGS.getOrDefault(world.getRegistryKey(), List.of());
    }

    public static boolean isLoadedFor(ServerPlayerEntity player, Entity entity) {
        MinecraftServer server = player.getEntityWorld().getServer();
        int chunks = Math.min(player.getViewDistance(), server.getPlayerManager().getViewDistance());
        int tracked = server.adjustTrackingDistance(entity.getType().getMaxTrackDistance() * 16);
        double range = Math.min(chunks * 16, tracked) - 16.0;
        return player.getEntityPos().subtract(entity.getEntityPos()).horizontalLengthSquared() < range * range;
    }

    public static List<Opening> findOpenings(Iterable<Entity> entities) {
        List<Opening> openings = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity instanceof PortalEntity portal && !portal.isRemoved()) openings.add(Opening.of(portal));
        }
        return List.copyOf(openings);
    }

    public static boolean canHear(List<Opening> openings, Vec3d listener, Vec3d source, double range) {
        return !openings.isEmpty() && new Search(openings, listener, source, range).run() != null;
    }

    public static Vec3d apparentPosition(List<Opening> openings, Vec3d listener, Vec3d source, double range) {
        if (openings.isEmpty()) return source;
        Vec3d heard = new Search(openings, listener, source, Math.min(range, listener.distanceTo(source))).run();
        return heard == null ? source : heard;
    }

    public record Opening(Vec3d base, Vec3d normal, Vec3d right, double halfWidth, double height,
                          PortalTransform transform, Vec3d exit, Vec3d exitNormal) {

        public static Opening of(PortalEntity portal) {
            Direction facing = portal.getFacing();
            return new Opening(portal.getEntityPos(), Vec3d.of(facing.getVector()),
                    Vec3d.of(PortalTransform.right(facing).getVector()), portal.getPortalWidth() / 2.0, portal.getPortalHeight(),
                    portal.getTransform(), portal.getDestinationCenter(), Vec3d.of(portal.getDestinationFacing().getVector()));
        }

        public Opening reversed() {
            return new Opening(exit, exitNormal, new Vec3d(exitNormal.z, 0.0, -exitNormal.x), halfWidth, height,
                    transform.inverse(), base, normal);
        }

        public boolean isSameAs(Opening other) {
            return base.squaredDistanceTo(other.base) < 0.01 && normal.dotProduct(other.normal) > 0.5;
        }

        Opening movedBy(PortalTransform moved) {
            return new Opening(moved.position(base), moved.direction(normal), moved.direction(right), halfWidth, height,
                    transform, exit, exitNormal);
        }

        boolean leadsTo(Opening other) {
            return exit.squaredDistanceTo(other.base) < 0.01 && exitNormal.dotProduct(other.normal) > 0.5;
        }

        Vec3d at(double sideways, double up) {
            return base.add(right.multiply(sideways)).add(0.0, up, 0.0);
        }

        Vec3d closestTo(Vec3d pos) {
            Vec3d offset = pos.subtract(base);
            return at(Math.clamp(offset.dotProduct(right), -halfWidth, halfWidth), Math.clamp(offset.y, 0.0, height));
        }

        Vec3d shortestCrossing(Vec3d from, Vec3d to) {
            double before = from.subtract(base).dotProduct(normal);
            double after = to.subtract(base).dotProduct(normal);
            if (before >= 0.0 && after <= 0.0 && before - after > 1.0E-6) {
                Vec3d crossing = from.lerp(to, before / (before - after));
                if (closestTo(crossing).squaredDistanceTo(crossing) < 1.0E-8) return crossing;
            }

            Vec3d[] corners = {at(-halfWidth, 0.0), at(halfWidth, 0.0), at(halfWidth, height), at(-halfWidth, height)};
            Vec3d best = null;
            double bestLength = Double.MAX_VALUE;
            for (int i = 0; i < corners.length; i++) {
                Vec3d point = shortestAround(corners[i], corners[(i + 1) % corners.length], from, to);
                double length = from.distanceTo(point) + point.distanceTo(to);
                if (length < bestLength) {
                    best = point;
                    bestLength = length;
                }
            }
            return best;
        }

        private static Vec3d shortestAround(Vec3d start, Vec3d end, Vec3d from, Vec3d to) {
            Vec3d edge = end.subtract(start);
            double lengthSquared = edge.lengthSquared();
            double fromAlong = from.subtract(start).dotProduct(edge) / lengthSquared;
            double toAlong = to.subtract(start).dotProduct(edge) / lengthSquared;
            double fromAway = from.distanceTo(start.lerp(end, fromAlong));
            double toAway = to.distanceTo(start.lerp(end, toAlong));
            double away = fromAway + toAway;
            double along = away < 1.0E-6 ? fromAlong : (fromAlong * toAway + toAlong * fromAway) / away;
            return start.lerp(end, Math.clamp(along, 0.0, 1.0));
        }
    }

    private static class Search {
        private final List<Opening> openings;
        private final Vec3d listener;
        private final Vec3d source;
        private double shortest;
        private Vec3d heard;

        Search(List<Opening> openings, Vec3d listener, Vec3d source, double range) {
            this.openings = openings;
            this.listener = listener;
            this.source = source;
            this.shortest = range;
        }

        Vec3d run() {
            search(listener, List.of(), List.of(), null);
            return heard;
        }

        private void search(Vec3d from, List<Opening> passed, List<PortalTransform> turns, Opening last) {
            for (Opening opening : openings) {
                if (last != null && last.leadsTo(opening)) continue;
                if (opening.closestTo(from).distanceTo(from) >= shortest) continue;

                PortalTransform transform = opening.transform();
                Vec3d moved = transform.position(from);
                List<Opening> route = new ArrayList<>(passed.size() + 1);
                for (Opening earlier : passed) route.add(earlier.movedBy(transform));
                route.add(opening.movedBy(transform));
                List<PortalTransform> path = new ArrayList<>(turns);
                path.add(transform);

                if (moved.distanceTo(source) < shortest) measure(moved, route, path);
                if (route.size() < MAX_PORTALS) search(moved, route, path, opening);
            }
        }

        private void measure(Vec3d from, List<Opening> route, List<PortalTransform> path) {
            int count = route.size();
            Vec3d[] points = new Vec3d[count + 2];
            points[0] = from;
            points[count + 1] = source;
            for (int i = 0; i < count; i++) points[i + 1] = route.get(i).closestTo(from);

            for (int sweep = 0; sweep < SWEEPS; sweep++) {
                double change = 0.0;
                for (int i = 1; i <= count; i++) {
                    Vec3d point = route.get(i - 1).shortestCrossing(points[i - 1], points[i + 1]);
                    change += point.squaredDistanceTo(points[i]);
                    points[i] = point;
                }
                if (count == 1 || change < 1.0E-8) break;
            }

            double length = 0.0;
            for (int i = 0; i <= count; i++) length += points[i].distanceTo(points[i + 1]);
            if (length >= shortest) return;

            shortest = length;
            Vec3d toOpening = points[1].subtract(from);
            Vec3d position = length - from.distanceTo(source) < 1.0E-3 || toOpening.lengthSquared() < 1.0E-6
                    ? source : from.add(toOpening.normalize().multiply(length));
            for (int i = path.size() - 1; i >= 0; i--) position = path.get(i).inverse().position(position);
            heard = position;
        }
    }
}
