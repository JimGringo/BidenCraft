package net.thog.bidencraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.thog.bidencraft.effect.BidenEffects;

public class HotDogWithMustard extends Item {
    public HotDogWithMustard(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);

        if(!world.isClient()){
            user.addStatusEffect(new StatusEffectInstance(BidenEffects.SinkInHotDog, 200, 0, false, false, false));
        }

        return result;
    }
}
