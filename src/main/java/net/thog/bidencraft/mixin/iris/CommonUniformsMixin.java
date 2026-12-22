package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.uniforms.CommonUniforms;
import net.thog.bidencraft.client.portal.PortalShaders;
import net.thog.bidencraft.client.portal.PortalSky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CommonUniforms.class, remap = false)
public class CommonUniformsMixin {
    @Inject(method = "addNonDynamicUniforms", at = @At("TAIL"))
    private static void bidencraft$addClip(CallbackInfo ci, @Local(argsOnly = true) UniformHolder uniforms) {
        uniforms.uniform4f(UniformUpdateFrequency.PER_FRAME, PortalShaders.CLIP_UNIFORM, PortalShaders::getClip);
        uniforms.uniformMatrix(UniformUpdateFrequency.PER_FRAME, PortalShaders.OPENING_UNIFORM, PortalShaders::getOpening);
        uniforms.uniformMatrix(UniformUpdateFrequency.PER_FRAME, PortalShaders.SUN_TURN_UNIFORM, PortalSky::getTurnMatrix);
    }
}
