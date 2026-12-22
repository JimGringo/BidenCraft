package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalPaths;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Path.class)
public class PathPortalMixin {
    @ModifyReturnValue(method = "getNodePosition(Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"))
    private Vec3d bidencraft$walkThroughPortal(Vec3d target, Entity entity) {
        return PortalPaths.steer((Path) (Object) this, entity, target);
    }
}
