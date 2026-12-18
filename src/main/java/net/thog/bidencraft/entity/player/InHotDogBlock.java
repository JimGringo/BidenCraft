package net.thog.bidencraft.entity.player;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.block.custom.HotDogMeatBlock;

public class InHotDogBlock {

    public static boolean isPlayerHeadInsideHotDog(PlayerEntity player){
        BlockPos headPos = BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ());

        var world = player.getEntityWorld();
        var state = world.getBlockState(headPos);
        return state.isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK);
    }
}
