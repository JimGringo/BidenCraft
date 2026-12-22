package net.thog.bidencraft.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.thog.bidencraft.portal.PortalHearing;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PlayerManager.class)
public class PlayerManagerPortalMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @Inject(method = "sendToAround", at = @At("TAIL"))
    private void bidencraft$sendThroughPortals(@Nullable PlayerEntity except, double x, double y, double z, double distance,
                                               RegistryKey<World> worldKey, Packet<?> packet, CallbackInfo ci) {
        if (!(packet instanceof PlaySoundS2CPacket || packet instanceof PlaySoundFromEntityS2CPacket || packet instanceof WorldEventS2CPacket)) return;
        ServerWorld world = this.server.getWorld(worldKey);
        if (world == null) return;
        List<PortalHearing.Opening> openings = PortalHearing.getOpenings(world);
        if (openings.isEmpty()) return;

        Vec3d pos = new Vec3d(x, y, z);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player == except || player.getEntityPos().squaredDistanceTo(pos) < distance * distance) continue;
            if (!PortalHearing.canHear(openings, player.getEntityPos(), pos, distance)) continue;
            player.networkHandler.sendPacket(bidencraft$locateUnseenEntity(packet, player, world, pos));
        }
    }

    @Unique
    private static Packet<?> bidencraft$locateUnseenEntity(Packet<?> packet, ServerPlayerEntity player, ServerWorld world, Vec3d pos) {
        if (!(packet instanceof PlaySoundFromEntityS2CPacket sound)) return packet;
        Entity entity = world.getEntityById(sound.getEntityId());
        if (entity != null && PortalHearing.isLoadedFor(player, entity)) return packet;
        return new PlaySoundS2CPacket(sound.getSound(), sound.getCategory(), pos.x, pos.y, pos.z, sound.getVolume(), sound.getPitch(), sound.getSeed());
    }
}
