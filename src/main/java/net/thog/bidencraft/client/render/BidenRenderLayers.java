package net.thog.bidencraft.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public class BidenRenderLayers {
    public static final Identifier SKYLINE_TEXTURE = Identifier.of(BidenCraft.MOD_ID, "textures/sky/skyline.png");

    public static final RenderPipeline SKY_WINDOW_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
                    .withLocation(Identifier.of(BidenCraft.MOD_ID, "pipeline/sky_window"))
                    .withVertexShader(Identifier.of(BidenCraft.MOD_ID, "core/sky_window"))
                    .withFragmentShader(Identifier.of(BidenCraft.MOD_ID, "core/sky_window"))
                    .withSampler("Sampler0")
                    .withVertexFormat(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
                    .build()
    );

    public static final RenderLayer SKY_WINDOW = RenderLayer.of(
            "bidencraft_sky_window",
            RenderSetup.builder(SKY_WINDOW_PIPELINE)
                    .texture("Sampler0", SKYLINE_TEXTURE)
                    .build()
    );

    public static void init() {
    }
}
