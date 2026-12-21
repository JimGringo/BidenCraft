package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.parsing.SmoothFloat;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SmoothFloat.class, remap = false)
public class SmoothFloatMixin {
    @Shadow
    private float accumulator;
    @Shadow
    private boolean hasInitialValue;

    @Inject(method = "updateAndGet", at = @At("HEAD"), cancellable = true)
    private void bidencraft$smoothOncePerFrame(float value, float halfLifeUp, float halfLifeDown, CallbackInfoReturnable<Float> cir) {
        if (PortalRenderer.isRenderingView()) cir.setReturnValue(this.hasInitialValue ? this.accumulator : value);
    }
}
