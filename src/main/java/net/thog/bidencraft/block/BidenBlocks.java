package net.thog.bidencraft.block;

import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.TintedParticleEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.block.custom.DungeonBlock;
import net.thog.bidencraft.block.custom.HotDogMeatBlock;
import net.thog.bidencraft.block.custom.PhantomBlock;
import net.thog.bidencraft.block.custom.SkylineWindowBlock;

import java.util.function.Function;

public class BidenBlocks {

    public static final Block MUDDY_DIRT = registerBlock("muddy_dirt", Block::new, AbstractBlock.Settings.create()
            .strength(0.5f)
            .sounds(BlockSoundGroup.MUD));
    public static final Block YELLOW_WALLPAPER = registerBlock("yellow_wallpaper", Block::new, AbstractBlock.Settings.create()
            .strength(-1, 300000)
            .allowsSpawning(Blocks::never)
            .sounds(BlockSoundGroup.WOOD)
    );
    public static final Block DAMP_CARPET = registerBlock("damp_carpet", Block::new, AbstractBlock.Settings.create()
            .strength(-1, 300000)
            .allowsSpawning(Blocks::never)
            .sounds(BlockSoundGroup.MUD));

    public static final Block GOLDEN_LEAVES = registerBlock("golden_leaves",
            settings -> new UntintedParticleLeavesBlock(0.01F, TintedParticleEffect
                    .create(ParticleTypes.TINTED_LEAVES, 0xFFEAC530), settings),
            createLeavesSettings(BlockSoundGroup.GRASS));

    public static final Block HOT_DOG_MEAT_BLOCK = registerBlock("hot_dog_meat_block", HotDogMeatBlock::new, AbstractBlock.Settings.create()
            .strength(-1)
            //.nonOpaque()
            //.dynamicBounds()
            //.solidBlock(Blocks::always)
            );

    public static final Block SKYLINE_WINDOW = registerBlock("skyline_window", SkylineWindowBlock::new, AbstractBlock.Settings.create()
            .strength(-1)
            .sounds(BlockSoundGroup.GLASS)
            .allowsSpawning(Blocks::never)
    );

    public static final Block DUNGEON_BLOCK = registerBlock("dungeon_block", DungeonBlock::new, AbstractBlock.Settings.create()
            .strength(-1)
            .nonOpaque()
            .luminance(state -> state.get(DungeonBlock.LIGHT))
            .suffocates(DungeonBlock::suffocates)
            .blockVision(DungeonBlock::blocksVision)
    );

    public static final Block PHANTOM_BLOCK = registerBlock("phantom_block", PhantomBlock::new, AbstractBlock.Settings.create()
            .strength(-1)
            .nonOpaque()
            .luminance(state -> state.get(DungeonBlock.LIGHT))
            .suffocates(Blocks::never)
            .blockVision(Blocks::never)
    );

    private static Block registerBlock(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(BidenCraft.MOD_ID, name));
        Block block = factory.apply(settings.registryKey(key));
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, key, block);
    }

    private static void registerBlockItem(String name, Block block) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(BidenCraft.MOD_ID, name));
        Registry.register(Registries.ITEM, key,
                new BlockItem(block, new Item.Settings().registryKey(key).useBlockPrefixedTranslationKey()));
    }

    public static void registerBidenBlocks(){
        BidenCraft.LOGGER.info("Registering Blocks for " + BidenCraft.MOD_ID);
    }

    public static AbstractBlock.Settings createLeavesSettings(BlockSoundGroup soundGroup) {
        return AbstractBlock.Settings.create()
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
                .solidBlock(Blocks::never);
    }
}
