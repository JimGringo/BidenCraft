package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.Camera;
import net.minecraft.client.sound.Channel;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundListener;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.TickableSoundInstance;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.portal.PortalSounds;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SoundSystem.class)
public class SoundSystemPortalMixin {
    @Shadow
    private boolean started;

    @Shadow
    @Final
    private SoundListener listener;

    @Shadow
    @Final
    private Map<SoundInstance, Channel.SourceManager> sources;

    @ModifyExpressionValue(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
            at = @At(value = "NEW", target = "(DDD)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d bidencraft$playThroughPortals(Vec3d pos, @Local(argsOnly = true) SoundInstance sound) {
        return PortalSounds.place(sound, this.listener.getTransform().position(), pos);
    }

    @ModifyExpressionValue(method = "tick()V", at = @At(value = "NEW", target = "(DDD)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d bidencraft$moveThroughPortals(Vec3d pos, @Local TickableSoundInstance sound) {
        return PortalSounds.place(sound, this.listener.getTransform().position(), pos);
    }

    @Inject(method = "updateListenerPosition", at = @At("TAIL"))
    private void bidencraft$followListener(Camera camera, CallbackInfo ci) {
        if (this.started && camera.isReady()) PortalSounds.follow(this.sources, camera.getCameraPos());
    }
}
