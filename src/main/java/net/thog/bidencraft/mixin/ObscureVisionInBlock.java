package net.thog.bidencraft.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.block.BidenBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class ObscureVisionInBlock {
    @Shadow
    private static float red, green, blue;

    @Inject(
            method = "applyFog",
            at = @At("TAIL")
    )
    private static void applyHotDogMeatFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci){
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null) return;
        BlockPos pos = BlockPos.ofFloored(client.player.getX(), client.player.getEyeY(), client.player.getZ());
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK)){
            return;
        }

        if (fogType == BackgroundRenderer.FogType.FOG_SKY){
            RenderSystem.setShaderFogStart(0.0f);
            RenderSystem.setShaderFogEnd(4.0f);
        } else{
            RenderSystem.setShaderFogStart(1.0f);
            RenderSystem.setShaderFogEnd(5.0f);
        }
        RenderSystem.setShaderFogStart(0.0f);
        RenderSystem.setShaderFogEnd(2.0f);
        RenderSystem.setShaderFogColor(0.8f, 0.3f, 0.25f, 1.0f);
    }

    @Inject(
            method = "render",
            at = @At("TAIL")
    )
    private static void tintFogColor(Camera camera, float tickDelta, ClientWorld world, int viewDistance, float skyDarkness, CallbackInfo ci){
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        BlockPos pos = BlockPos.ofFloored(camera.getPos());
        BlockState state = client.world.getBlockState(pos);
        if (!state.isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK)) return;

        red   = 0.8F;
        green = 0.3F;
        blue  = 0.25F;
    }
}
