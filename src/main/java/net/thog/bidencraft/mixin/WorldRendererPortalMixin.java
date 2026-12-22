package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.BuiltChunkStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.portal.PortalBodies;
import net.thog.bidencraft.client.portal.PortalLight;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererPortalMixin {
    @Unique
    private static final boolean bidencraft$SODIUM = FabricLoader.getInstance().isModLoaded("sodium");

    @Shadow
    private BuiltChunkStorage chunks;
    @Shadow
    @Final
    private ObjectArrayList<ChunkBuilder.BuiltChunk> builtChunks;
    @Shadow
    @Final
    private ObjectArrayList<ChunkBuilder.BuiltChunk> nearbyChunks;
    @Shadow
    @Final
    private EntityRenderManager entityRenderManager;
    @Unique
    private List<ChunkBuilder.BuiltChunk> bidencraft$savedChunks;
    @Unique
    private List<ChunkBuilder.BuiltChunk> bidencraft$savedNearbyChunks;

    @Shadow
    public abstract void scheduleTerrainUpdate();

    @Inject(method = "updateCamera", at = @At("HEAD"), cancellable = true)
    private void bidencraft$findPortalChunks(Camera camera, Frustum frustum, boolean spectator, CallbackInfo ci) {
        if (bidencraft$SODIUM || !PortalRenderer.isRenderingView()) return;

        this.bidencraft$savedChunks = List.copyOf(this.builtChunks);
        this.bidencraft$savedNearbyChunks = List.copyOf(this.nearbyChunks);
        this.builtChunks.clear();
        this.nearbyChunks.clear();
        for (ChunkBuilder.BuiltChunk chunk : this.chunks.chunks) {
            if (frustum.isVisible(chunk.getBoundingBox())) this.builtChunks.add(chunk);
        }
        Vec3d pos = camera.getCameraPos();
        this.builtChunks.sort(Comparator.comparingDouble(chunk -> chunk.getBoundingBox().getCenter().squaredDistanceTo(pos)));
        ci.cancel();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void bidencraft$refreshSodiumChunks(CallbackInfo ci) {
        if (bidencraft$SODIUM && PortalRenderer.isRenderingView()) this.scheduleTerrainUpdate();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void bidencraft$restoreChunks(CallbackInfo ci) {
        if (this.bidencraft$savedChunks == null) return;

        this.builtChunks.clear();
        this.builtChunks.addAll(this.bidencraft$savedChunks);
        this.nearbyChunks.clear();
        this.nearbyChunks.addAll(this.bidencraft$savedNearbyChunks);
        this.bidencraft$savedChunks = null;
        this.bidencraft$savedNearbyChunks = null;
    }

    @Inject(method = "fillEntityRenderStates", at = @At("TAIL"))
    private void bidencraft$collectBodies(Camera camera, Frustum frustum, RenderTickCounter tickCounter, WorldRenderState states, CallbackInfo ci) {
        PortalBodies.collect(this.entityRenderManager, camera, frustum, tickCounter, states);
    }

    @Inject(method = "pushEntityRenders", at = @At("TAIL"))
    private void bidencraft$submitBodies(MatrixStack matrices, WorldRenderState states, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        PortalBodies.submit(this.entityRenderManager, matrices, states.cameraRenderState, queue);
    }

    @Inject(method = "translucencySort", at = @At("HEAD"), cancellable = true)
    private void bidencraft$skipPortalSort(Vec3d cameraPos, CallbackInfo ci) {
        if (PortalRenderer.isRenderingView()) ci.cancel();
    }

    @ModifyReturnValue(method = "getLightmapCoordinates(Lnet/minecraft/client/render/WorldRenderer$BrightnessGetter;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)I", at = @At("RETURN"))
    private static int bidencraft$addPortalLight(int light, @Local(argsOnly = true) BlockPos pos) {
        return LightmapTextureManager.pack(
                PortalLight.brighten(pos, LightmapTextureManager.getBlockLightCoordinates(light)),
                LightmapTextureManager.getSkyLightCoordinates(light));
    }

    @ModifyArg(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/FramePass;setRenderer(Ljava/lang/Runnable;)V"))
    private Runnable bidencraft$unclippedSky(Runnable sky) {
        return PortalRenderer.withSkyProjection(sky);
    }
}
