package net.thog.bidencraft.mixin.iris;

import net.irisshaders.iris.uniforms.CameraUniforms;
import net.thog.bidencraft.client.portal.PortalRenderer;
import net.thog.bidencraft.client.portal.PortalViewStates;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

@Mixin(targets = "net.irisshaders.iris.uniforms.CameraUniforms$CameraPositionTracker", remap = false)
public class CameraPositionTrackerMixin {
    @Shadow
    @Final
    private Vector3d shift;
    @Shadow
    private Vector3d currentCameraPosition;
    @Shadow
    private Vector3d currentCameraPositionUnshifted;
    @Unique
    private final PortalViewStates<Vector3d[]> bidencraft$positions = new PortalViewStates<>(positions -> {
    });

    @Inject(method = "update", at = @At("HEAD"))
    private void bidencraft$selectView(CallbackInfo ci) {
        List<UUID> view = PortalRenderer.getViewPath();
        List<UUID> live = this.bidencraft$positions.getLive();
        if (view.equals(live)) return;

        if (live != null) {
            this.bidencraft$positions.put(live, new Vector3d[]{
                    new Vector3d(this.shift), this.currentCameraPosition, this.currentCameraPositionUnshifted});
        }
        Vector3d[] saved = this.bidencraft$positions.get(view);
        if (saved == null) {
            this.currentCameraPositionUnshifted = CameraUniforms.getUnshiftedCameraPosition();
            this.currentCameraPosition = new Vector3d(this.currentCameraPositionUnshifted).add(this.shift);
        } else {
            this.shift.set(saved[0]);
            this.currentCameraPosition = saved[1];
            this.currentCameraPositionUnshifted = saved[2];
        }
        this.bidencraft$positions.setLive(view);
    }
}
