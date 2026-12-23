package net.thog.bidencraft.client.render;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.BlockRenderLayers;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import net.thog.bidencraft.block.custom.DungeonBlock;
import net.thog.bidencraft.block.custom.PhantomBlock;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public class DungeonBlockModel extends WrapperBlockStateModel {

    public DungeonBlockModel(BlockStateModel plain) {
        super(plain);
    }

    public static int getColor(BlockState state, @Nullable BlockRenderView world, @Nullable BlockPos pos, int tintIndex) {
        BlockState mimic = world == null || pos == null ? null : DungeonBlock.getMimic(world, pos);
        if (mimic == null) return -1;
        if (world instanceof ClientWorld && mimic.isOf(Blocks.GRASS_BLOCK)) return -1;
        return MinecraftClient.getInstance().getBlockColors().getColor(mimic, world, pos, tintIndex);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockRenderView world, BlockPos pos, BlockState state, Random random,
                          Predicate<@Nullable Direction> cullTest) {
        if (state.getBlock() instanceof PhantomBlock && PhantomBlock.isSeenThrough()) return;

        BlockState mimic = DungeonBlock.getMimic(world, pos);
        BlockStateModel model = mimic == null ? null : getModel(mimic);
        if (model == null || !hasQuads(model)) {
            super.emitQuads(emitter, world, pos, state, random, cullTest);
            return;
        }

        BlockRenderLayer ownLayer = BlockRenderLayers.getBlockLayer(state);
        BlockRenderLayer mimicLayer = BlockRenderLayers.getBlockLayer(mimic);
        emitter.pushTransform(quad -> {
            if (quad.renderLayer() == null || quad.renderLayer() == ownLayer) quad.renderLayer(mimicLayer);
            return true;
        });
        model.emitQuads(emitter, world, pos, mimic, random, side -> side != null && isHidden(world, pos, state, mimic, side));
        emitter.popTransform();
    }

    @Override
    @Nullable
    public Object createGeometryKey(BlockRenderView world, BlockPos pos, BlockState state, Random random) {
        return null;
    }

    @Override
    public Sprite particleSprite(BlockRenderView world, BlockPos pos, BlockState state) {
        BlockState mimic = DungeonBlock.getMimic(world, pos);
        return mimic == null ? super.particleSprite(world, pos, state) : getModel(mimic).particleSprite(world, pos, mimic);
    }

    private static boolean isHidden(BlockRenderView world, BlockPos pos, BlockState state, BlockState mimic, Direction side) {
        BlockPos neighborPos = pos.offset(side);
        BlockState neighbor = world.getBlockState(neighborPos);
        if (!(neighbor.getBlock() instanceof PhantomBlock) || state.getBlock() instanceof PhantomBlock) {
            neighbor = DungeonBlock.getLook(world, neighborPos, neighbor);
        }
        return !Block.shouldDrawSide(mimic, neighbor, side);
    }

    private static boolean hasQuads(BlockStateModel model) {
        for (BlockModelPart part : model.getParts(Random.create(0L))) {
            if (!part.getQuads(null).isEmpty()) return true;
            for (Direction side : Direction.values()) {
                if (!part.getQuads(side).isEmpty()) return true;
            }
        }
        return false;
    }

    private static BlockStateModel getModel(BlockState state) {
        return MinecraftClient.getInstance().getBlockRenderManager().getModel(state);
    }
}
