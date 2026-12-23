package net.thog.bidencraft.client.portal;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalTransform;

import java.util.ArrayList;
import java.util.List;

public class PortalLight {
    private static final int UPDATE_INTERVAL = 4;
    private static volatile Long2IntMap levels = new Long2IntOpenHashMap();

    public static void tick(ClientWorld world) {
        if (world.getTime() % UPDATE_INTERVAL != 0) return;

        Long2IntMap updated = new Long2IntOpenHashMap();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof PortalEntity portal) spread(world, portal, updated);
        }
        Long2IntMap rims = new Long2IntOpenHashMap();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof PortalEntity portal) lightRim(world, portal, updated, rims);
        }
        merge(rims, updated);

        Long2IntMap old = levels;
        if (old.equals(updated)) return;
        levels = updated;
        LongSet sections = new LongOpenHashSet();
        findChanged(old, updated, sections);
        findChanged(updated, old, sections);
        for (LongIterator it = sections.iterator(); it.hasNext(); ) {
            long section = it.nextLong();
            MinecraftClient.getInstance().worldRenderer.scheduleChunkRender(
                    ChunkSectionPos.unpackX(section), ChunkSectionPos.unpackY(section), ChunkSectionPos.unpackZ(section));
        }
    }

    public static int brighten(BlockPos pos, int level) {
        Long2IntMap current = levels;
        return current.isEmpty() ? level : Math.max(level, current.get(pos.asLong()));
    }

    public static ChunkNibbleArray brighten(ChunkSectionPos section, ChunkNibbleArray light) {
        ChunkNibbleArray brightened = light;
        for (Long2IntMap.Entry entry : levels.long2IntEntrySet()) {
            long pos = entry.getLongKey();
            if (ChunkSectionPos.fromBlockPos(pos) != section.asLong()) continue;
            int x = BlockPos.unpackLongX(pos) & 15;
            int y = BlockPos.unpackLongY(pos) & 15;
            int z = BlockPos.unpackLongZ(pos) & 15;
            if (light.get(x, y, z) >= entry.getIntValue()) continue;
            if (brightened == light) brightened = light.copy();
            brightened.set(x, y, z, entry.getIntValue());
        }
        return brightened;
    }

    private static void spread(ClientWorld world, PortalEntity portal, Long2IntMap levels) {
        PortalTransform transform = portal.getTransform();
        Direction behind = portal.getDestinationFacing().getOpposite();
        LongSet opening = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        Long2IntMap reached = new Long2IntOpenHashMap();
        for (Vec3d center : openingCells(portal)) {
            BlockPos exit = BlockPos.ofFloored(transform.position(center.offset(portal.getFacing(), -1.0)));
            long to = exit.asLong();
            opening.add(to);
            int level = world.getLightLevel(LightType.BLOCK, BlockPos.ofFloored(center))
                    - Math.max(1, world.getBlockState(exit).getOpacity());
            if (level > 0) {
                reached.put(to, level);
                queue.enqueue(to);
            }
        }

        while (!queue.isEmpty()) {
            long pos = queue.dequeueLong();
            int level = reached.get(pos);
            for (Direction direction : Direction.values()) {
                if (direction == behind && opening.contains(pos)) continue;
                BlockPos next = BlockPos.fromLong(pos).offset(direction);
                BlockState state = world.getBlockState(next);
                int nextLevel = level - Math.max(1, state.getOpacity());
                if (nextLevel <= reached.get(next.asLong())) continue;
                reached.put(next.asLong(), nextLevel);
                queue.enqueue(next.asLong());
            }
        }
        merge(reached, levels);
    }

    private static void lightRim(ClientWorld world, PortalEntity portal, Long2IntMap levels, Long2IntMap rims) {
        for (Vec3d center : openingCells(portal)) {
            BlockPos front = BlockPos.ofFloored(center);
            BlockPos behind = BlockPos.ofFloored(portal.getTransform().position(center));
            int level = Math.max(world.getLightLevel(LightType.BLOCK, front), levels.get(front.asLong()));
            if (level > 0 && !world.getBlockState(behind).isOpaqueFullCube()) rims.mergeInt(behind.asLong(), level, Math::max);
        }
    }

    private static List<Vec3d> openingCells(PortalEntity portal) {
        Direction right = PortalTransform.right(portal.getFacing());
        Vec3d front = portal.getEntityPos().offset(portal.getFacing(), 0.5);
        List<Vec3d> cells = new ArrayList<>();
        for (int across = 0; across < portal.getPortalWidth(); across++) {
            for (int up = 0; up < portal.getPortalHeight(); up++) {
                cells.add(front.offset(right, across - (portal.getPortalWidth() - 1) / 2.0).add(0.0, up + 0.5, 0.0));
            }
        }
        return cells;
    }

    private static void merge(Long2IntMap from, Long2IntMap to) {
        from.long2IntEntrySet().forEach(entry -> to.mergeInt(entry.getLongKey(), entry.getIntValue(), Math::max));
    }

    private static void findChanged(Long2IntMap from, Long2IntMap to, LongSet sections) {
        for (Long2IntMap.Entry entry : from.long2IntEntrySet()) {
            long pos = entry.getLongKey();
            if (to.get(pos) == entry.getIntValue()) continue;
            int x = BlockPos.unpackLongX(pos);
            int y = BlockPos.unpackLongY(pos);
            int z = BlockPos.unpackLongZ(pos);
            for (int sx = x - 1 >> 4; sx <= x + 1 >> 4; sx++) {
                for (int sy = y - 1 >> 4; sy <= y + 1 >> 4; sy++) {
                    for (int sz = z - 1 >> 4; sz <= z + 1 >> 4; sz++) sections.add(ChunkSectionPos.asLong(sx, sy, sz));
                }
            }
        }
    }
}
