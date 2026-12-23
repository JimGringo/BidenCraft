package net.thog.bidencraft.portal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class PortalReach {
    private static final double SURFACE = 0.001;

    public static List<PortalEntity> findNear(World world, Box box) {
        return world.getEntitiesByClass(PortalEntity.class, box, portal -> true);
    }

    @Nullable
    public static PortalEntity findCrossed(World world, Vec3d from, Vec3d to) {
        PortalEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (PortalEntity portal : findNear(world, new Box(from, to).expand(0.1))) {
            if (!portal.isCrossedBy(from, to)) continue;
            double distance = from.squaredDistanceTo(portal.crossingPoint(from, to));
            if (distance < nearestDistance) {
                nearest = portal;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    public static boolean isInFrontOf(PortalEntity portal, HitResult hit, Vec3d from, Vec3d to) {
        return hit.getType() != HitResult.Type.MISS
                && portal.distanceInFront(hit.getPos()) > SURFACE
                && from.squaredDistanceTo(hit.getPos()) < from.squaredDistanceTo(portal.crossingPoint(from, to));
    }

    public static BlockHitResult raycast(World world, Vec3d from, Vec3d to, BlockHitResult direct, BiFunction<Vec3d, Vec3d, BlockHitResult> raycast) {
        PortalEntity portal = findCrossed(world, from, to);
        if (portal == null || isInFrontOf(portal, direct, from, to)) return direct;
        PortalTransform transform = portal.getTransform();
        return raycast.apply(exitPoint(portal, from, to), transform.position(to));
    }

    public static Vec3d exitPoint(PortalEntity portal, Vec3d from, Vec3d to) {
        return portal.getTransform().position(portal.crossingPoint(from, to)).offset(portal.getDestinationFacing(), SURFACE);
    }

    public static boolean canReach(PlayerEntity player, BlockPos pos, double range) {
        Vec3d eye = player.getEyePos();
        Box block = new Box(pos);
        for (PortalEntity portal : findNear(player.getEntityWorld(), Box.of(eye, range * 2.0, range * 2.0, range * 2.0))) {
            if (portal.distanceInFront(eye) >= 0.0
                    && block.squaredMagnitude(portal.getTransform().position(eye)) < range * range) return true;
        }
        return false;
    }

    public static <T> T facingThrough(PlayerEntity player, Vec3d hit, Supplier<T> action) {
        PortalEntity portal = findLookedThrough(player, hit);
        float turn = portal == null ? 0.0F : portal.getTransform().yawOffset();
        if (turn == 0.0F) return action.get();

        float yaw = player.getYaw();
        float headYaw = player.getHeadYaw();
        player.setYaw(yaw + turn);
        player.setHeadYaw(headYaw + turn);
        try {
            return action.get();
        } finally {
            if (player.getYaw() == yaw + turn) player.setYaw(yaw);
            if (player.getHeadYaw() == headYaw + turn) player.setHeadYaw(headYaw);
        }
    }

    @Nullable
    private static PortalEntity findLookedThrough(Entity entity, Vec3d hit) {
        Vec3d eye = entity.getEyePos();
        Vec3d look = entity.getRotationVector();
        PortalEntity best = null;
        double bestAlignment = hit.subtract(eye).normalize().dotProduct(look);
        for (PortalEntity portal : findNear(entity.getEntityWorld(), Box.of(eye, 16.0, 16.0, 16.0))) {
            Vec3d seen = portal.getTransform().inverse().position(hit);
            if (!portal.isCrossedBy(eye, seen.offset(portal.getFacing(), -0.01))) continue;
            double alignment = seen.subtract(eye).normalize().dotProduct(look);
            if (alignment > bestAlignment) {
                best = portal;
                bestAlignment = alignment;
            }
        }
        return best;
    }
}
