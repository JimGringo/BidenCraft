package net.thog.bidencraft.client.fog;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.thog.bidencraft.client.render.BidenRenderLayers;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.OptionalInt;

public class MeatFogRenderer {
    private static final int FOG_COLOR = ColorHelper.fromFloats(1.0F, 0.8F, 0.3F, 0.25F);
    private static final int UBO_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putFloat().putFloat().putFloat().get();
    private static MappableRingBuffer buffer;

    public static void drawFog(Matrix4fc projection, float tickProgress) {
        float range = MeatFog.getRange(tickProgress);
        float strength = MeatFog.getStrength(range);
        if (strength > 0.0F) draw(projection.invert(new Matrix4f()), range, strength);
    }

    public static void drawCover(float tickProgress) {
        float range = MeatFog.getRange(tickProgress);
        if (getCover(range) > 0.0F) draw(new Matrix4f(), range, 0.0F);
    }

    private static float getCover(float range) {
        return 1.0F - MathHelper.clamp(range / 0.5F, 0.0F, 1.0F);
    }

    private static void draw(Matrix4f inverseProjection, float range, float strength) {
        if (buffer == null) buffer = new MappableRingBuffer(() -> "Meat fog UBO", 130, UBO_SIZE);

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView view = encoder.mapBuffer(buffer.getBlocking(), false, true)) {
            Std140Builder.intoBuffer(view.data())
                    .putMat4f(inverseProjection)
                    .putVec4(ColorHelper.getRedFloat(FOG_COLOR), ColorHelper.getGreenFloat(FOG_COLOR), ColorHelper.getBlueFloat(FOG_COLOR), 1.0F)
                    .putFloat(Math.max(range, 0.001F))
                    .putFloat(strength)
                    .putFloat(getCover(range));
        }

        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        try (RenderPass pass = encoder.createRenderPass(() -> "Meat fog", framebuffer.getColorAttachmentView(), OptionalInt.empty())) {
            pass.setPipeline(BidenRenderLayers.MEAT_FOG_PIPELINE);
            pass.setUniform("MeatFog", buffer.getBlocking());
            pass.bindTexture("DepthSampler", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
            pass.draw(0, 3);
        }
        buffer.rotate();
    }
}
