package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.thog.bidencraft.portal.PortalReach;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientInteractionPortalMixin {
    @WrapMethod(method = "interactBlockInternal")
    private ActionResult bidencraft$faceThroughPortal(ClientPlayerEntity player, Hand hand, BlockHitResult hit, Operation<ActionResult> original) {
        return PortalReach.facingThrough(player, hit.getPos(), () -> original.call(player, hand, hit));
    }
}
