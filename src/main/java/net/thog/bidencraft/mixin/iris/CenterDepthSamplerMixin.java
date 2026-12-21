package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.pathways.CenterDepthSampler;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CenterDepthSampler.class, remap = false)
public class CenterDepthSamplerMixin {
    @Inject(method = "sampleCenterDepth", at = @At("HEAD"), cancellable = true)
    private void bidencraft$keepMainFocus(CallbackInfo ci) {
        if (PortalRenderer.isRenderingView()) ci.cancel();
    }
}
