package net.thog.bidencraft.client.render;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.thog.bidencraft.block.entity.SkylineWindowBlockEntity;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

public class SkylineWindowRenderer implements BlockEntityRenderer<SkylineWindowBlockEntity, SkylineWindowRenderState> {

    public SkylineWindowRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    @Override
    public SkylineWindowRenderState createRenderState() {
        return new SkylineWindowRenderState();
    }

    @Override
    public void updateRenderState(SkylineWindowBlockEntity entity, SkylineWindowRenderState state, float tickProgress,
                                  Vec3d cameraPos, ModelCommandRenderer.@Nullable CrumblingOverlayCommand crumblingOverlay) {
        BlockEntityRenderer.super.updateRenderState(entity, state, tickProgress, cameraPos, crumblingOverlay);
        state.sides.clear();

        World world = entity.getWorld();
        if (world == null) return;
        BlockPos pos = entity.getPos();
        BlockState self = entity.getCachedState();
        for (Direction side : Direction.values()) {
            if (Block.shouldDrawSide(self, world.getBlockState(pos.offset(side)), side)) {
                state.sides.add(side);
            }
        }
    }

    @Override
    public void render(SkylineWindowRenderState state, MatrixStack matrices,
                       OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        queue.submitCustom(matrices, BidenRenderLayers.SKY_WINDOW,
                (matricesEntry, vertices) -> renderSides(state.sides, matricesEntry.getPositionMatrix(), vertices));
    }

    private static void renderSides(EnumSet<Direction> sides, Matrix4f matrix, VertexConsumer vertices) {
        renderSide(sides, matrix, vertices, 0, 1, 0, 1, 1, 1, 1, 1, Direction.SOUTH);
        renderSide(sides, matrix, vertices, 0, 1, 1, 0, 0, 0, 0, 0, Direction.NORTH);
        renderSide(sides, matrix, vertices, 1, 1, 1, 0, 0, 1, 1, 0, Direction.EAST);
        renderSide(sides, matrix, vertices, 0, 0, 0, 1, 0, 1, 1, 0, Direction.WEST);
        renderSide(sides, matrix, vertices, 0, 1, 0, 0, 0, 0, 1, 1, Direction.DOWN);
        renderSide(sides, matrix, vertices, 0, 1, 1, 1, 1, 1, 0, 0, Direction.UP);
    }

    private static void renderSide(EnumSet<Direction> sides, Matrix4f matrix, VertexConsumer vertices,
                                   float x1, float x2, float y1, float y2,
                                   float z1, float z2, float z3, float z4, Direction side) {
        if (!sides.contains(side)) return;
        vertices.vertex(matrix, x1, y1, z1);
        vertices.vertex(matrix, x2, y1, z2);
        vertices.vertex(matrix, x2, y2, z3);
        vertices.vertex(matrix, x1, y2, z4);
    }
}
