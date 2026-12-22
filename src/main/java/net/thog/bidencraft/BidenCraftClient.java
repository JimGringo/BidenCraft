package net.thog.bidencraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EntityRendererFactories;
import net.minecraft.client.world.ClientWorld;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.block.entity.BidenBlockEntities;
import net.thog.bidencraft.client.portal.PortalBodies;
import net.thog.bidencraft.client.portal.PortalEntityRenderer;
import net.thog.bidencraft.client.portal.PortalLight;
import net.thog.bidencraft.client.portal.PortalSky;
import net.thog.bidencraft.client.portal.PortalSounds;
import net.thog.bidencraft.client.render.BidenRenderLayers;
import net.thog.bidencraft.client.render.DungeonBlockModel;
import net.thog.bidencraft.client.render.SkylineWindowRenderer;
import net.thog.bidencraft.portal.BidenPortals;
import net.thog.bidencraft.portal.PortalMovedPayload;

public class BidenCraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BidenRenderLayers.init();
        BlockEntityRendererFactories.register(BidenBlockEntities.SKYLINE_WINDOW, SkylineWindowRenderer::new);
        ColorProviderRegistry.BLOCK.register(DungeonBlockModel::getColor, BidenBlocks.DUNGEON_BLOCK);
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, bake) ->
                bake.state().isOf(BidenBlocks.DUNGEON_BLOCK) ? new DungeonBlockModel(model) : model));
        EntityRendererFactories.register(BidenPortals.PORTAL, PortalEntityRenderer::new);
        ClientTickEvents.END_WORLD_TICK.register(PortalBodies::tick);
        ClientTickEvents.END_WORLD_TICK.register(PortalLight::tick);
        ClientTickEvents.END_WORLD_TICK.register(PortalSky::tick);
        ClientTickEvents.END_WORLD_TICK.register(PortalSounds::tick);
        ClientPlayNetworking.registerGlobalReceiver(PortalMovedPayload.ID, (payload, context) -> PortalBodies.onMoved(payload));

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
            ClientWorld world = MinecraftClient.getInstance().world;
            return world == null || !world.getBlockState(outline.pos()).isOf(BidenBlocks.SKYLINE_WINDOW);
        });
    }
}
