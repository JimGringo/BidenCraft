package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.thog.bidencraft.dimension.BidenDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
public class PlayerHotDogiaMixin {
    @ModifyExpressionValue(method = {"dropInventory", "getExperienceToDrop"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/rule/GameRules;getValue(Lnet/minecraft/world/rule/GameRule;)Ljava/lang/Object;"))
    private Object bidencraft$keepInventory(Object keep, @Local(argsOnly = true) ServerWorld world) {
        return (Boolean) keep || BidenDimensions.isHotDogia(world);
    }
}
