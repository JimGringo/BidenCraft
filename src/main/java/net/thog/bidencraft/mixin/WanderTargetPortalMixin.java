package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalPaths;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({FuzzyTargeting.class, NoPenaltyTargeting.class})
public class WanderTargetPortalMixin {
    @ModifyReturnValue(method = "find(Lnet/minecraft/entity/mob/PathAwareEntity;II)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"))
    private static Vec3d bidencraft$wanderThroughPortal(Vec3d target, @Local(argsOnly = true) PathAwareEntity entity) {
        return PortalPaths.seenThroughPortal(entity, target);
    }
}
