package net.thog.bidencraft.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class SkylineWindowBlockEntity extends BlockEntity {
    public SkylineWindowBlockEntity(BlockPos pos, BlockState state) {
        super(BidenBlockEntities.SKYLINE_WINDOW, pos, state);
    }
}
