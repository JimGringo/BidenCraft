package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.irisshaders.iris.uniforms.CelestialUniforms;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.portal.PortalBodies;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShadowRenderer.class, remap = false)
public class ShadowRendererMixin {
    @Shadow
    @Final
    private float sunPathRotation;
    @Shadow
    @Final
    private WorldRenderState levelRenderState;
    @Shadow
    @Final
    private OrderedRenderCommandQueueImpl submitNodeStorage;

    @Inject(method = "renderEntities", at = @At("RETURN"))
    private void bidencraft$castThroughPortals(CallbackInfoReturnable<Integer> cir, @Local(argsOnly = true) EntityRenderManager renderer,
                                               @Local(argsOnly = true) MatrixStack matrices) {
        Vector4f sun = new CelestialUniforms(this.sunPathRotation).getShadowLightPositionInWorldSpace();
        PortalBodies.submitShadows(renderer, matrices, this.levelRenderState.cameraRenderState, this.submitNodeStorage,
                new Vec3d(-sun.x, -sun.y, -sun.z).normalize());
    }
}
