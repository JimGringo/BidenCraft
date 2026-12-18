package net.thog.bidencraft.portal;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public record PortalCrossPayload(int portalId) implements CustomPayload {
    public static final Id<PortalCrossPayload> ID = new Id<>(Identifier.of(BidenCraft.MOD_ID, "portal_cross"));
    public static final PacketCodec<RegistryByteBuf, PortalCrossPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, PortalCrossPayload::portalId, PortalCrossPayload::new);

    @Override
    public Id<PortalCrossPayload> getId() {
        return ID;
    }
}
