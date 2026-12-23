package net.thog.bidencraft.client.fog;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkStatus;
import net.thog.bidencraft.entity.player.InHotDogBlock;

public class MeatFog {
    private static final float MEAT_RANGE = 2.0F;
    private static final float SKY_HIDDEN_RANGE = 24.0F;
    private static final float CLEAR_RANGE = 320.0F;
    private static final int FADE_TICKS = 20;
    private static final int CLOSE_TICKS = 14;
    private static final float FADE_SPEED = (float) Math.pow(MEAT_RANGE / CLEAR_RANGE, 1.0 / FADE_TICKS);
    private static final int MIN_WAIT_TICKS = 20;
    private static final int MAX_WAIT_TICKS = 200;
    private static final int READY_CHUNKS = 3;

    private static float range = CLEAR_RANGE;
    private static float lastRange = CLEAR_RANGE;
    private static boolean inside;
    private static boolean closed;
    private static boolean arrived;
    private static int waited;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            reset();
            return;
        }
        if (client.isPaused()) {
            lastRange = range;
            return;
        }

        lastRange = range;
        inside = player.isAlive() && InHotDogBlock.isPlayerHeadInsideHotDog(player);
        if (inside) {
            if (range > MEAT_RANGE) range = Math.max(MEAT_RANGE, range * FADE_SPEED);
            else if (!player.isSpectator()) range = Math.max(0.0F, range - MEAT_RANGE / CLOSE_TICKS);
            closed = range == 0.0F;
            arrived = false;
            waited = 0;
        } else if (closed) {
            if (isReady(client, player)) {
                closed = false;
                arrived = true;
            }
        } else if (range < CLEAR_RANGE) {
            range = Math.min(CLEAR_RANGE, (range + 0.15F) * (arrived ? 1.09F : 1.3F));
        }
    }

    public static boolean hideLoading() {
        if (!inside && !closed) return false;
        lastRange = range = 0.0F;
        closed = true;
        waited = 0;
        return true;
    }

    public static boolean hidesSky() {
        return inside && Math.max(lastRange, range) <= SKY_HIDDEN_RANGE;
    }

    public static float getRange(float tickProgress) {
        return MathHelper.lerp(tickProgress, lastRange, range);
    }

    public static float getStrength(float range) {
        return 1.0F - MathHelper.clamp((float) (Math.log(range / SKY_HIDDEN_RANGE) / Math.log(CLEAR_RANGE / SKY_HIDDEN_RANGE)), 0.0F, 1.0F);
    }

    private static boolean isReady(MinecraftClient client, ClientPlayerEntity player) {
        if (!player.networkHandler.isLoaded()) return false;
        if (++waited < MIN_WAIT_TICKS) return false;
        return waited > MAX_WAIT_TICKS || hasChunks(client, player.getChunkPos()) && client.worldRenderer.isTerrainRenderComplete();
    }

    private static boolean hasChunks(MinecraftClient client, ChunkPos center) {
        int radius = Math.min(READY_CHUNKS, client.options.getClampedViewDistance());
        for (int x = center.x - radius; x <= center.x + radius; x++) {
            for (int z = center.z - radius; z <= center.z + radius; z++) {
                if (client.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false) == null) return false;
            }
        }
        return true;
    }

    private static void reset() {
        lastRange = range = CLEAR_RANGE;
        inside = false;
        closed = false;
        arrived = false;
        waited = 0;
    }
}
