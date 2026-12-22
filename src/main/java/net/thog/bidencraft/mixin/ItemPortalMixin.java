package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.thog.bidencraft.portal.PortalReach;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.class)
public class ItemPortalMixin {
    @ModifyReturnValue(method = "raycast", at = @At("RETURN"))
    private static BlockHitResult bidencraft$aimThroughPortal(BlockHitResult hit, World world, PlayerEntity player,
                                                              RaycastContext.FluidHandling fluidHandling) {
        Vec3d eye = player.getEyePos();
        Vec3d end = eye.add(player.getRotationVector().multiply(player.getBlockInteractionRange()));
        return PortalReach.raycast(world, eye, end, hit,
                (from, to) -> world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.OUTLINE, fluidHandling, player)));
    }
}
