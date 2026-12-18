package net.thog.bidencraft.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
<<<<<<< Updated upstream
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.thog.bidencraft.dimension.BidenDimensions;
import net.thog.bidencraft.effect.BidenEffects;
=======
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.Heightmap;
import net.thog.bidencraft.block.custom.HotDogMeatBlock;
import net.thog.bidencraft.dimension.BidenDimensions;
>>>>>>> Stashed changes
import net.thog.bidencraft.entity.player.InHotDogBlock;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BidenEvents {
    private static final int REQUIRED_TICKS = 40;
    private static final Map<UUID, Integer> ticksInside = new HashMap<>();
    public static void registerBidenEvents(){
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()){

                UUID id = player.getUuid();
                boolean inside = InHotDogBlock.isPlayerHeadInsideHotDog(player);

                if (inside){
                    int t = ticksInside.getOrDefault(id, 0) + 1;
                    ticksInside.put(id, t);

                    if ((t == REQUIRED_TICKS) && !(player.isCreative() || player.isSpectator())){
                        teleportToHotDogDimension(player);
                    }

                } else if (ticksInside.getOrDefault(id, 0) != 0) {
                    ticksInside.remove(id);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server ->{
            ticksInside.clear();
            HotDogMeatBlock.clearSoundCooldowns();
        });
    }

    public static void teleportToHotDogDimension(ServerPlayerEntity player){
<<<<<<< Updated upstream
        ServerWorld dimension = player.getServer().getWorld(BidenDimensions.BIDEN_LEVEL_KEY);
=======
        ServerWorld dimension = player.getEntityWorld().getServer().getWorld(BidenDimensions.BIDEN_LEVEL_KEY);
>>>>>>> Stashed changes

        if (dimension == null) {
            return;
        }
        player.clearStatusEffects();

        BlockPos spawn = dimension.getSpawnPoint().getPos();
        dimension.getChunk(ChunkSectionPos.getSectionCoord(spawn.getX()), ChunkSectionPos.getSectionCoord(spawn.getZ()));
        int y = dimension.getTopY(Heightmap.Type.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
//        Vec3d targetPos = Vec3d.ofCenter(dimension.getSpawnPoint().getPos());

        player.teleport(
                dimension,
                spawn.getX() + 0.5,
                y,
                spawn.getZ() + 0.5,
                Set.of(),
                player.getYaw(),
                player.getPitch(),
                false
        );
    }
}
