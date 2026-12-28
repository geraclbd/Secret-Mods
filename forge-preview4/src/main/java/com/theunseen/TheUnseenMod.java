package com.theunseen;

import com.theunseen.config.ModConfig;
import com.theunseen.dimension.FalseAwakeningManager;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.CeilingDwellerEntity;
import com.theunseen.entity.ColossusEntity;
import com.theunseen.entity.CrawlerEntity;
import com.theunseen.entity.ErrorEntity;
import com.theunseen.entity.FacelessEntity;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HollowEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.MimicEntity;
import com.theunseen.entity.NothingEntity;
import com.theunseen.entity.OtherYouEntity;
import com.theunseen.entity.RootbornEntity;
import com.theunseen.entity.SleeplessEntity;
import com.theunseen.entity.SmilingOneEntity;
import com.theunseen.entity.ThousandEyesEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.WatcherEntity;
import com.theunseen.entity.WeepingMotherEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorParkourManager;
import com.theunseen.horror.ModWorldSpawns;
import com.theunseen.init.ModBiomeTags;
import com.theunseen.init.ModBlockEntities;
import com.theunseen.init.ModBlocks;
import com.theunseen.init.ModContainers;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModFeatures;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModLootModifiers;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(TheUnseenMod.MOD_ID)
public class TheUnseenMod {

    public static final String MOD_ID = "theunseen";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public TheUnseenMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                ModConfig.COMMON_SPEC
        );

        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModContainers.CONTAINERS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.theunseen.client.nightfall.ClientNightfallBootstrap.registerIsterHook()
        );
        ModItems.ITEMS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(modEventBus);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onEntityAttributeCreation);

        MinecraftForge.EVENT_BUS.register(ModBiomeTags.class);
        MinecraftForge.EVENT_BUS.register(HorrorEventHandler.class);
        MinecraftForge.EVENT_BUS.register(HorrorParkourManager.class);
        MinecraftForge.EVENT_BUS.register(NightmareRealmManager.class);
        MinecraftForge.EVENT_BUS.register(FalseAwakeningManager.class);
        MinecraftForge.EVENT_BUS.register(ModWorldSpawns.class);
        MinecraftForge.EVENT_BUS.register(com.theunseen.nightfall.armor.NightfallArmorTickHandler.class);
        MinecraftForge.EVENT_BUS.register(com.theunseen.nightfall.weapon.NightfallWeaponServerHandler.class);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetworking.register();
            ModGameRules.register();
            ModWorldSpawns.registerSpawnPlacements();
            ModFeatures.registerConfiguredFeatures();
        });
        LOGGER.info("The Unseen: 20 Days initialized.");
    }

    private void onEntityAttributeCreation(final EntityAttributeCreationEvent event) {
        event.put(ModEntities.UNSEEN.get(), UnseenEntity.createAttributes().build());
        event.put(ModEntities.HORROR_GOD.get(), HorrorGodEntity.createAttributes().build());
        event.put(ModEntities.FRENZIED.get(), FrenziedEntity.createAttributes().build());
        event.put(ModEntities.CRAWLER.get(), CrawlerEntity.createAttributes().build());
        event.put(ModEntities.MIMIC.get(), MimicEntity.createAttributes().build());
        event.put(ModEntities.WATCHER.get(), WatcherEntity.createAttributes().build());
        event.put(ModEntities.FACELESS.get(), FacelessEntity.createAttributes().build());
        event.put(ModEntities.HOLLOW.get(), HollowEntity.createAttributes().build());
        event.put(ModEntities.SMILING_ONE.get(), SmilingOneEntity.createAttributes().build());
        event.put(ModEntities.CEILING_DWELLER.get(), CeilingDwellerEntity.createAttributes().build());
        event.put(ModEntities.SLEEPLESS.get(), SleeplessEntity.createAttributes().build());
        event.put(ModEntities.ROOTBORN.get(), RootbornEntity.createAttributes().build());
        event.put(ModEntities.THOUSAND_EYES.get(), ThousandEyesEntity.createAttributes().build());
        event.put(ModEntities.ERROR_ENTITY.get(), ErrorEntity.createAttributes().build());
        event.put(ModEntities.WEEPING_MOTHER.get(), WeepingMotherEntity.createAttributes().build());
        event.put(ModEntities.COLOSSUS.get(), ColossusEntity.createAttributes().build());
        event.put(ModEntities.OTHER_YOU.get(), OtherYouEntity.createAttributes().build());
        event.put(ModEntities.THE_NOTHING.get(), NothingEntity.createAttributes().build());
    }
}
