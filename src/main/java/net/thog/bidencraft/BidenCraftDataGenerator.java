package net.thog.bidencraft;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.thog.bidencraft.datagen.BidenBlockTagProvider;
import net.thog.bidencraft.datagen.BidenItemTagProvider;
import net.thog.bidencraft.datagen.BidenLootTableProvider;
import net.thog.bidencraft.datagen.BidenModelProvider;

public class BidenCraftDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(BidenItemTagProvider::new);
		pack.addProvider(BidenBlockTagProvider::new);
		pack.addProvider(BidenModelProvider::new);
		pack.addProvider(BidenLootTableProvider::new);
	}
}
