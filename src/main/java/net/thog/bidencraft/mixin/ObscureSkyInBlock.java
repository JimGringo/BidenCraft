package net.thog.bidencraft.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.helper.InMeatBlockCheck;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ObscureSkyInBlock {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void hideSkyInMeat(
            Matrix4f matrix4f,
            Matrix4f projectionMatrix,
            float tickDelta,
            Camera camera,
            boolean thickFog,
            Runnable fogCallback,
            CallbackInfo ci
    ){
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if(world == null) return;

        BlockPos pos = BlockPos.ofFloored(client.player.getX(), client.player.getEyeY(), client.player.getZ());
        if (!InMeatBlockCheck.headInMeatBlock(client, pos)) return;

        RenderSystem.clearColor(0.8f, 0.3f, 0.25f, 1f);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, false);

        ci.cancel();
    }
}
