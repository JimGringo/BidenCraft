package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.irisshaders.iris.config.IrisConfig;
import net.thog.bidencraft.client.dimension.ForcedShaderPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(value = IrisConfig.class, remap = false)
public class IrisConfigMixin {
    @Shadow
    private String shaderPackName;

    @ModifyReturnValue(method = "getShaderPackName", at = @At("RETURN"))
    private Optional<String> bidencraft$forcePack(Optional<String> name) {
        return ForcedShaderPack.isActive() ? Optional.of(ForcedShaderPack.PACK) : name;
    }

    @ModifyReturnValue(method = "areShadersEnabled", at = @At("RETURN"))
    private boolean bidencraft$forceShaders(boolean enabled) {
        return enabled || ForcedShaderPack.isActive();
    }

    @ModifyExpressionValue(method = "save", at = @At(value = "INVOKE",
            target = "Lnet/irisshaders/iris/config/IrisConfig;getShaderPackName()Ljava/util/Optional;"))
    private Optional<String> bidencraft$saveOwnPack(Optional<String> name) {
        return Optional.ofNullable(this.shaderPackName);
    }
}
