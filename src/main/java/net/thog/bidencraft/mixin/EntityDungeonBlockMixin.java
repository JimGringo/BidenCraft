package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.thog.bidencraft.block.custom.DungeonBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityDungeonBlockMixin {
    @Shadow
    public abstract World getEntityWorld();

    @ModifyVariable(method = "playStepSounds", at = @At("HEAD"), argsOnly = true)
    private BlockState stepOnCopiedBlock(BlockState state, BlockPos pos) {
        return state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(getEntityWorld(), pos, state) : state;
    }

    @WrapOperation(method = "spawnSprintingParticles", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"))
    private BlockState sprintOnCopiedBlock(World world, BlockPos pos, Operation<BlockState> original) {
        BlockState state = original.call(world, pos);
        return state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(world, pos, state) : state;
    }
}
