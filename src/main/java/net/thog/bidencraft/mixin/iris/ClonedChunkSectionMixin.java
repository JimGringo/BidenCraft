package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.thog.bidencraft.client.portal.PortalLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.cloned.ClonedChunkSection", remap = false)
public class ClonedChunkSectionMixin {
    @ModifyReturnValue(method = "copyLightArray", at = @At("RETURN"))
    private static ChunkNibbleArray bidencraft$addPortalLight(ChunkNibbleArray light, @Local(argsOnly = true) LightType type,
                                                              @Local(argsOnly = true) ChunkSectionPos section) {
        return type == LightType.BLOCK ? PortalLight.brighten(section, light) : light;
    }
}
