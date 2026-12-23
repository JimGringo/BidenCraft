package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.client.fog.MeatFogRenderer;
import net.thog.bidencraft.client.portal.PortalCrossing;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererPortalMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    @Final
    private Camera camera;

    @Shadow
    public abstract void updateCamera(RenderTickCounter tickCounter);

    @Shadow
    public abstract Matrix4f getBasicProjectionMatrix(float fovDegrees);

    @Shadow
    private void tiltViewWhenHurt(MatrixStack matrices, float tickProgress) {
    }

    @Shadow
    private void bobView(MatrixStack matrices, float tickProgress) {
    }

    @Inject(method = "updateCamera", at = @At("TAIL"))
    private void bidencraft$crossPortals(RenderTickCounter tickCounter, CallbackInfo ci) {
        ClientPlayerEntity player = this.client.player;
        if (player == null || this.client.world == null) {
            PortalCrossing.reset();
            return;
        }

        boolean firstPerson = !this.camera.isThirdPerson() && this.camera.getFocusedEntity() == player;
        Vec3d eye = firstPerson ? bidencraft$bobbedEye() : player.getCameraPosVec(tickCounter.getTickProgress(true));
        if (PortalCrossing.update(player, this.client.world, eye)) {
            this.updateCamera(tickCounter);
        }
    }

    @Inject(method = "getCamera", at = @At("HEAD"), cancellable = true)
    private void bidencraft$portalCamera(CallbackInfoReturnable<Camera> cir) {
        Camera portalCamera = PortalRenderer.getShaderCamera();
        if (portalCamera != null) cir.setReturnValue(portalCamera);
    }

    @Unique
    private Vec3d bidencraft$bobbedEye() {
        MatrixStack bobbing = new MatrixStack();
        this.tiltViewWhenHurt(bobbing, this.camera.getLastTickProgress());
        if (this.client.options.getBobView().getValue()) {
            this.bobView(bobbing, this.camera.getLastTickProgress());
        }
        return PortalRenderer.eyePosition(this.camera, this.getBasicProjectionMatrix(70.0F).mul(bobbing.peek().getPositionMatrix()));
    }

    @WrapOperation(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"))
    private void bidencraft$renderPortals(WorldRenderer worldRenderer, ObjectAllocator allocator, RenderTickCounter tickCounter, boolean blockOutline,
                                          Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                                          GpuBufferSlice fog, Vector4f fogColor, boolean sky, Operation<Void> original) {
        PortalRenderer.render(camera, view, projection, cullProjection, blockOutline, tickCounter,
                (c, v, p, cull, outline) -> original.call(worldRenderer, allocator, tickCounter, outline, c, v, p, cull, fog, fogColor, sky));
        MeatFogRenderer.drawFog(projection, tickCounter.getTickProgress(true));
    }

    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void bidencraft$coverHand(RenderTickCounter tickCounter, CallbackInfo ci) {
        MeatFogRenderer.drawCover(tickCounter.getTickProgress(true));
    }
}
