package net.thog.bidencraft.mixin;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.thog.bidencraft.client.portal.PortalRenderer;
import net.thog.bidencraft.client.portal.PortalView;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererPortalMixin {
    @Shadow
    private CloudRenderer.@Nullable CloudCells cells;
    @Unique
    private int bidencraft$version;

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void bidencraft$renderPortalClouds(int color, CloudRenderMode mode, float cloudHeight, Vec3d cameraPos, long time, float tickProgress, CallbackInfo ci) {
        PortalView view = PortalRenderer.getActiveView();
        if (view == null || (Object) this == view.clouds) return;

        if (view.cloudVersion != this.bidencraft$version) {
            view.cloudVersion = this.bidencraft$version;
            ((CloudRendererPortalMixin) (Object) view.clouds).cells = this.cells;
            view.clouds.scheduleTerrainUpdate();
        }
        view.clouds.renderClouds(color, mode, cloudHeight, cameraPos, time, tickProgress);
        view.clouds.rotate();
        ci.cancel();
    }

    @Inject(method = "scheduleTerrainUpdate", at = @At("TAIL"))
    private void bidencraft$cloudsChanged(CallbackInfo ci) {
        this.bidencraft$version++;
    }

    @Inject(method = "apply(Ljava/util/Optional;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V", at = @At("TAIL"))
    private void bidencraft$cloudsLoaded(Optional<CloudRenderer.CloudCells> cells, ResourceManager resources, Profiler profiler, CallbackInfo ci) {
        this.bidencraft$version++;
    }
}
