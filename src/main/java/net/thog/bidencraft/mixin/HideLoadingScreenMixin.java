package net.thog.bidencraft.mixin;

import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.thog.bidencraft.client.fog.MeatFog;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class HideLoadingScreenMixin {
    @Inject(method = "startWorldLoading", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/world/ClientChunkLoadProgress;startWorldLoading(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/render/WorldRenderer;)V"))
    private void bidencraft$stayInFog(ClientPlayerEntity player, ClientWorld world, LevelLoadingScreen.WorldEntryReason reason, CallbackInfo ci) {
        if (MeatFog.hideLoading()) ci.cancel();
    }
}
