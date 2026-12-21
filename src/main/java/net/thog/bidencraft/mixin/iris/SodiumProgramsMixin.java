package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.pipeline.programs.SodiumPrograms;
import net.irisshaders.iris.pipeline.transform.PatchShaderType;
import net.thog.bidencraft.client.portal.PortalShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.EnumMap;
import java.util.Map;

@Mixin(value = SodiumPrograms.class, remap = false)
public class SodiumProgramsMixin {
    @ModifyVariable(method = "createGlShaders", at = @At("HEAD"), argsOnly = true)
    private Map<PatchShaderType, String> bidencraft$clipFragments(Map<PatchShaderType, String> sources, @Local(argsOnly = true) String pass) {
        Map<PatchShaderType, String> clipped = new EnumMap<>(sources);
        clipped.computeIfPresent(PatchShaderType.FRAGMENT, (type, fragment) -> PortalShaders.addClip(pass, fragment));
        return clipped;
    }
}
