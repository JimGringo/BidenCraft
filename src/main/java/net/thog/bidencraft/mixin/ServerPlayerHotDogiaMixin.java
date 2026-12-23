package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import net.thog.bidencraft.dimension.BidenDimensions;
import net.thog.bidencraft.dimension.HotDogiaSpawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerHotDogiaMixin {
    @ModifyReturnValue(method = "getRespawnTarget", at = @At("RETURN"))
    private TeleportTarget bidencraft$stayInHotDogia(TeleportTarget target) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        ServerWorld world = player.getEntityWorld();
        if (!BidenDimensions.isHotDogia(world) || BidenDimensions.isHotDogia(target.world())) return target;

        return new TeleportTarget(world, HotDogiaSpawn.getPosition(world), Vec3d.ZERO,
                player.getYaw(), 0.0F, target.postTeleportTransition());
    }

    @ModifyExpressionValue(method = "copyFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/rule/GameRules;getValue(Lnet/minecraft/world/rule/GameRule;)Ljava/lang/Object;"))
    private Object bidencraft$keepInventory(Object keep, @Local(argsOnly = true) ServerPlayerEntity oldPlayer) {
        return (Boolean) keep || BidenDimensions.isHotDogia(oldPlayer.getEntityWorld());
    }
}
