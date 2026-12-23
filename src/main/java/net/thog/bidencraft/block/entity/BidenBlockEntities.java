package net.thog.bidencraft.block.entity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.block.BidenBlocks;

public class BidenBlockEntities {

    public static final BlockEntityType<SkylineWindowBlockEntity> SKYLINE_WINDOW = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(BidenCraft.MOD_ID, "skyline_window"),
            FabricBlockEntityTypeBuilder.create(SkylineWindowBlockEntity::new, BidenBlocks.SKYLINE_WINDOW).build()
    );

    public static final BlockEntityType<DungeonBlockEntity> DUNGEON_BLOCK = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(BidenCraft.MOD_ID, "dungeon_block"),
            FabricBlockEntityTypeBuilder.create(DungeonBlockEntity::new, BidenBlocks.DUNGEON_BLOCK, BidenBlocks.PHANTOM_BLOCK).build()
    );

    public static void registerBlockEntities() {
        BidenCraft.LOGGER.info("Registering Block Entities for " + BidenCraft.MOD_ID);
    }
}
