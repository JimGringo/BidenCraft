package net.thog.bidencraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.thog.bidencraft.client.portal.PortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientPortalMixin {

    @Inject(method = "getFramebuffer", at = @At("HEAD"), cancellable = true)
    private void bidencraft$portalFramebuffer(CallbackInfoReturnable<Framebuffer> cir) {
        Framebuffer framebuffer = PortalRenderer.getFramebuffer();
        if (framebuffer != null) cir.setReturnValue(framebuffer);
    }
}
