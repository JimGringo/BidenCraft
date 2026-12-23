package net.thog.bidencraft.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.StackWithSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.thog.bidencraft.BidenCraft;

import java.util.ArrayList;
import java.util.List;

public class HotDogiaInventory {
    private static final AttachmentType<Saved> SAVED = AttachmentRegistry.create(
            Identifier.of(BidenCraft.MOD_ID, "hotdogia_inventory"),
            builder -> builder.persistent(Saved.CODEC).copyOnDeath());

    public static void register() {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            if (!BidenDimensions.isHotDogia(destination)) {
                restore(player);
            } else if (BidenDimensions.isRestricted(destination, player.getGameMode())) {
                save(player);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!BidenDimensions.isHotDogia(handler.player.getEntityWorld())) restore(handler.player);
        });
    }

    private static void save(ServerPlayerEntity player) {
        if (player.hasAttached(SAVED)) return;

        List<StackWithSlot> slots = takeAll(player.getInventory());
        player.onHandledScreenClosed();
        List<ItemStack> held = takeAll(player.getInventory()).stream().map(StackWithSlot::stack).toList();
        player.setAttached(SAVED, new Saved(slots, held));
    }

    private static void restore(ServerPlayerEntity player) {
        Saved saved = player.removeAttached(SAVED);
        if (saved == null) return;

        PlayerInventory inventory = player.getInventory();
        player.onHandledScreenClosed();
        List<StackWithSlot> gained = takeAll(inventory);
        saved.slots().forEach(entry -> inventory.setStack(entry.slot(), entry.stack().copy()));
        saved.held().forEach(stack -> inventory.offerOrDrop(stack.copy()));
        gained.forEach(entry -> inventory.offerOrDrop(entry.stack()));
    }

    private static List<StackWithSlot> takeAll(PlayerInventory inventory) {
        List<StackWithSlot> stacks = new ArrayList<>();
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty()) stacks.add(new StackWithSlot(slot, stack.copy()));
        }
        inventory.clear();
        return stacks;
    }

    private record Saved(List<StackWithSlot> slots, List<ItemStack> held) {
        private static final Codec<Saved> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StackWithSlot.CODEC.listOf().fieldOf("slots").forGetter(Saved::slots),
                ItemStack.CODEC.listOf().fieldOf("held").forGetter(Saved::held)
        ).apply(instance, Saved::new));
    }
}
