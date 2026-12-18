package net.thog.bidencraft.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.helper.InMeatBlockCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ObscureSkyInBlock {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void hideSkyInMeat(FrameGraphBuilder frameGraphBuilder, Camera camera, GpuBufferSlice fogBuffer, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        BlockPos pos = BlockPos.ofFloored(client.player.getX(), client.player.getEyeY(), client.player.getZ());
        if (InMeatBlockCheck.headInMeatBlock(client, pos)) {
            ci.cancel();
        }
    }
}
