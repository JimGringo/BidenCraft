package net.thog.bidencraft.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public class BidenItems {
    public static final Item GOLDEN_GLIZZY = registerItem("hot_dog_with_mustard", new HotDogWithMustard(new Item.Settings().food(BidenFoodComponents.HOTDOG)));

    public static Item registerItem(String name, Item item){
        return Registry.register(Registries.ITEM, Identifier.of(BidenCraft.MOD_ID, name), item);
    }

    public static void registerBidenItems(){
        BidenCraft.LOGGER.info("Registering Mod Item for " + BidenCraft.MOD_ID);

        //ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {entries.add()})
    }
}
