package net.thog.bidencraft;

import net.fabricmc.api.ModInitializer;
import net.thog.bidencraft.block.BidenBlocks;
import net.thog.bidencraft.block.entity.BidenBlockEntities;
import net.thog.bidencraft.command.BidenCommands;
import net.thog.bidencraft.dimension.HotDogiaInventory;
import net.thog.bidencraft.dimension.HotDogiaSpawn;
import net.thog.bidencraft.effect.BidenEffects;
import net.thog.bidencraft.event.BidenEvents;
import net.thog.bidencraft.item.BidenItemGroups;
import net.thog.bidencraft.item.BidenItems;
import net.thog.bidencraft.portal.BidenPortals;
import net.thog.bidencraft.sound.BidenSounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BidenCraft implements ModInitializer {
	public static final String MOD_ID = "bidencraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BidenItemGroups.registerItemGroups();
		BidenEffects.registerEffects();
		BidenItems.registerBidenItems();
		BidenBlocks.registerBidenBlocks();
		BidenBlockEntities.registerBlockEntities();
		BidenPortals.registerPortals();
		BidenCommands.registerCommands();
		BidenEvents.registerBidenEvents();
		HotDogiaInventory.register();
		HotDogiaSpawn.register();
		BidenSounds.registerSounds();
	}
}