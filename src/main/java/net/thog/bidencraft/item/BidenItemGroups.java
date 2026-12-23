package net.thog.bidencraft.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;
import net.thog.bidencraft.block.BidenBlocks;

public class BidenItemGroups {
    public static final ItemGroup BIDEN_BLOCKS_GROUP = Registry.register(Registries.ITEM_GROUP, Identifier.of(BidenCraft.MOD_ID, "biden_blocks"),
            FabricItemGroup.builder().icon(() -> new ItemStack(BidenBlocks.MUDDY_DIRT)).displayName(Text.translatable("itemgroup.bidencraft.biden_blocks"))
                    .entries(((displayContext, entries) -> {
                        entries.add(BidenBlocks.MUDDY_DIRT);
                        entries.add(BidenBlocks.YELLOW_WALLPAPER);
                        entries.add(BidenBlocks.DAMP_CARPET);
                        entries.add(BidenBlocks.GOLDEN_LEAVES);
                        entries.add(BidenBlocks.HOT_DOG_MEAT_BLOCK);
                        entries.add(BidenBlocks.SKYLINE_WINDOW);
                        entries.add(BidenBlocks.DUNGEON_BLOCK);
                        entries.add(BidenBlocks.PHANTOM_BLOCK);
                    })).build());

    public static final ItemGroup BIDEN_ITEMS_GROUP = Registry.register(Registries.ITEM_GROUP, Identifier.of(BidenCraft.MOD_ID, "bidems"),
            FabricItemGroup.builder().icon(() -> new ItemStack(BidenItems.GOLDEN_GLIZZY)).displayName(Text.translatable("itemgroup.bidencraft.biden_items"))
                    .entries(((displayContext, entries) -> {
                        entries.add(BidenItems.GOLDEN_GLIZZY);
                    })).build());

    public static void registerItemGroups(){
        BidenCraft.LOGGER.info("Register Item Groups for " + BidenCraft.MOD_ID);
    }
}