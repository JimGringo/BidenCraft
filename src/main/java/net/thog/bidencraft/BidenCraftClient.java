package net.thog.bidencraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.world.ClientWorld;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.block.entity.BidenBlockEntities;
import net.thog.bidencraft.client.render.BidenRenderLayers;
import net.thog.bidencraft.client.render.SkylineWindowRenderer;

public class BidenCraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BidenRenderLayers.init();
        BlockEntityRendererFactories.register(BidenBlockEntities.SKYLINE_WINDOW, SkylineWindowRenderer::new);

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
            ClientWorld world = MinecraftClient.getInstance().world;
            return world == null || !world.getBlockState(outline.pos()).isOf(BidenBlocks.SKYLINE_WINDOW);
        });
    }
}
