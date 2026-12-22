package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.SubtitlesHud;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.portal.PortalSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SubtitlesHud.class)
public class SubtitlesPortalMixin {
    @ModifyExpressionValue(method = "onSoundPlayed", at = @At(value = "NEW", target = "(DDD)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d bidencraft$pointAtPortal(Vec3d pos, @Local(argsOnly = true) float range) {
        if (Float.isInfinite(range)) return pos;
        return PortalSounds.apparentPosition(MinecraftClient.getInstance().getSoundManager().getListenerTransform().position(), pos, range);
    }
}
