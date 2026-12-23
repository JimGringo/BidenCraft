package net.thog.bidencraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.BlockStateModelGenerator;
import net.minecraft.client.data.ItemModelGenerator;
import net.minecraft.client.data.Models;
import net.minecraft.client.data.TexturedModel;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.item.BidenItems;

public class BidenModelProvider extends FabricModelProvider {

    public BidenModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        blockStateModelGenerator.registerSingleton(BidenBlocks.MUDDY_DIRT, TexturedModel.CUBE_BOTTOM_TOP);
        blockStateModelGenerator.registerSingleton(BidenBlocks.YELLOW_WALLPAPER, TexturedModel.CUBE_COLUMN);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.DAMP_CARPET);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.GOLDEN_LEAVES);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.HOT_DOG_MEAT_BLOCK);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.SKYLINE_WINDOW);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.DUNGEON_BLOCK);
        blockStateModelGenerator.registerSimpleCubeAll(BidenBlocks.PHANTOM_BLOCK);

    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(BidenItems.GOLDEN_GLIZZY, Models.GENERATED);
    }
}
