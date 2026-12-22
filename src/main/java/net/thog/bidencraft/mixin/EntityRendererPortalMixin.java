package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.client.portal.PortalLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class EntityRendererPortalMixin {
    @ModifyReturnValue(method = "getBlockLight", at = @At("RETURN"))
    private int bidencraft$addPortalLight(int light, @Local(argsOnly = true) BlockPos pos) {
        return PortalLight.brighten(pos, light);
    }
}
