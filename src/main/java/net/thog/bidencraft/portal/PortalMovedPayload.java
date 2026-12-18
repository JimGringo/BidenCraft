package net.thog.bidencraft.portal;

import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.BidenCraft;

public record PortalMovedPayload(int entityId, int portalId, Vec3d position, Vec3d velocity, float yaw, float pitch) implements CustomPayload {
    public static final Id<PortalMovedPayload> ID = new Id<>(Identifier.of(BidenCraft.MOD_ID, "portal_moved"));
    public static final PacketCodec<RegistryByteBuf, PortalMovedPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, PortalMovedPayload::entityId,
            PacketCodecs.VAR_INT, PortalMovedPayload::portalId,
            Vec3d.PACKET_CODEC, PortalMovedPayload::position,
            Vec3d.PACKET_CODEC, PortalMovedPayload::velocity,
            PacketCodecs.FLOAT, PortalMovedPayload::yaw,
            PacketCodecs.FLOAT, PortalMovedPayload::pitch,
            PortalMovedPayload::new);

    public static PortalMovedPayload of(Entity entity, PortalEntity portal) {
        return new PortalMovedPayload(entity.getId(), portal.getId(), entity.getEntityPos(), entity.getVelocity(), entity.getYaw(), entity.getPitch());
    }

    @Override
    public Id<PortalMovedPayload> getId() {
        return ID;
    }
}
