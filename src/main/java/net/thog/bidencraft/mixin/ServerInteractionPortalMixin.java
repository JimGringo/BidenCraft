package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import net.thog.bidencraft.portal.PortalReach;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayerInteractionManager.class)
public class ServerInteractionPortalMixin {
    @WrapMethod(method = "interactBlock")
    private ActionResult bidencraft$faceThroughPortal(ServerPlayerEntity player, World world, ItemStack stack, Hand hand,
                                                      BlockHitResult hit, Operation<ActionResult> original) {
        return PortalReach.facingThrough(player, hit.getPos(), () -> original.call(player, world, stack, hand, hit));
    }
}
