package net.thog.bidencraft.mixin.voicechat;

import com.llamalad7.mixinextras.sugar.Local;
import de.maxhenkel.voicechat.voice.common.LocationSoundPacket;
import de.maxhenkel.voicechat.voice.common.PlayerSoundPacket;
import de.maxhenkel.voicechat.voice.common.SoundPacket;
import de.maxhenkel.voicechat.voice.server.Server;
import net.minecraft.server.network.ServerPlayerEntity;
import net.thog.bidencraft.portal.PortalHearing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = Server.class, remap = false)
public class ServerMixin {
    @Unique
    private static final long bidencraft$LOADING_TIME = 1000L;

    @Unique
    private final Map<UUID, Map<UUID, Long>> bidencraft$lastUnseen = new ConcurrentHashMap<>();

    @ModifyVariable(method = "sendSoundPacket", at = @At("HEAD"), argsOnly = true)
    private SoundPacket<?> bidencraft$locateUnseenSpeaker(SoundPacket<?> packet, @Local(argsOnly = true, ordinal = 0) ServerPlayerEntity sender,
                                                          @Local(argsOnly = true, ordinal = 1) ServerPlayerEntity receiver) {
        if (sender == null || !(packet instanceof PlayerSoundPacket voice) || bidencraft$hasLoaded(receiver, sender)) return packet;
        return new LocationSoundPacket(voice.getChannelId(), voice.getSender(), sender.getEyePos(), voice.getData(),
                voice.getSequenceNumber(), voice.getDistance(), voice.getCategory());
    }

    @Unique
    private boolean bidencraft$hasLoaded(ServerPlayerEntity receiver, ServerPlayerEntity sender) {
        long now = System.currentTimeMillis();
        if (!PortalHearing.isLoadedFor(receiver, sender)) {
            bidencraft$lastUnseen.computeIfAbsent(receiver.getUuid(), id -> new ConcurrentHashMap<>()).put(sender.getUuid(), now);
            return false;
        }
        Map<UUID, Long> unseen = bidencraft$lastUnseen.get(receiver.getUuid());
        Long last = unseen == null ? null : unseen.get(sender.getUuid());
        if (last == null) return true;
        if (now - last < bidencraft$LOADING_TIME) return false;
        unseen.remove(sender.getUuid());
        return true;
    }
}
