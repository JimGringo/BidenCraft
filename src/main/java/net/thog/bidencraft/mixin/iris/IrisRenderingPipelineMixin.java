package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.shaderpack.properties.PackDirectives;
import net.irisshaders.iris.targets.RenderTargets;
import net.thog.bidencraft.client.portal.PortalBufferHistory;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IrisRenderingPipeline.class, remap = false)
public class IrisRenderingPipelineMixin {
    @Shadow
    @Final
    private RenderTargets renderTargets;
    @Shadow
    @Final
    private PackDirectives packDirectives;
    @Unique
    private final PortalBufferHistory bidencraft$history = new PortalBufferHistory();

    @Inject(method = "beginLevelRendering", at = @At("HEAD"))
    private void bidencraft$selectHistory(CallbackInfo ci) {
        this.bidencraft$history.select(PortalRenderer.getViewPath(), this.renderTargets,
                this.packDirectives.getRenderTargetDirectives().getBuffersToBeCleared());
    }

    @Inject(method = "destroy", at = @At("HEAD"))
    private void bidencraft$closeHistory(CallbackInfo ci) {
        this.bidencraft$history.close();
    }
}
