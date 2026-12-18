package net.thog.bidencraft.dimension;

import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
<<<<<<< Updated upstream
=======
import net.minecraft.registry.entry.RegistryEntryList;
>>>>>>> Stashed changes
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
<<<<<<< Updated upstream
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;
import net.thog.bidencraft.BidenCraft;

import java.util.OptionalLong;

=======
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionType;
import net.thog.bidencraft.BidenCraft;

>>>>>>> Stashed changes
public class BidenDimensions {
    public static final RegistryKey<DimensionOptions> BIDEN_KEY = RegistryKey.of(RegistryKeys.DIMENSION,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia"));
    public static final RegistryKey<World> BIDEN_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia"));
    public static final RegistryKey<DimensionType> BIDEN_DIM_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
            Identifier.of(BidenCraft.MOD_ID, "hotdogia_type"));

<<<<<<< Updated upstream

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
=======
    public static void bootstrapType(Registerable<DimensionType> context) {
        EnvironmentAttributeMap attributes = EnvironmentAttributeMap.builder()
                .with(EnvironmentAttributes.BED_RULE_GAMEPLAY, BedRule.OVERWORLD)
                .with(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, false)
                .with(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLIN_GAMEPLAY, true)
                .with(EnvironmentAttributes.CAN_START_RAID_GAMEPLAY, false)
                .build();

        context.register(BIDEN_DIM_TYPE, new DimensionType(
                true,
                false,
                false,
                1.0,
                0,
                256,
                256,
                BlockTags.INFINIBURN_OVERWORLD,
                1.0f,
                new DimensionType.MonsterSettings(UniformIntProvider.create(0, 0), 0),
                DimensionType.Skybox.OVERWORLD,
                DimensionType.CardinalLightType.DEFAULT,
                attributes,
                RegistryEntryList.empty()));
>>>>>>> Stashed changes
    }
}
