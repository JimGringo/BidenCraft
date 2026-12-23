package net.thog.bidencraft.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.thog.bidencraft.block.entity.DungeonBlockEntity;
import org.jspecify.annotations.Nullable;

public class DungeonBlock extends BlockWithEntity {
    public static final MapCodec<DungeonBlock> CODEC = createCodec(DungeonBlock::new);
    public static final IntProperty LIGHT = Properties.LEVEL_15;
    public static final IntProperty OPACITY = IntProperty.of("opacity", 0, 15);

    public DungeonBlock(Settings settings) {
        super(settings);
        setDefaultState(withLook(getDefaultState(), null));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIGHT, OPACITY);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DungeonBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                         PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!player.isCreative() || !(stack.getItem() instanceof BlockItem item) || item.getBlock() instanceof DungeonBlock) {
            return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        }
        if (item.getBlock().getDefaultState().getRenderType() != BlockRenderType.MODEL) {
            return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        }

        copy(world, pos, state, getPlacedState(item.getBlock(), world, pos, player, hand, stack, hit));
        return ActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!player.isCreative() || !player.isSneaking() || !player.getMainHandStack().isEmpty()) return ActionResult.PASS;

        copy(world, pos, state, null);
        return ActionResult.SUCCESS;
    }

    private static BlockState getPlacedState(Block block, World world, BlockPos pos, PlayerEntity player, Hand hand,
                                             ItemStack stack, BlockHitResult hit) {
        BlockState placed = block.getPlacementState(new ItemPlacementContext(world, player, hand, stack, hit) {
            @Override
            public BlockPos getBlockPos() {
                return pos;
            }
        });
        return placed == null ? block.getDefaultState() : placed;
    }

    @Override
    protected void spawnBreakParticles(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        super.spawnBreakParticles(world, player, pos, getLook(world, pos, state));
    }

    public static BlockState getLook(BlockView world, BlockPos pos, BlockState state) {
        BlockState mimic = getMimic(world, pos);
        return mimic == null ? state : mimic;
    }

    @Nullable
    public static BlockState getMimic(BlockView world, BlockPos pos) {
        return world.getBlockEntityRenderData(pos) instanceof BlockState mimic ? mimic : null;
    }

    public static boolean suffocates(BlockState state, BlockView world, BlockPos pos) {
        BlockState mimic = getMimic(world, pos);
        return mimic == null || mimic.shouldSuffocate(world, pos);
    }

    public static boolean blocksVision(BlockState state, BlockView world, BlockPos pos) {
        BlockState mimic = getMimic(world, pos);
        return mimic == null || mimic.shouldBlockVision(world, pos);
    }

    private void copy(World world, BlockPos pos, BlockState state, @Nullable BlockState mimic) {
        if (world.isClient() || !(world.getBlockEntity(pos) instanceof DungeonBlockEntity dungeonBlock)) return;

        world.setBlockState(pos, withLook(state, mimic));
        dungeonBlock.setMimic(mimic);
    }

    protected BlockState withLook(BlockState state, @Nullable BlockState mimic) {
        return state
                .with(LIGHT, mimic == null ? 0 : mimic.getLuminance())
                .with(OPACITY, mimic == null ? 15 : mimic.getOpacity());
    }

    @Override
    protected int getOpacity(BlockState state) {
        return state.get(OPACITY);
    }

    @Override
    protected boolean isTransparent(BlockState state) {
        return state.get(OPACITY) == 0;
    }

    @Override
    protected float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
        BlockState mimic = getMimic(world, pos);
        return mimic == null ? 0.2F : mimic.getAmbientOcclusionLightLevel(world, pos);
    }
}
