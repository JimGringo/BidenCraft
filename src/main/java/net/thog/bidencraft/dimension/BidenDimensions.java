package net.thog.bidencraft.dimension;

import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;
import net.thog.bidencraft.BidenCraft;

import java.util.OptionalLong;

public class BidenDimensions {
    public static final RegistryKey<DimensionOptions> BIDEN_KEY = RegistryKey.of(RegistryKeys.DIMENSION,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia"));
    public static final RegistryKey<World> BIDEN_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia"));
    public static final RegistryKey<DimensionType> BIDEN_DIM_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia_type"));


    public static void bootstrapType(Registerable<DimensionType> context){
        context.register(BIDEN_DIM_TYPE, new DimensionType(
                OptionalLong.of(12000),
                        false,
                        false,
                        false,
                        true,
                        1.0,
                        true,
                        false,
                        0,
                        256,
                        256,
                        BlockTags.INFINIBURN_OVERWORLD,
                        DimensionTypes.OVERWORLD_ID,
                        1.0f,
                        new DimensionType.MonsterSettings(false, false, UniformIntProvider.create(0, 0), 0)));
    }
}
