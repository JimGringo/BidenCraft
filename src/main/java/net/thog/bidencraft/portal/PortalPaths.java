package net.thog.bidencraft.portal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PortalPaths {
    private static final double EDGE = 0.01;
    private static final double STEP_THROUGH = 0.4;
    private static final double JUMP_DISTANCE = 3.0;
    private static final float STOP_IN_OPENING_DISTANCE = 1.5F;
    private static final float CROSSING_COST = 0.1F;

    public interface NodeSource {
        PathNode bidencraft$getNode(int x, int y, int z);

        PathNodeType bidencraft$getType(int x, int y, int z, MobEntity mob);
    }

    @Nullable
    public static Vec3d seenThroughPortal(Entity entity, @Nullable Vec3d target) {
        if (target == null) return null;
        Vec3d from = entity.getEntityPos().add(0.0, entity.getHeight() / 2.0, 0.0);
        PortalEntity portal = PortalReach.findCrossed(entity.getEntityWorld(), from, new Vec3d(target.x, from.y, target.z));
        return portal == null ? target : portal.getTransform().position(target);
    }

    public static int connect(List<PortalEntity> portals, MobEntity mob, NodeSource source, PathNode[] successors, PathNode node, int count) {
        Vec3d center = center(node, mob);
        for (PortalEntity portal : portals) {
            double inFront = portal.distanceInFront(center);
            if (inFront < -EDGE || inFront >= 1.0 - EDGE || !portal.isWithinFrame(center, EDGE)) continue;
            boolean inOpening = inFront <= EDGE;
            if (inOpening && !cameFromFront(portal, node, mob)) continue;

            int kept = 0;
            for (int i = 0; i < count; i++) {
                if (portal.distanceInFront(center(successors[i], mob)) >= -EDGE) successors[kept++] = successors[i];
            }
            count = kept;

            Vec3d exit = portal.getTransform().position(inOpening ? center : center.offset(portal.getFacing(), -1.0));
            double half = halfSize(mob);
            int x = (int) Math.round(exit.x - half);
            int y = MathHelper.floor(exit.y + EDGE);
            int z = (int) Math.round(exit.z - half);
            PathNode exitNode = source.bidencraft$getNode(x, y, z);
            PathNodeType type = source.bidencraft$getType(x, y, z, mob);
            float penalty = mob.getPathfindingPenalty(type);
            if (exitNode.visited || type == PathNodeType.BLOCKED || penalty < 0.0F || count == successors.length) continue;
            exitNode.type = type;
            exitNode.penalty = Math.max(exitNode.penalty, penalty);
            successors[count++] = exitNode;
        }
        return count;
    }

    public static float distance(List<PortalEntity> portals, MobEntity mob, PathNode from, PathNode to, float direct) {
        float shortest = direct;
        for (PortalEntity portal : portals) {
            Vec3d start = center(from, mob);
            Vec3d end = center(to, mob);
            Vec3d out = end.subtract(portal.getDestinationCenter());
            if (portal.distanceInFront(start) < -EDGE
                    || out.dotProduct(Vec3d.of(portal.getDestinationFacing().getVector())) < -EDGE) continue;
            shortest = Math.min(shortest, (float) portal.getTransform().position(start).distanceTo(end) + CROSSING_COST);
        }
        return shortest;
    }

    public static boolean canStopAt(List<PortalEntity> portals, MobEntity mob, PathNode node, float targetDistance, float followRange) {
        if (targetDistance <= STOP_IN_OPENING_DISTANCE) return true;
        Vec3d center = center(node, mob);
        if (!center.isInRange(mob.getEntityPos(), followRange)) return true;
        for (PortalEntity portal : portals) {
            if (Math.abs(portal.distanceInFront(center)) < 1.0 - EDGE && portal.isWithinFrame(center, EDGE)) return false;
        }
        return true;
    }

    public static Vec3d steer(Path path, Entity entity, Vec3d target) {
        int index = path.getCurrentNodeIndex();
        if (index == 0) return target;
        Vec3d previous = path.getNodePosition(entity, index - 1);
        if (previous.isInRange(target, JUMP_DISTANCE)
                || entity.squaredDistanceTo(target) < entity.squaredDistanceTo(previous)) return target;

        for (PortalEntity portal : PortalReach.findNear(entity.getEntityWorld(), new Box(previous, previous).expand(2.0))) {
            if (portal.distanceInFront(previous) < -EDGE || !portal.getTransform().position(previous).isInRange(target, 1.5)) continue;
            Vec3d seen = portal.getTransform().inverse().position(target);
            return seen.offset(portal.getFacing(), -STEP_THROUGH - portal.distanceInFront(seen));
        }
        return target;
    }

    public static void crossed(MobEntity mob) {
        EntityNavigation navigation = mob.getNavigation();
        Path path = navigation.getCurrentPath();
        if (path == null || path.isFinished()) return;

        int last = Math.min(path.getCurrentNodeIndex() + 1, path.getLength() - 1);
        for (int i = path.getCurrentNodeIndex(); i <= last; i++) {
            if (!path.getNodePosition(mob, i).isInRange(mob.getEntityPos(), 1.5)) continue;
            path.setCurrentNodeIndex(i);
            if (path.reachesTarget()) return;
            break;
        }
        navigation.recalculatePath();
    }

    private static boolean cameFromFront(PortalEntity portal, PathNode node, MobEntity mob) {
        for (PathNode previous = node.previous; previous != null; previous = previous.previous) {
            Vec3d center = center(previous, mob);
            if (!center.isInRange(center(node, mob), JUMP_DISTANCE + portal.getPortalWidth())) return true;
            double inFront = portal.distanceInFront(center);
            if (Math.abs(inFront) > EDGE) return inFront > 0.0;
        }
        return portal.distanceInFront(mob.getEntityPos()) >= 0.0;
    }

    private static Vec3d center(PathNode node, MobEntity mob) {
        double half = halfSize(mob);
        return new Vec3d(node.x + half, node.y, node.z + half);
    }

    private static double halfSize(MobEntity mob) {
        return (int) (mob.getWidth() + 1.0F) * 0.5;
    }
}
