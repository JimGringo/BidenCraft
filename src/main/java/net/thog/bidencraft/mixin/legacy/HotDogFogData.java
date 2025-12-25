package net.thog.bidencraft.mixin.legacy;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.BackgroundRenderer.FogType;
import net.minecraft.client.render.BackgroundRenderer.FogData;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.block.BidenBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BackgroundRenderer.class)
public class HotDogFogData {
    @ModifyVariable(
            method = "applyFog",
            at = @At("STORE"),
            ordinal = 0
    )
    private static FogData bidencraft$modifyFogData(
            FogData fogData,
            Camera camera,
            FogType fogType,
            float viewDistance,
            boolean thickFog,
            float tickDelta
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null) return fogData;

        BlockPos pos = BlockPos.ofFloored(camera.getPos());
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK)) {
            return fogData;
        }

        float f = 2.0F;

        if (fogType == FogType.FOG_SKY) {
            fogData.fogStart = 0.0F;
            fogData.fogEnd   = f;
        } else {
            fogData.fogStart = 0.0F;
            fogData.fogEnd   = f;
        }

        return fogData;
    }
}
