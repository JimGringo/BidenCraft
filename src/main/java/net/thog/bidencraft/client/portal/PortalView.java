package net.thog.bidencraft.client.portal;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlobalSettings;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.client.render.RawProjectionMatrix;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.client.render.BidenRenderLayers;

public class PortalView {
    public final int index;
    public final SimpleFramebuffer framebuffer;
    public final CloudRenderer clouds = new CloudRenderer();
    public int cloudVersion = -1;
    public final GlobalSettings globalSettings = new GlobalSettings();
    public final RawProjectionMatrix projection;
    public final RawProjectionMatrix skyProjection;
    public GpuBufferSlice skyProjectionSlice;
    public final PortalScene scene = new PortalScene();
    public RenderLayer drawLayer;
    public boolean near;
    public final RenderLayer layer;
    public final RenderLayer nearLayer;
    public final RenderLayer nearShaderLayer;

    public PortalView(int index, int width, int height) {
        this.index = index;
        this.framebuffer = new SimpleFramebuffer("Portal view " + index, width, height, true);
        this.projection = new RawProjectionMatrix("portal " + index);
        this.skyProjection = new RawProjectionMatrix("portal sky " + index);

        Identifier texture = Identifier.of(BidenCraft.MOD_ID, "portal_view_" + index);
        MinecraftClient.getInstance().getTextureManager().registerTexture(texture, new ViewTexture());
        this.layer = RenderLayer.of("bidencraft_portal_" + index,
                RenderSetup.builder(BidenRenderLayers.PORTAL_PIPELINE).texture("Sampler0", texture).build());
        this.nearLayer = RenderLayer.of("bidencraft_portal_near_" + index,
                RenderSetup.builder(BidenRenderLayers.PORTAL_NEAR_PIPELINE).texture("Sampler0", texture).build());
        this.nearShaderLayer = RenderLayer.of("bidencraft_portal_near_shader_" + index,
                RenderSetup.builder(BidenRenderLayers.PORTAL_NEAR_SHADER_PIPELINE).texture("Sampler0", texture).build());
    }

    public void resize(int width, int height) {
        if (this.framebuffer.textureWidth != width || this.framebuffer.textureHeight != height) {
            this.framebuffer.resize(width, height);
        }
    }

    private class ViewTexture extends AbstractTexture {
        @Override
        public GpuTextureView getGlTextureView() {
            return PortalView.this.framebuffer.getColorAttachmentView();
        }

        @Override
        public void close() {
        }
    }
}
