package com.theunseen.init;

import com.theunseen.TheUnseenMod;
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
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEntities {

    private ModEntities() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, TheUnseenMod.MOD_ID);

    public static final RegistryObject<EntityType<UnseenEntity>> UNSEEN =
            ENTITY_TYPES.register("unseen", () -> EntityType.Builder
                    .of(UnseenEntity::new, EntityClassification.MONSTER)
                    .sized(0.6F, 2.6F)
                    .clientTrackingRange(12)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "unseen").toString()));

    public static final RegistryObject<EntityType<HorrorGodEntity>> HORROR_GOD =
            ENTITY_TYPES.register("horror_god", () -> EntityType.Builder
                    .of(HorrorGodEntity::new, EntityClassification.MONSTER)
                    .sized(2.2F, 6.5F)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "horror_god").toString()));

    public static final RegistryObject<EntityType<FrenziedEntity>> FRENZIED =
            ENTITY_TYPES.register("frenzied", () -> EntityType.Builder
                    .of(FrenziedEntity::new, EntityClassification.MONSTER)
                    .sized(0.75F, 2.45F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "frenzied").toString()));

    public static final RegistryObject<EntityType<CrawlerEntity>> CRAWLER =
            ENTITY_TYPES.register("crawler", () -> EntityType.Builder
                    .of(CrawlerEntity::new, EntityClassification.MONSTER)
                    .sized(0.95F, 0.95F)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "crawler").toString()));

    public static final RegistryObject<EntityType<MimicEntity>> MIMIC =
            ENTITY_TYPES.register("mimic", () -> EntityType.Builder
                    .of(MimicEntity::new, EntityClassification.MONSTER)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(12)
                    .updateInterval(2)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "mimic").toString()));

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER =
            ENTITY_TYPES.register("watcher", () -> EntityType.Builder
                    .of(WatcherEntity::new, EntityClassification.MONSTER)
                    .sized(0.70F, 3.25F)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "watcher").toString()));

    public static final RegistryObject<EntityType<FacelessEntity>> FACELESS =
            ENTITY_TYPES.register("faceless", () -> EntityType.Builder
                    .of(FacelessEntity::new, EntityClassification.MONSTER)
                    .sized(0.75F, 3.95F)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "faceless").toString()));

    public static final RegistryObject<EntityType<HollowEntity>> HOLLOW =
            ENTITY_TYPES.register("hollow", () -> EntityType.Builder
                    .of(HollowEntity::new, EntityClassification.MONSTER)
                    .sized(0.80F, 2.35F)
                    .clientTrackingRange(14)
                    .updateInterval(2)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "hollow").toString()));

    public static final RegistryObject<EntityType<SmilingOneEntity>> SMILING_ONE =
            ENTITY_TYPES.register("smiling_one", () -> EntityType.Builder
                    .of(SmilingOneEntity::new, EntityClassification.MONSTER)
                    .sized(0.68F, 2.20F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "smiling_one").toString()));

    public static final RegistryObject<EntityType<CeilingDwellerEntity>> CEILING_DWELLER =
            ENTITY_TYPES.register("ceiling_dweller", () -> EntityType.Builder
                    .of(CeilingDwellerEntity::new, EntityClassification.MONSTER)
                    .sized(0.95F, 0.85F)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "ceiling_dweller").toString()));

    public static final RegistryObject<EntityType<SleeplessEntity>> SLEEPLESS =
            ENTITY_TYPES.register("sleepless", () -> EntityType.Builder
                    .of(SleeplessEntity::new, EntityClassification.MONSTER)
                    .sized(0.72F, 2.55F)
                    .clientTrackingRange(14)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "sleepless").toString()));

    public static final RegistryObject<EntityType<RootbornEntity>> ROOTBORN =
            ENTITY_TYPES.register("rootborn", () -> EntityType.Builder
                    .of(RootbornEntity::new, EntityClassification.MONSTER)
                    .sized(0.95F, 3.45F)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "rootborn").toString()));

    public static final RegistryObject<EntityType<ThousandEyesEntity>> THOUSAND_EYES =
            ENTITY_TYPES.register("thousand_eyes", () -> EntityType.Builder
                    .of(ThousandEyesEntity::new, EntityClassification.MONSTER)
                    .sized(0.90F, 3.20F)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "thousand_eyes").toString()));

    public static final RegistryObject<EntityType<ErrorEntity>> ERROR_ENTITY =
            ENTITY_TYPES.register("error_entity", () -> EntityType.Builder
                    .of(ErrorEntity::new, EntityClassification.MONSTER)
                    .sized(0.78F, 2.50F)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "error_entity").toString()));

    public static final RegistryObject<EntityType<WeepingMotherEntity>> WEEPING_MOTHER =
            ENTITY_TYPES.register("weeping_mother", () -> EntityType.Builder
                    .of(WeepingMotherEntity::new, EntityClassification.MONSTER)
                    .sized(0.68F, 2.75F)
                    .clientTrackingRange(14)
                    .updateInterval(2)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "weeping_mother").toString()));

    public static final RegistryObject<EntityType<ColossusEntity>> COLOSSUS =
            ENTITY_TYPES.register("colossus", () -> EntityType.Builder
                    .of(ColossusEntity::new, EntityClassification.MONSTER)
                    .sized(4.50F, 14.0F)
                    .clientTrackingRange(24)
                    .updateInterval(4)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "colossus").toString()));

    public static final RegistryObject<EntityType<OtherYouEntity>> OTHER_YOU =
            ENTITY_TYPES.register("other_you", () -> EntityType.Builder
                    .of(OtherYouEntity::new, EntityClassification.MONSTER)
                    .sized(0.60F, 1.80F)
                    .clientTrackingRange(14)
                    .updateInterval(2)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "other_you").toString()));

    public static final RegistryObject<EntityType<NothingEntity>> THE_NOTHING =
            ENTITY_TYPES.register("the_nothing", () -> EntityType.Builder
                    .of(NothingEntity::new, EntityClassification.MONSTER)
                    .sized(1.40F, 4.20F)
                    .clientTrackingRange(20)
                    .updateInterval(1)
                    .fireImmune()
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "the_nothing").toString()));

    public static final RegistryObject<EntityType<com.theunseen.nightfall.weapon.NightfallProjectileEntity>> NIGHTFALL_PROJECTILE =
            ENTITY_TYPES.register("nightfall_projectile", () -> EntityType.Builder
                    .<com.theunseen.nightfall.weapon.NightfallProjectileEntity>of(
                            com.theunseen.nightfall.weapon.NightfallProjectileEntity::new, EntityClassification.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .setShouldReceiveVelocityUpdates(true)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "nightfall_projectile").toString()));

    public static final RegistryObject<EntityType<com.theunseen.nightfall.grenade.NightfallGrenadeEntity>> NIGHTFALL_GRENADE =
            ENTITY_TYPES.register("nightfall_grenade", () -> EntityType.Builder
                    .<com.theunseen.nightfall.grenade.NightfallGrenadeEntity>of(
                            com.theunseen.nightfall.grenade.NightfallGrenadeEntity::new, EntityClassification.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .setShouldReceiveVelocityUpdates(true)
                    .build(new ResourceLocation(TheUnseenMod.MOD_ID, "nightfall_grenade").toString()));

    public static final ITag.INamedTag<EntityType<?>> HORRORS_TAG =
            EntityTypeTags.createOptional(new ResourceLocation(TheUnseenMod.MOD_ID, "horrors"));
}
