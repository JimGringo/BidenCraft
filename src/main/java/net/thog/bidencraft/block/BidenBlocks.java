package net.thog.bidencraft.block;

import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.block.custom.HotDogMeatBlock;

public class BidenBlocks {

    public static final Block MUDDY_DIRT = registerBlock("muddy_dirt", new Block(AbstractBlock.Settings.create().strength(0.5f).sounds(BlockSoundGroup.MUD)));
    public static final Block YELLOW_WALLPAPER = registerBlock("yellow_wallpaper", new Block(AbstractBlock.Settings.create()
            .strength(-1, 300000)
            .allowsSpawning(Blocks::never)
            .sounds(BlockSoundGroup.WOOD)
    ));
    public static final Block DAMP_CARPET = registerBlock("damp_carpet", new Block(AbstractBlock.Settings.create()
            .strength(-1, 300000)
            .allowsSpawning(Blocks::never)
            .sounds(BlockSoundGroup.MUD)));
    public static final Block GOLDEN_LEAVES = registerBlock("golden_leaves", createLeavesBlock(BlockSoundGroup.GRASS));

    public static final Block HOT_DOG_MEAT_BLOCK = registerBlock("hot_dog_meat_block", new HotDogMeatBlock(AbstractBlock.Settings.create()
            .strength(-1)
            //.nonOpaque()
            //.dynamicBounds()
            //.solidBlock(Blocks::always)
            ));

    private static Block registerBlock(String name, Block block){
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(BidenCraft.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block){
        Registry.register(Registries.ITEM, Identifier.of(BidenCraft.MOD_ID, name), new BlockItem(block, new Item.Settings()));
    }

    public static void registerBidenBlocks(){
        BidenCraft.LOGGER.info("Registering Blocks for " + BidenCraft.MOD_ID);
    }

    public static Block createLeavesBlock(BlockSoundGroup soundGroup) {
        return new LeavesBlock(
                AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_GREEN)
                        .strength(0.2F)
                        .ticksRandomly()
                        .sounds(soundGroup)
                        .nonOpaque()
                        .allowsSpawning(Blocks::canSpawnOnLeaves)
                        .suffocates(Blocks::never)
                        .blockVision(Blocks::never)
                        .burnable()
                        .pistonBehavior(PistonBehavior.DESTROY)
                        .solidBlock(Blocks::never)
        );
    }
}
