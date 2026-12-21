package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.thog.bidencraft.block.custom.DungeonBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerDungeonBlockMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @WrapOperation(method = "updateBlockBreakingProgress", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;getSoundGroup()Lnet/minecraft/sound/BlockSoundGroup;"))
    private BlockSoundGroup hitCopiedBlock(BlockState state, Operation<BlockSoundGroup> original, BlockPos pos, Direction side) {
        return original.call(state.getBlock() instanceof DungeonBlock ? DungeonBlock.getLook(client.world, pos, state) : state);
    }
}
