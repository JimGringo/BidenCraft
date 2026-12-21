package net.thog.bidencraft.mixin.iris;

import net.thog.bidencraft.client.portal.PortalRenderer;
import net.thog.bidencraft.client.portal.PortalViewStates;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(targets = "net.irisshaders.iris.uniforms.MatrixUniforms$Previous", remap = false)
public class PreviousMatrixMixin {
    @Shadow
    @Final
    private Supplier<Matrix4fc> parent;
    @Unique
    private final PortalViewStates<Matrix4f> bidencraft$previous = new PortalViewStates<>(matrix -> {
    });

    @Inject(method = "get()Lorg/joml/Matrix4fc;", at = @At("HEAD"), cancellable = true)
    private void bidencraft$previousOfView(CallbackInfoReturnable<Matrix4fc> cir) {
        Matrix4f current = new Matrix4f(this.parent.get());
        Matrix4f previous = this.bidencraft$previous.get(PortalRenderer.getViewPath());
        this.bidencraft$previous.put(PortalRenderer.getViewPath(), current);
        cir.setReturnValue(previous == null ? current : previous);
    }
}
