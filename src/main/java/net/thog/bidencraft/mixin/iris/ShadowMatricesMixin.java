package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.shadows.ShadowMatrices;
import net.minecraft.client.util.math.MatrixStack;
import net.thog.bidencraft.client.portal.PortalSky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShadowMatrices.class, remap = false)
public class ShadowMatricesMixin {
    @Inject(method = "createBaselineModelViewMatrix", at = @At("TAIL"))
    private static void bidencraft$turnLight(CallbackInfo ci, @Local(argsOnly = true) MatrixStack target) {
        target.multiply(PortalSky.getTurn().conjugate());
    }
}
