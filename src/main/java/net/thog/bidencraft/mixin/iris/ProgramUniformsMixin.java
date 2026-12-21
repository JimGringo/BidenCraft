package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.irisshaders.iris.gl.program.ProgramUniforms;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ProgramUniforms.class, remap = false)
public class ProgramUniformsMixin {
    @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/uniforms/SystemTimeUniforms$FrameCounter;getAsInt()I"))
    private int bidencraft$frameOfView(int frame) {
        return frame * 16 + PortalRenderer.getPass();
    }
}
