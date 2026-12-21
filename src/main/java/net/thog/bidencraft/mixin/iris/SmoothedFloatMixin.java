package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.uniforms.transforms.SmoothedFloat;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SmoothedFloat.class, remap = false)
public class SmoothedFloatMixin {
    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void bidencraft$smoothOncePerFrame(CallbackInfo ci) {
        if (PortalRenderer.isRenderingView()) ci.cancel();
    }
}
