package net.thog.bidencraft.client.portal;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalReach;
import net.thog.bidencraft.portal.PortalTransform;
import org.jspecify.annotations.Nullable;

public class PortalAim {
    @Nullable
    private static PortalEntity portal;

    @Nullable
    public static PortalEntity getPortal() {
        return portal;
    }

    public static HitResult update(ClientPlayerEntity player, Entity camera, float tickProgress, HitResult direct) {
        Vec3d eye = camera.getCameraPosVec(tickProgress);
        Vec3d look = camera.getRotationVec(tickProgress);
        Vec3d end = eye.add(look.multiply(player.getBlockInteractionRange()));
        portal = PortalReach.findCrossed(player.getEntityWorld(), eye, end);
        if (portal == null) return direct;
        if (PortalReach.isInFrontOf(portal, direct, eye, end)) {
            portal = null;
            return direct;
        }

        PortalTransform transform = portal.getTransform();
        Vec3d from = transform.position(portal.crossingPoint(eye, end));
        Vec3d to = transform.position(end);
        BlockHitResult hit = player.getEntityWorld().raycast(
                new RaycastContext(from, to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, camera));
        boolean blocked = ProjectileUtil.raycast(camera, from, hit.getPos(), new Box(from, hit.getPos()).expand(1.0),
                EntityPredicates.CAN_HIT, from.squaredDistanceTo(hit.getPos())) != null;
        if (!blocked) return hit;
        Vec3d direction = to.subtract(from);
        return BlockHitResult.createMissed(to, Direction.getFacing(direction), BlockPos.ofFloored(to));
    }
}
