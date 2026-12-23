package net.thog.bidencraft.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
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

    private static final RenderPipeline.Snippet PORTAL_SNIPPET = RenderPipeline.builder(RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
            .withVertexShader(Identifier.of(BidenCraft.MOD_ID, "core/portal"))
            .withFragmentShader(Identifier.of(BidenCraft.MOD_ID, "core/portal"))
            .withSampler("Sampler0")
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION, VertexFormat.DrawMode.QUADS)
            .buildSnippet();

    public static final RenderPipeline PORTAL_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(PORTAL_SNIPPET)
                    .withLocation(Identifier.of(BidenCraft.MOD_ID, "pipeline/portal"))
                    .build()
    );

    public static final RenderPipeline PORTAL_NEAR_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(PORTAL_SNIPPET)
                    .withLocation(Identifier.of(BidenCraft.MOD_ID, "pipeline/portal_near"))
                    .withShaderDefine("PORTAL_NEAR")
                    .build()
    );

    public static final RenderPipeline PORTAL_NEAR_SHADER_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(PORTAL_SNIPPET)
                    .withLocation(Identifier.of(BidenCraft.MOD_ID, "pipeline/portal_near_shader"))
                    .withShaderDefine("PORTAL_NEAR")
                    .withShaderDefine("BEHIND_HAND")
                    .build()
    );

    public static final RenderPipeline MEAT_FOG_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder()
                    .withLocation(Identifier.of(BidenCraft.MOD_ID, "pipeline/meat_fog"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.of(BidenCraft.MOD_ID, "core/meat_fog"))
                    .withUniform("MeatFog", UniformType.UNIFORM_BUFFER)
                    .withSampler("DepthSampler")
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withColorWrite(true, false)
                    .withDepthWrite(false)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES)
                    .build()
    );

    public static void init() {
    }
}
