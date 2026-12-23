package net.thog.bidencraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.DebugHud;
import net.thog.bidencraft.client.dimension.HotDogiaRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DebugHud.class)
public abstract class DebugHudMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @Shadow
    private void drawText(DrawContext context, List<String> text, boolean left) {
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void bidencraft$notAllowed(DrawContext context, CallbackInfo ci) {
        if (!HotDogiaRules.apply()) return;

        ci.cancel();
        if (this.client.debugHudEntryList.isF3Enabled() && (!this.client.options.hudHidden || this.client.currentScreen != null)) {
            context.createNewRootLayer();
            this.drawText(context, List.of(HotDogiaRules.DEBUG_TEXT), true);
        }
    }
}
