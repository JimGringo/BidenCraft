package net.thog.bidencraft;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.registry.RegistryBuilder;
<<<<<<< Updated upstream
import net.minecraft.registry.RegistryKey;
=======
>>>>>>> Stashed changes
import net.minecraft.registry.RegistryKeys;
import net.thog.bidencraft.datagen.*;
import net.thog.bidencraft.dimension.BidenDimensions;

public class BidenCraftDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(BidenItemTagProvider::new);
		pack.addProvider(BidenBlockTagProvider::new);
		pack.addProvider(BidenModelProvider::new);
		pack.addProvider(BidenLootTableProvider::new);
		pack.addProvider(BidenWorldGenerator::new);
	}

	@Override
	public void buildRegistry(RegistryBuilder registryBuilder) {
		DataGeneratorEntrypoint.super.buildRegistry(registryBuilder);
		registryBuilder.addRegistry(RegistryKeys.DIMENSION_TYPE, BidenDimensions::bootstrapType);
	}
}
