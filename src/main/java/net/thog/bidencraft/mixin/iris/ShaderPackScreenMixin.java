package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.thog.bidencraft.client.dimension.ForcedShaderPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShaderPackScreen.class, remap = false)
public class ShaderPackScreenMixin {
    @Inject(method = "applyChanges", at = @At("HEAD"), cancellable = true)
    private void bidencraft$keepPack(CallbackInfo ci) {
        if (ForcedShaderPack.isActive()) ci.cancel();
    }
}
