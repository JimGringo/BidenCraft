package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.thog.bidencraft.block.custom.DungeonBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityDungeonBlockMixin {
    @WrapOperation(method = "playBlockFallSound", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"))
    private BlockState landOnCopiedBlock(World world, BlockPos pos, Operation<BlockState> original) {
        BlockState state = original.call(world, pos);
        return state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(world, pos, state) : state;
    }

    @WrapOperation(method = "fall", at = @At(value = "NEW",
            target = "(Lnet/minecraft/particle/ParticleType;Lnet/minecraft/block/BlockState;)Lnet/minecraft/particle/BlockStateParticleEffect;"))
    private BlockStateParticleEffect landingDust(ParticleType<BlockStateParticleEffect> type, BlockState state,
                                                 Operation<BlockStateParticleEffect> original, double heightDifference,
                                                 boolean onGround, BlockState landedOn, BlockPos pos) {
        World world = ((LivingEntity) (Object) this).getEntityWorld();
        return original.call(type, state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(world, pos, state) : state);
    }
}
