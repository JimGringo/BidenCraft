package net.thog.bidencraft.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.thog.bidencraft.BidenCraft;

import java.util.Optional;

public class HotDogiaSpawn {
    private static final int PRELOAD_CHUNKS = 5;
    private static final AttachmentType<Home> HOME = AttachmentRegistry.create(
            Identifier.of(BidenCraft.MOD_ID, "hotdogia_home"),
            builder -> builder.persistent(Home.CODEC).copyOnDeath());

    public static void register() {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            if (!BidenDimensions.isHotDogia(destination)) {
                restore(player);
            } else if (!player.hasAttached(HOME)) {
                player.setAttached(HOME, new Home(Optional.ofNullable(player.getRespawn())));
                player.setSpawnPoint(null, false);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!BidenDimensions.isHotDogia(handler.player.getEntityWorld())) restore(handler.player);
        });
    }

    public static void preload(ServerWorld dimension) {
        dimension.getChunkManager().addTicket(ChunkTicketType.PLAYER_SPAWN, new ChunkPos(dimension.getSpawnPoint().getPos()), PRELOAD_CHUNKS);
    }

    public static Vec3d getPosition(ServerWorld dimension) {
        BlockPos spawn = dimension.getSpawnPoint().getPos();
        dimension.getChunk(ChunkSectionPos.getSectionCoord(spawn.getX()), ChunkSectionPos.getSectionCoord(spawn.getZ()));
        int y = dimension.getTopY(Heightmap.Type.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
        return new Vec3d(spawn.getX() + 0.5, y, spawn.getZ() + 0.5);
    }

    private static void restore(ServerPlayerEntity player) {
        Home home = player.removeAttached(HOME);
        if (home != null) player.setSpawnPoint(home.respawn().orElse(null), false);
    }

    private record Home(Optional<ServerPlayerEntity.Respawn> respawn) {
        private static final Codec<Home> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ServerPlayerEntity.Respawn.CODEC.optionalFieldOf("respawn").forGetter(Home::respawn)
        ).apply(instance, Home::new));
    }
}
