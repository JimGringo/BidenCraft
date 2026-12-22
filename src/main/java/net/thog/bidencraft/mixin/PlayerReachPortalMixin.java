package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.portal.PortalReach;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
public abstract class PlayerReachPortalMixin {
    @Shadow
    public abstract double getBlockInteractionRange();

    @ModifyReturnValue(method = "canInteractWithBlockAt", at = @At("RETURN"))
    private boolean bidencraft$reachThroughPortal(boolean canReach, BlockPos pos, double additionalRange) {
        return canReach || PortalReach.canReach((PlayerEntity) (Object) this, pos, this.getBlockInteractionRange() + additionalRange);
    }
}
