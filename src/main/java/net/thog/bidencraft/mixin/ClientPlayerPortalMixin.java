package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.thog.bidencraft.client.portal.PortalAim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerPortalMixin {
    @ModifyReturnValue(method = "getCrosshairTarget(FLnet/minecraft/entity/Entity;)Lnet/minecraft/util/hit/HitResult;", at = @At("RETURN"))
    private HitResult bidencraft$aimThroughPortal(HitResult hit, float tickProgress, Entity camera) {
        return PortalAim.update((ClientPlayerEntity) (Object) this, camera, tickProgress, hit);
    }
}
