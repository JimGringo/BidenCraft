package net.thog.bidencraft.client.render;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.thog.bidencraft.block.custom.PhantomBlock;
import net.thog.bidencraft.effect.BidenEffects;

public class PhantomSight {
    private static final int EXTRA_CHUNKS = 3;

    public static void tick(MinecraftClient client) {
        boolean seenThrough = client.player != null && client.player.hasStatusEffect(BidenEffects.TRUE_SIGHT);
        if (seenThrough == PhantomBlock.isSeenThrough()) return;

        PhantomBlock.setSeenThrough(seenThrough);
        if (client.player != null && client.world != null) redraw(client);
    }

    private static void redraw(MinecraftClient client) {
        LongSet sections = new LongOpenHashSet();
        ChunkPos center = client.player.getChunkPos();
        int radius = client.options.getClampedViewDistance() + EXTRA_CHUNKS;
        for (int x = center.x - radius; x <= center.x + radius; x++) {
            for (int z = center.z - radius; z <= center.z + radius; z++) {
                WorldChunk chunk = client.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity.getCachedState().getBlock() instanceof PhantomBlock) addSections(blockEntity.getPos(), sections);
                }
            }
        }

        for (LongIterator it = sections.iterator(); it.hasNext(); ) {
            long section = it.nextLong();
            client.worldRenderer.scheduleChunkRender(
                    ChunkSectionPos.unpackX(section), ChunkSectionPos.unpackY(section), ChunkSectionPos.unpackZ(section));
        }
    }

    private static void addSections(BlockPos pos, LongSet sections) {
        for (int x = pos.getX() - 1 >> 4; x <= pos.getX() + 1 >> 4; x++) {
            for (int y = pos.getY() - 1 >> 4; y <= pos.getY() + 1 >> 4; y++) {
                for (int z = pos.getZ() - 1 >> 4; z <= pos.getZ() + 1 >> 4; z++) sections.add(ChunkSectionPos.asLong(x, y, z));
            }
        }
    }
}
