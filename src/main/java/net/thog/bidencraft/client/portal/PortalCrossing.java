package net.thog.bidencraft.client.portal;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalCrossPayload;
import net.thog.bidencraft.portal.PortalEntity;
import org.jspecify.annotations.Nullable;

public class PortalCrossing {
    private static final double MAX_STEP = 8.0;

    @Nullable
    private static Vec3d previousEye;
    @Nullable
    private static ClientWorld previousWorld;

    public static void reset() {
        previousEye = null;
        previousWorld = null;
    }

    public static boolean update(ClientPlayerEntity player, ClientWorld world, Vec3d eye) {
        PortalEntity portal = null;
        if (previousEye != null && previousWorld == world && !player.hasVehicle()
                && previousEye.squaredDistanceTo(eye) < MAX_STEP * MAX_STEP) {
            portal = findCrossed(world, previousEye, eye);
            if (portal != null) {
                eye = portal.getTransform().position(eye);
                cross(player, portal);
            }
        }
        previousEye = eye;
        previousWorld = world;
        return portal != null;
    }

    @Nullable
    private static PortalEntity findCrossed(ClientWorld world, Vec3d from, Vec3d to) {
        for (Entity entity : world.getEntities()) {
            if (entity instanceof PortalEntity portal && portal.isCrossedBy(from, to)) return portal;
        }
        return null;
    }

    private static void cross(ClientPlayerEntity player, PortalEntity portal) {
        PortalBodies.carry(player, portal);
        PortalViewStates.crossed(portal.getUuid());
        PortalSky.crossed(portal.getTransform().quarterTurns());
        PortalSounds.crossed(portal);
        float yawOffset = portal.getTransform().yawOffset();
        player.renderYaw += yawOffset;
        player.lastRenderYaw += yawOffset;

        ClientPlayNetworking.send(new PortalCrossPayload(portal.getId()));
    }
}
