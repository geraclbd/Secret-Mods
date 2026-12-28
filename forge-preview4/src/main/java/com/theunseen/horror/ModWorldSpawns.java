package com.theunseen.horror;

import com.theunseen.entity.CrawlerEntity;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.MimicEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.WatcherEntity;
import com.theunseen.init.ModBiomeTags;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModFeatures;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ModWorldSpawns {

    private ModWorldSpawns() {
    }

    public static void registerSpawnPlacements() {
        EntitySpawnPlacementRegistry.register(
                ModEntities.UNSEEN.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                UnseenEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.FRENZIED.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                FrenziedEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.CRAWLER.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                CrawlerEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.MIMIC.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                MimicEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.WATCHER.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                WatcherEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.FACELESS.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.FacelessEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.HOLLOW.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.HollowEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.SMILING_ONE.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.SmilingOneEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.CEILING_DWELLER.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.CeilingDwellerEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.SLEEPLESS.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.SleeplessEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.ROOTBORN.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.RootbornEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.THOUSAND_EYES.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.ThousandEyesEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.ERROR_ENTITY.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.ErrorEntity::canNaturalSpawn
        );
        EntitySpawnPlacementRegistry.register(
                ModEntities.WEEPING_MOTHER.get(),
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                com.theunseen.entity.WeepingMotherEntity::canNaturalSpawn
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (!ModBiomeTags.canSpawnHorrors(event.getName(), category)) {
            return;
        }

        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.UNSEEN.get(), 6, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.FRENZIED.get(), 8, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.CRAWLER.get(), 6, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.MIMIC.get(), 3, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.WATCHER.get(), 3, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.FACELESS.get(), 3, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.HOLLOW.get(), 4, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.SMILING_ONE.get(), 3, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.CEILING_DWELLER.get(), 4, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.SLEEPLESS.get(), 2, 1, 1));
        if (category == Biome.Category.FOREST || category == Biome.Category.TAIGA) {
            event.getSpawns().getSpawner(EntityClassification.MONSTER)
                    .add(new MobSpawnInfo.Spawners(ModEntities.ROOTBORN.get(), 4, 1, 1));
        }
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.THOUSAND_EYES.get(), 2, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.ERROR_ENTITY.get(), 2, 1, 1));
        event.getSpawns().getSpawner(EntityClassification.MONSTER)
                .add(new MobSpawnInfo.Spawners(ModEntities.WEEPING_MOTHER.get(), 2, 1, 1));

        // Underground bunkers across Overworld
        if (ModFeatures.UNDERGROUND_BUNKER_CONFIGURED != null) {
            event.getGeneration().getFeatures(GenerationStage.Decoration.UNDERGROUND_STRUCTURES)
                    .add(() -> ModFeatures.UNDERGROUND_BUNKER_CONFIGURED);
        }
        addUnderground(event, ModFeatures.NIGHTFALL_ARMORY_CONFIGURED);
        addUnderground(event, ModFeatures.NIGHTFALL_SECRET_LAB_CONFIGURED);
        addUnderground(event, ModFeatures.NIGHTFALL_FINAL_BUNKER_CONFIGURED);

        // Project NIGHTFALL surface supply & outpost sites
        addSurface(event, ModFeatures.NIGHTFALL_SUPPLY_DROP_CONFIGURED);
        if (category == Biome.Category.PLAINS || category == Biome.Category.SAVANNA || category == Biome.Category.FOREST) {
            addSurface(event, ModFeatures.NIGHTFALL_OUTPOST_CONFIGURED);
        }
        if (category == Biome.Category.PLAINS || category == Biome.Category.EXTREME_HILLS || category == Biome.Category.TAIGA) {
            addSurface(event, ModFeatures.NIGHTFALL_COMMAND_CENTER_CONFIGURED);
            addSurface(event, ModFeatures.NIGHTFALL_RESEARCH_COMPLEX_CONFIGURED);
        }

        if (category == Biome.Category.FOREST || category == Biome.Category.TAIGA) {
            addSurface(event, ModFeatures.ABANDONED_ALTAR_CONFIGURED);
            addSurface(event, ModFeatures.ABANDONED_FOREST_CABIN_CONFIGURED);
            addSurface(event, ModFeatures.HIDDEN_RITUAL_COMPLEX_CONFIGURED);
            addSurface(event, ModFeatures.CURSED_CHURCH_CONFIGURED);
        }
        if (category == Biome.Category.PLAINS || category == Biome.Category.SAVANNA) {
            addSurface(event, ModFeatures.ABANDONED_LAB_CONFIGURED);
            addSurface(event, ModFeatures.DEAD_VILLAGE_CONFIGURED);
            addSurface(event, ModFeatures.ABANDONED_HOSPITAL_CONFIGURED);
        }
        if (category == Biome.Category.EXTREME_HILLS || category == Biome.Category.TAIGA || category == Biome.Category.PLAINS) {
            addSurface(event, ModFeatures.RADIO_TOWER_CONFIGURED);
        }
        if (category == Biome.Category.SWAMP) {
            addSurface(event, ModFeatures.CURSED_CHURCH_CONFIGURED);
            addSurface(event, ModFeatures.ABANDONED_HOSPITAL_CONFIGURED);
            addSurface(event, ModFeatures.HIDDEN_RITUAL_COMPLEX_CONFIGURED);
        }
    }

    private static void addSurface(BiomeLoadingEvent event, net.minecraft.world.gen.feature.ConfiguredFeature<?, ?> feature) {
        if (feature != null) {
            event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> feature);
        }
    }

    private static void addUnderground(BiomeLoadingEvent event, net.minecraft.world.gen.feature.ConfiguredFeature<?, ?> feature) {
        if (feature != null) {
            event.getGeneration().getFeatures(GenerationStage.Decoration.UNDERGROUND_STRUCTURES).add(() -> feature);
        }
    }
}
