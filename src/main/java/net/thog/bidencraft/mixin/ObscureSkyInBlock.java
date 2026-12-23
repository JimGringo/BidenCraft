package net.thog.bidencraft.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.WorldRenderer;
import net.thog.bidencraft.client.fog.MeatFog;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ObscureSkyInBlock {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void hideSkyInMeat(FrameGraphBuilder frameGraphBuilder, Camera camera, GpuBufferSlice fogBuffer, CallbackInfo ci) {
        if (MeatFog.hidesSky()) {
            ci.cancel();
        }
    }
}
