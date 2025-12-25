package net.thog.bidencraft.helper;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.thog.bidencraft.block.BidenBlocks;

public class InMeatBlockCheck {
    public static boolean headInMeatBlock(MinecraftClient client, BlockPos pos){
        if (client == null || client.world == null) return false;
        return client.world.getBlockState(pos).isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK);
    }
}
