package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.Iris;
import net.minecraft.client.MinecraftClient;
import net.thog.bidencraft.client.dimension.ForcedShaderPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Iris.class, remap = false)
public class IrisMixin {
    @Inject(method = "toggleShaders", at = @At("HEAD"), cancellable = true)
    private static void bidencraft$keepShaders(MinecraftClient minecraft, boolean enabled, CallbackInfo ci) {
        if (ForcedShaderPack.isActive()) ci.cancel();
    }
}
