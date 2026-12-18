package net.thog.bidencraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class BidenWorldGenerator extends FabricDynamicRegistryProvider {
    public BidenWorldGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup registries, Entries entries) {
<<<<<<< Updated upstream
        entries.addAll(registries.getWrapperOrThrow(RegistryKeys.DIMENSION_TYPE));
=======
        entries.addAll(registries.getOrThrow(RegistryKeys.DIMENSION_TYPE));
>>>>>>> Stashed changes
    }

    @Override
    public String getName() {
        return "World Gen";
    }
}
