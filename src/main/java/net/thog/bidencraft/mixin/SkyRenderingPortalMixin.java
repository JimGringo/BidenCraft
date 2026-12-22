package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.thog.bidencraft.client.portal.PortalShaders;
import net.thog.bidencraft.client.portal.PortalSky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyRenderingPortalMixin {
    @Inject(method = "renderCelestialBodies", at = @At("HEAD"))
    private void bidencraft$turnSky(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.push();
        if (PortalShaders.isPackInUse()) matrices.multiply(PortalSky.getTurn());
    }

    @Inject(method = "renderCelestialBodies", at = @At("RETURN"))
    private void bidencraft$restoreSky(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
    }
}
