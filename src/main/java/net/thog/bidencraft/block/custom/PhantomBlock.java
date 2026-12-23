package net.thog.bidencraft.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.thog.bidencraft.effect.BidenEffects;
import org.jspecify.annotations.Nullable;

public class PhantomBlock extends DungeonBlock {
    public static final MapCodec<PhantomBlock> CODEC = createCodec(PhantomBlock::new);

    private static volatile boolean seenThrough;

    public PhantomBlock(Settings settings) {
        super(settings);
    }

    public static boolean isSeenThrough() {
        return seenThrough;
    }

    public static void setSeenThrough(boolean seenThrough) {
        PhantomBlock.seenThrough = seenThrough;
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIGHT);
    }

    @Override
    protected BlockState withLook(BlockState state, @Nullable BlockState mimic) {
        return state.with(LIGHT, mimic == null ? 0 : mimic.getLuminance());
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return hasTrueSight(context) ? VoxelShapes.empty() : super.getOutlineShape(state, world, pos, context);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return hasTrueSight(context) ? VoxelShapes.empty() : super.getCollisionShape(state, world, pos, context);
    }

    private static boolean hasTrueSight(ShapeContext context) {
        return context instanceof EntityShapeContext entityContext
                && entityContext.getEntity() instanceof LivingEntity living
                && living.hasStatusEffect(BidenEffects.TRUE_SIGHT);
    }

    @Override
    protected int getOpacity(BlockState state) {
        return 0;
    }

    @Override
    protected boolean isTransparent(BlockState state) {
        return true;
    }

    @Override
    protected float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
        return seenThrough ? 1.0F : super.getAmbientOcclusionLightLevel(state, world, pos);
    }
}
