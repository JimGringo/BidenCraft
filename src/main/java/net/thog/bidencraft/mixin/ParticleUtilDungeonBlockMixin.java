package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.thog.bidencraft.block.custom.DungeonBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleUtil.class)
public class ParticleUtilDungeonBlockMixin {
    @WrapOperation(method = "spawnSmashAttackParticles", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/WorldAccess;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"))
    private static BlockState smashCopiedBlock(WorldAccess world, BlockPos pos, Operation<BlockState> original) {
        BlockState state = original.call(world, pos);
        return state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(world, pos, state) : state;
    }
}
