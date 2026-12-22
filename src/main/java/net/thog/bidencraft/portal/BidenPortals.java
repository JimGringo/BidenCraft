package net.thog.bidencraft.portal;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public class BidenPortals {
    private static final double MAX_CROSSING_DISTANCE = 3.0;

    private static final RegistryKey<EntityType<?>> PORTAL_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BidenCraft.MOD_ID, "portal"));

    public static final EntityType<PortalEntity> PORTAL = Registry.register(
            Registries.ENTITY_TYPE,
            PORTAL_KEY,
            EntityType.Builder.<PortalEntity>create(PortalEntity::new, SpawnGroup.MISC)
                    .dimensions(1.0F, 2.0F)
                    .makeFireImmune()
                    .maxTrackingRange(16)
                    .trackingTickInterval(20)
                    .build(PORTAL_KEY)
    );

    public static void registerPortals() {
        PortalHearing.register();
        PayloadTypeRegistry.playC2S().register(PortalCrossPayload.ID, PortalCrossPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PortalMovedPayload.ID, PortalMovedPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PortalCrossPayload.ID,
                (payload, context) -> crossPortal(context.player(), payload.portalId()));
    }

    private static void crossPortal(ServerPlayerEntity player, int portalId) {
        if (player.getEntityWorld().getEntityById(portalId) instanceof PortalEntity portal && canCross(player, portal)) {
            portal.moveThrough(player);
            player.networkHandler.syncWithPlayerPosition();
            player.getEntityWorld().getChunkManager().updatePosition(player);
        } else {
            player.networkHandler.requestTeleport(player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
        }
    }

    private static boolean canCross(ServerPlayerEntity player, PortalEntity portal) {
        return player.isAlive() && !player.hasVehicle()
                && Math.abs(portal.distanceInFront(player.getEntityPos())) <= MAX_CROSSING_DISTANCE
                && portal.isWithinFrame(player.getEyePos(), 1.0);
    }
}
