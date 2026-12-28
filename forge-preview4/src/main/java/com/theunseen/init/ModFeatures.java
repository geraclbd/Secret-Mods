package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.worldgen.AbandonedAltarFeature;
import com.theunseen.worldgen.AbandonedForestCabinFeature;
import com.theunseen.worldgen.AbandonedHospitalFeature;
import com.theunseen.worldgen.AbandonedLabFeature;
import com.theunseen.worldgen.CursedChurchFeature;
import com.theunseen.worldgen.DeadVillageFeature;
import com.theunseen.worldgen.HiddenRitualComplexFeature;
import com.theunseen.worldgen.RadioTowerFeature;
import com.theunseen.worldgen.UndergroundBunkerFeature;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.placement.NoPlacementConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModFeatures {

    private ModFeatures() {
    }

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, TheUnseenMod.MOD_ID);

    public static final RegistryObject<Feature<NoFeatureConfig>> ABANDONED_ALTAR =
            FEATURES.register("abandoned_altar", () -> new AbandonedAltarFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABANDONED_LAB =
            FEATURES.register("abandoned_lab", () -> new AbandonedLabFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> CURSED_CHURCH =
            FEATURES.register("cursed_church", () -> new CursedChurchFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> UNDERGROUND_BUNKER =
            FEATURES.register("underground_bunker", () -> new UndergroundBunkerFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> DEAD_VILLAGE =
            FEATURES.register("dead_village", () -> new DeadVillageFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABANDONED_HOSPITAL =
            FEATURES.register("abandoned_hospital", () -> new AbandonedHospitalFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> RADIO_TOWER =
            FEATURES.register("radio_tower", () -> new RadioTowerFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> HIDDEN_RITUAL_COMPLEX =
            FEATURES.register("hidden_ritual_complex", () -> new HiddenRitualComplexFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABANDONED_FOREST_CABIN =
            FEATURES.register("abandoned_forest_cabin", () -> new AbandonedForestCabinFeature(NoFeatureConfig.CODEC));

    // Project NIGHTFALL — 7 Military Structures
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_OUTPOST =
            FEATURES.register("nightfall_outpost", () -> new com.theunseen.worldgen.nightfall.MilitaryOutpostFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_ARMORY =
            FEATURES.register("nightfall_armory", () -> new com.theunseen.worldgen.nightfall.UndergroundArmoryFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_RESEARCH_COMPLEX =
            FEATURES.register("nightfall_research_complex", () -> new com.theunseen.worldgen.nightfall.NightfallResearchComplexFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_SECRET_LAB =
            FEATURES.register("nightfall_secret_lab", () -> new com.theunseen.worldgen.nightfall.SecretNightfallLabFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_COMMAND_CENTER =
            FEATURES.register("nightfall_command_center", () -> new com.theunseen.worldgen.nightfall.AbandonedCommandCenterFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_SUPPLY_DROP =
            FEATURES.register("nightfall_supply_drop", () -> new com.theunseen.worldgen.nightfall.SupplyDropContainerFeature(NoFeatureConfig.CODEC));
    public static final RegistryObject<Feature<NoFeatureConfig>> NIGHTFALL_FINAL_BUNKER =
            FEATURES.register("nightfall_final_bunker", () -> new com.theunseen.worldgen.nightfall.FinalResearchBunkerFeature(NoFeatureConfig.CODEC));

    public static ConfiguredFeature<?, ?> ABANDONED_ALTAR_CONFIGURED;
    public static ConfiguredFeature<?, ?> ABANDONED_LAB_CONFIGURED;
    public static ConfiguredFeature<?, ?> CURSED_CHURCH_CONFIGURED;
    public static ConfiguredFeature<?, ?> UNDERGROUND_BUNKER_CONFIGURED;
    public static ConfiguredFeature<?, ?> DEAD_VILLAGE_CONFIGURED;
    public static ConfiguredFeature<?, ?> ABANDONED_HOSPITAL_CONFIGURED;
    public static ConfiguredFeature<?, ?> RADIO_TOWER_CONFIGURED;
    public static ConfiguredFeature<?, ?> HIDDEN_RITUAL_COMPLEX_CONFIGURED;
    public static ConfiguredFeature<?, ?> ABANDONED_FOREST_CABIN_CONFIGURED;

    public static ConfiguredFeature<?, ?> NIGHTFALL_OUTPOST_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_ARMORY_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_RESEARCH_COMPLEX_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_SECRET_LAB_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_COMMAND_CENTER_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_SUPPLY_DROP_CONFIGURED;
    public static ConfiguredFeature<?, ?> NIGHTFALL_FINAL_BUNKER_CONFIGURED;

    private static ConfiguredFeature<?, ?> regSurface(String regName, Feature<NoFeatureConfig> feat, int chance) {
        ResourceLocation id = new ResourceLocation(TheUnseenMod.MOD_ID, regName);
        ConfiguredFeature<?, ?> cf = feat
                .configured(IFeatureConfig.NONE)
                .decorated(Placement.HEIGHTMAP_WORLD_SURFACE.configured(NoPlacementConfig.INSTANCE))
                .squared()
                .chance(chance);
        return WorldGenRegistries.register(WorldGenRegistries.CONFIGURED_FEATURE, id, cf);
    }

    public static void registerConfiguredFeatures() {
        ABANDONED_ALTAR_CONFIGURED = regSurface("abandoned_altar_ruin", ABANDONED_ALTAR.get(), 48);
        ABANDONED_LAB_CONFIGURED = regSurface("abandoned_lab_site", ABANDONED_LAB.get(), 96);
        CURSED_CHURCH_CONFIGURED = regSurface("cursed_church_site", CURSED_CHURCH.get(), 88);
        DEAD_VILLAGE_CONFIGURED = regSurface("dead_village_site", DEAD_VILLAGE.get(), 110);
        ABANDONED_HOSPITAL_CONFIGURED = regSurface("abandoned_hospital_site", ABANDONED_HOSPITAL.get(), 108);
        RADIO_TOWER_CONFIGURED = regSurface("radio_tower_site", RADIO_TOWER.get(), 92);
        HIDDEN_RITUAL_COMPLEX_CONFIGURED = regSurface("hidden_ritual_complex_site", HIDDEN_RITUAL_COMPLEX.get(), 104);
        ABANDONED_FOREST_CABIN_CONFIGURED = regSurface("abandoned_forest_cabin_site", ABANDONED_FOREST_CABIN.get(), 72);

        ResourceLocation bunkerId = new ResourceLocation(TheUnseenMod.MOD_ID, "underground_bunker_site");
        ConfiguredFeature<?, ?> bunker = UNDERGROUND_BUNKER.get()
                .configured(IFeatureConfig.NONE)
                .decorated(Placement.NOPE.configured(NoPlacementConfig.INSTANCE))
                .squared()
                .chance(84);
        UNDERGROUND_BUNKER_CONFIGURED = WorldGenRegistries.register(WorldGenRegistries.CONFIGURED_FEATURE, bunkerId, bunker);

        NIGHTFALL_OUTPOST_CONFIGURED = regSurface("nightfall_outpost_site", NIGHTFALL_OUTPOST.get(), 84);
        NIGHTFALL_RESEARCH_COMPLEX_CONFIGURED = regSurface("nightfall_research_complex_site", NIGHTFALL_RESEARCH_COMPLEX.get(), 116);
        NIGHTFALL_COMMAND_CENTER_CONFIGURED = regSurface("nightfall_command_center_site", NIGHTFALL_COMMAND_CENTER.get(), 108);
        NIGHTFALL_SUPPLY_DROP_CONFIGURED = regSurface("nightfall_supply_drop_site", NIGHTFALL_SUPPLY_DROP.get(), 64);

        NIGHTFALL_ARMORY_CONFIGURED = regUnderground("nightfall_armory_site", NIGHTFALL_ARMORY.get(), 96);
        NIGHTFALL_SECRET_LAB_CONFIGURED = regUnderground("nightfall_secret_lab_site", NIGHTFALL_SECRET_LAB.get(), 128);
        NIGHTFALL_FINAL_BUNKER_CONFIGURED = regUnderground("nightfall_final_bunker_site", NIGHTFALL_FINAL_BUNKER.get(), 160);
    }

    private static ConfiguredFeature<?, ?> regUnderground(String regName, Feature<NoFeatureConfig> feat, int chance) {
        ResourceLocation id = new ResourceLocation(TheUnseenMod.MOD_ID, regName);
        ConfiguredFeature<?, ?> cf = feat
                .configured(IFeatureConfig.NONE)
                .decorated(Placement.NOPE.configured(NoPlacementConfig.INSTANCE))
                .squared()
                .chance(chance);
        return WorldGenRegistries.register(WorldGenRegistries.CONFIGURED_FEATURE, id, cf);
    }
}
