package net.thog.bidencraft.client.portal;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.block.BlockState;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.thog.bidencraft.block.custom.DungeonBlock;
import net.thog.bidencraft.block.custom.PhantomBlock;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalTransform;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PortalOcclusion {
    private static final double MARGIN = 0.15;
    private static final double MIN_DISTANCE = 0.5;
    private static final int MAX_CELLS = 8192;
    private static final long KEEP_VISIBLE_MS = 250L;

    private static final Map<List<UUID>, Long> LAST_VISIBLE = new HashMap<>();

    public static boolean isHidden(World world, Vec3d eye, @Nullable PortalEntity entrance, PortalEntity portal, List<UUID> path) {
        List<UUID> key = new ArrayList<>(path);
        key.add(portal.getUuid());
        long now = Util.getMeasuringTimeMs();
        if (canSee(world, eye, entrance, portal)) {
            LAST_VISIBLE.put(key, now);
            return false;
        }

        LAST_VISIBLE.values().removeIf(time -> now - time > KEEP_VISIBLE_MS);
        return !LAST_VISIBLE.containsKey(key);
    }

    static boolean canSee(World world, Vec3d eye, @Nullable PortalEntity entrance, PortalEntity portal) {
        if (portal.distanceInFront(eye) < MIN_DISTANCE) return true;
        Sight sight = new Sight(eye, portal);
        LongArrayList queue = new LongArrayList();
        LongSet seen = new LongOpenHashSet();
        if (entrance == null) {
            BlockPos start = BlockPos.ofFloored(eye);
            if (isWall(world, start, world.getBlockState(start))) return true;
            queue.add(start.asLong());
        } else {
            for (BlockPos cell : openingCells(entrance.getDestinationCenter(), entrance.getDestinationFacing(), entrance)) {
                if (sight.contains(cell) && !isWall(world, cell, world.getBlockState(cell))) queue.add(cell.asLong());
            }
        }
        seen.addAll(queue);

        LongSet goal = new LongOpenHashSet();
        for (BlockPos cell : openingCells(portal.getEntityPos(), portal.getFacing(), portal)) goal.add(cell.asLong());

        BlockPos.Mutable next = new BlockPos.Mutable();
        while (!queue.isEmpty()) {
            long pos = queue.popLong();
            if (goal.contains(pos)) return true;
            if (seen.size() > MAX_CELLS) return true;
            for (Direction direction : sight.steps) {
                next.set(pos).move(direction);
                if (!sight.leadsAway(next, direction) || !sight.contains(next)
                        || entrance != null && !isBeyond(entrance, next) || !seen.add(next.asLong())) continue;
                if (!isWall(world, next, world.getBlockState(next))) queue.add(next.asLong());
            }
        }
        return false;
    }

    private static boolean isWall(World world, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof PhantomBlock && PhantomBlock.isSeenThrough()) return false;
        if (state.getBlock() instanceof DungeonBlock) state = DungeonBlock.getLook(world, pos, state);
        return state.isOpaqueFullCube();
    }

    private static boolean isBeyond(PortalEntity entrance, BlockPos pos) {
        Direction facing = entrance.getDestinationFacing();
        return Vec3d.ofCenter(pos).subtract(entrance.getDestinationCenter()).dotProduct(Vec3d.of(facing.getVector())) > 0.0;
    }

    private static List<BlockPos> openingCells(Vec3d edge, Direction facing, PortalEntity size) {
        Direction right = PortalTransform.right(facing);
        Vec3d front = edge.offset(facing, 0.5);
        List<BlockPos> cells = new ArrayList<>();
        for (int across = 0; across < size.getPortalWidth(); across++) {
            for (int up = 0; up < size.getPortalHeight(); up++) {
                cells.add(BlockPos.ofFloored(front.offset(right, across - (size.getPortalWidth() - 1) / 2.0).add(0.0, up + 0.5, 0.0)));
            }
        }
        return cells;
    }

    private static class Sight {
        private final Vec3d eye;
        private final BlockPos eyeCell;
        private final Vec3d center;
        private final Direction.Axis depthAxis;
        private final Direction.Axis sideAxis;
        private final double depth;
        private final double halfWidth;
        private final double height;
        private final List<Direction> steps;

        private Sight(Vec3d eye, PortalEntity portal) {
            this.eye = eye;
            this.eyeCell = BlockPos.ofFloored(eye);
            this.center = portal.getEntityPos();
            this.depthAxis = portal.getFacing().getAxis();
            this.sideAxis = PortalTransform.right(portal.getFacing()).getAxis();
            this.depth = portal.distanceInFront(eye);
            this.halfWidth = portal.getPortalWidth() / 2.0;
            this.height = portal.getPortalHeight();

            Direction inward = portal.getFacing().getOpposite();
            this.steps = new ArrayList<>();
            for (Direction direction : Direction.values()) {
                if (direction.getAxis() != this.depthAxis) this.steps.add(direction);
            }
            this.steps.add(inward);
        }

        private boolean leadsAway(BlockPos pos, Direction direction) {
            int offset = pos.getComponentAlongAxis(direction.getAxis()) - this.eyeCell.getComponentAlongAxis(direction.getAxis());
            return offset * direction.getDirection().offset() >= 0;
        }

        private boolean contains(BlockPos pos) {
            double toPortal = this.center.getComponentAlongAxis(this.depthAxis) - this.eye.getComponentAlongAxis(this.depthAxis);
            double entry = pos.getComponentAlongAxis(this.depthAxis) - this.eye.getComponentAlongAxis(this.depthAxis);
            double near = Math.min(entry * Math.signum(toPortal), (entry + 1.0) * Math.signum(toPortal));
            if (near > this.depth || near + 1.0 < 0.0) return false;

            double from = MathHelper.clamp(near / this.depth, 0.0, 1.0);
            double to = MathHelper.clamp((near + 1.0) / this.depth, 0.0, 1.0);
            double side = this.center.getComponentAlongAxis(this.sideAxis);
            return overlaps(pos.getComponentAlongAxis(this.sideAxis), this.eye.getComponentAlongAxis(this.sideAxis),
                    side - this.halfWidth, side + this.halfWidth, from, to)
                    && overlaps(pos.getY(), this.eye.y, this.center.y, this.center.y + this.height, from, to);
        }

        private static boolean overlaps(int cell, double eye, double min, double max, double from, double to) {
            double low = Math.min(MathHelper.lerp(from, eye, min), MathHelper.lerp(to, eye, min)) - MARGIN;
            double high = Math.max(MathHelper.lerp(from, eye, max), MathHelper.lerp(to, eye, max)) + MARGIN;
            return cell + 1.0 > low && cell < high;
        }
    }
}
