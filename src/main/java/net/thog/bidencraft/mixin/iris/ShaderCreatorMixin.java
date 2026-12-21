package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.pipeline.programs.ShaderCreator;
import net.thog.bidencraft.client.portal.PortalShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ShaderCreator.class, remap = false)
public class ShaderCreatorMixin {
    @ModifyVariable(method = "link", at = @At("HEAD"), argsOnly = true, ordinal = 5)
    private static String bidencraft$clipFragments(String fragment, @Local(argsOnly = true, ordinal = 0) String program) {
        return PortalShaders.addClip(program, fragment);
    }
}
