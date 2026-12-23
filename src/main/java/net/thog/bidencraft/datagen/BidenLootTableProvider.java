package net.thog.bidencraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.registry.RegistryWrapper;
import net.thog.bidencraft.block.BidenBlocks;

import java.util.concurrent.CompletableFuture;

public class BidenLootTableProvider extends FabricBlockLootTableProvider {
    public BidenLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        addDrop(BidenBlocks.MUDDY_DIRT);
        addDrop(BidenBlocks.SKYLINE_WINDOW);
        addDrop(BidenBlocks.DUNGEON_BLOCK);
        addDrop(BidenBlocks.PHANTOM_BLOCK);
    }
}
