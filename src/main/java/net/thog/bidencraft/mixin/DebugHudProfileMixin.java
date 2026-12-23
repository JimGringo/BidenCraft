package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.hud.debug.DebugHudProfile;
import net.thog.bidencraft.client.dimension.HotDogiaRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugHudProfile.class)
public class DebugHudProfileMixin {
    @ModifyReturnValue(method = "isEntryVisible", at = @At("RETURN"))
    private boolean bidencraft$notAllowed(boolean visible) {
        return visible && !HotDogiaRules.apply();
    }
}
