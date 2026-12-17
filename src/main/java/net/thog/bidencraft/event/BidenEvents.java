package net.thog.bidencraft.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.thog.bidencraft.dimension.BidenDimensions;
import net.thog.bidencraft.effect.BidenEffects;
import net.thog.bidencraft.entity.player.InHotDogBlock;

import java.util.HashMap;
import java.util.Map;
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

                    if ((t == REQUIRED_TICKS) && (player.interactionManager.getGameMode() != GameMode.CREATIVE && player.interactionManager.getGameMode() != GameMode.SPECTATOR)){
                        teleportToHotDogDimension(player);
                    }

                } else if (ticksInside.getOrDefault(id, 0) != 0) {
                    ticksInside.remove(id);
                }
            }
        });
    }

    public static void teleportToHotDogDimension(ServerPlayerEntity player){
        ServerWorld dimension = player.getServer().getWorld(BidenDimensions.BIDEN_LEVEL_KEY);

        if (dimension == null) {
            return;
        }
        player.clearStatusEffects();
        Vec3d targetPos = Vec3d.ofCenter(dimension.getSpawnPos());

        player.teleport(
                dimension,
                targetPos.x,
                targetPos.y,
                targetPos.z,
                player.getYaw(),
                player.getPitch()
        );
    }
}
