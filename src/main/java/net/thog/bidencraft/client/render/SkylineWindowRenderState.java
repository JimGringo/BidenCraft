package net.thog.bidencraft.client.render;

import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.util.math.Direction;

import java.util.EnumSet;

public class SkylineWindowRenderState extends BlockEntityRenderState {
    public final EnumSet<Direction> sides = EnumSet.noneOf(Direction.class);
}
