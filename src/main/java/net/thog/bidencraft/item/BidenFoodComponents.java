package net.thog.bidencraft.item;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.thog.bidencraft.effect.BidenEffects;

public class BidenFoodComponents {
    public static final FoodComponent HOTDOG = new FoodComponent
            .Builder()
            .nutrition(6)
            .alwaysEdible()
            .saturationModifier(6f)
            .build();
}
