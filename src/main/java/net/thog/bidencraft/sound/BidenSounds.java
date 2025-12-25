package net.thog.bidencraft.sound;

import com.jcraft.jorbis.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public class BidenSounds {

    public static final SoundEvent SINKING_IN_MEAT = registerSoundEvent("sinking_in_meat");

    private static SoundEvent registerSoundEvent(String name){
        Identifier id = Identifier.of(BidenCraft.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void registerSounds(){
        BidenCraft.LOGGER.info("Registering Mod Sounds for " + BidenCraft.MOD_ID);
    }
}
