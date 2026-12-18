package net.thog.bidencraft.item;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

import java.util.function.Function;

public class BidenItems {
    public static final Item GOLDEN_GLIZZY = registerItem("hot_dog_with_mustard", HotDogWithMustard::new,
            new Item.Settings().food(BidenFoodComponents.HOTDOG));

    public static Item registerItem(String name, Function<Item.Settings, Item> factory, Item.Settings settings){
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(BidenCraft.MOD_ID, name));
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }

    public static void registerBidenItems(){
        BidenCraft.LOGGER.info("Registering Mod Item for " + BidenCraft.MOD_ID);

        //ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {entries.add()})
    }
}
