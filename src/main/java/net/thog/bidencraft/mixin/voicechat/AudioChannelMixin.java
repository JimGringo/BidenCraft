package net.thog.bidencraft.mixin.voicechat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.maxhenkel.voicechat.integration.freecam.FreecamUtil;
import de.maxhenkel.voicechat.voice.client.AudioChannel;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.common.LocationSoundPacket;
import de.maxhenkel.voicechat.voice.common.PlayerSoundPacket;
import de.maxhenkel.voicechat.voice.common.SoundPacket;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.portal.PortalSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = AudioChannel.class, remap = false)
public class AudioChannelMixin {
    @ModifyVariable(method = "writeToSpeaker", at = @At("HEAD"), argsOnly = true)
    private SoundPacket<?> bidencraft$hearLocationThroughPortals(SoundPacket<?> packet) {
        if (!(packet instanceof LocationSoundPacket sound)) return packet;
        return new LocationSoundPacket(sound.getChannelId(), sound.getSender(), bidencraft$apparentPosition(sound.getLocation(), sound.getDistance()),
                sound.getData(), sound.getSequenceNumber(), sound.getDistance(), sound.getCategory());
    }

    @ModifyExpressionValue(method = "writeToSpeaker", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getEyePos()Lnet/minecraft/util/math/Vec3d;", remap = true))
    private Vec3d bidencraft$hearPlayerThroughPortals(Vec3d pos, @Local(argsOnly = true) SoundPacket<?> packet) {
        return packet instanceof PlayerSoundPacket voice ? bidencraft$apparentPosition(pos, voice.getDistance()) : pos;
    }

    @Unique
    private static Vec3d bidencraft$apparentPosition(Vec3d pos, float range) {
        return PortalSounds.apparentPosition(FreecamUtil.getReferencePoint(ClientManager.getCameraState()), pos, range);
    }
}
