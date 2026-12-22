package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor;
import net.thog.bidencraft.client.portal.PortalShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = JcppProcessor.class, remap = false)
public class JcppProcessorMixin {
    @ModifyReturnValue(method = "glslPreprocessSource", at = @At("RETURN"))
    private static String bidencraft$turnSun(String source) {
        return PortalShaders.turnSun(source);
    }
}
