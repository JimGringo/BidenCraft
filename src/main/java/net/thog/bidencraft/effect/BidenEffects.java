package net.thog.bidencraft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

public class BidenEffects {
    public static final RegistryEntry<StatusEffect> SinkInHotDog = registerStatusEffect("hotdogsinking",
            new HotDogSinkingEffect(StatusEffectCategory.NEUTRAL, 0x36ebab));
    public static final RegistryEntry<StatusEffect> TRUE_SIGHT = registerStatusEffect("true_sight",
            new TrueSightEffect(StatusEffectCategory.BENEFICIAL, 0xb79cf2));

    private static RegistryEntry<StatusEffect> registerStatusEffect(String name, StatusEffect statusEffect){
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(BidenCraft.MOD_ID, name), statusEffect);
    }

    public static void registerEffects(){
        BidenCraft.LOGGER.info("Register Effects for "+ BidenCraft.MOD_ID);
    }
}
