package com.theunseen.client;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.gui.UnseenConfigScreen;
import com.theunseen.client.particle.BloodMistParticle;
import com.theunseen.client.particle.ShadowSmokeParticle;
import com.theunseen.client.renderer.CeilingDwellerRenderer;
import com.theunseen.client.renderer.ColossusRenderer;
import com.theunseen.client.renderer.CrawlerRenderer;
import com.theunseen.client.renderer.ErrorRenderer;
import com.theunseen.client.renderer.FacelessRenderer;
import com.theunseen.client.renderer.FrenziedRenderer;
import com.theunseen.client.renderer.HollowRenderer;
import com.theunseen.client.renderer.HorrorGodRenderer;
import com.theunseen.client.renderer.MimicRenderer;
import com.theunseen.client.renderer.NothingRenderer;
import com.theunseen.client.renderer.OtherYouRenderer;
import com.theunseen.client.renderer.RootbornRenderer;
import com.theunseen.client.renderer.SleeplessRenderer;
import com.theunseen.client.renderer.SmilingOneRenderer;
import com.theunseen.client.renderer.ThousandEyesRenderer;
import com.theunseen.client.renderer.UnseenAltarRenderer;
import com.theunseen.client.renderer.UnseenRenderer;
import com.theunseen.client.renderer.WatcherRenderer;
import com.theunseen.client.renderer.WeepingMotherRenderer;
import com.theunseen.client.vfx.HorrorPostProcessor;
import com.theunseen.init.ModBlockEntities;
import com.theunseen.init.ModBlocks;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import com.theunseen.network.ClientPacketBridge;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.FakeAdvancementPacket;
import com.theunseen.network.packet.ForcedLookPacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import com.theunseen.network.packet.SyncJournalPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Items;
import net.minecraft.resources.IReloadableResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.resource.ISelectiveResourceReloadListener;

@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        // Регистрируем напрямую (без event.enqueueWork), т.к. RenderingRegistry.loadEntityRenderers
        // выполняется в ClientModLoader.postSidedRunnable() ДО DeferredWorkQueue!
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.UNSEEN.get(), UnseenRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.HORROR_GOD.get(), HorrorGodRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.FRENZIED.get(), FrenziedRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.CRAWLER.get(), CrawlerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.MIMIC.get(), MimicRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.WATCHER.get(), WatcherRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.FACELESS.get(), FacelessRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.HOLLOW.get(), HollowRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SMILING_ONE.get(), SmilingOneRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.CEILING_DWELLER.get(), CeilingDwellerRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SLEEPLESS.get(), SleeplessRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.ROOTBORN.get(), RootbornRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.THOUSAND_EYES.get(), ThousandEyesRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.ERROR_ENTITY.get(), ErrorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.WEEPING_MOTHER.get(), WeepingMotherRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.COLOSSUS.get(), ColossusRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.OTHER_YOU.get(), OtherYouRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.THE_NOTHING.get(), NothingRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.NIGHTFALL_PROJECTILE.get(),
                com.theunseen.client.nightfall.NightfallProjectileRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.NIGHTFALL_GRENADE.get(),
                com.theunseen.client.nightfall.NightfallGrenadeRenderer::new);

        RenderTypeLookup.setRenderLayer(ModBlocks.UNSEEN_ALTAR.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.WARD_TOTEM.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.SALT_LINE.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.LUMINOUS_BEAR_TRAP.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.REINFORCED_RUNIC_DOOR.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.PROTECTIVE_BEACON.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.NIGHTFALL_WORKBENCH.get(), RenderType.cutout());

        net.minecraft.client.gui.ScreenManager.register(
                com.theunseen.init.ModContainers.TACTICAL_BACKPACK.get(),
                com.theunseen.client.nightfall.TacticalBackpackScreen::new
        );
        com.theunseen.client.nightfall.NightfallKeybinds.register();

        // 3D-рендер ритуального предмета над алтарём строго на клиенте
        ClientRegistry.bindTileEntityRenderer(ModBlockEntities.UNSEEN_ALTAR.get(), UnseenAltarRenderer::new);

        // Регистрация клиентского обработчика пакетов через общий мост (без ссылок на client-классы в пакетах)
        ClientPacketBridge.register(new ClientPacketBridge.Handler() {
            @Override
            public void handleSyncHorrorState(SyncHorrorStatePacket msg) {
                ClientPacketHandlers.handleSyncHorrorState(msg);
            }

            @Override
            public void handleForcedLook(ForcedLookPacket msg) {
                ClientPacketHandlers.handleForcedLook(msg);
            }

            @Override
            public void handleFakeAdvancement(FakeAdvancementPacket msg) {
                ClientPacketHandlers.handleFakeAdvancement(msg);
            }

            @Override
            public void handleCinematicCue(CinematicCuePacket msg) {
                ClientPacketHandlers.handleCinematicCue(msg);
            }

            @Override
            public void handleSyncJournal(SyncJournalPacket msg) {
                ClientPacketHandlers.handleSyncJournal(msg);
            }

            @Override
            public void handleWorldIllusion(com.theunseen.network.packet.WorldIllusionPacket msg) {
                ClientPacketHandlers.handleWorldIllusion(msg);
            }

            @Override
            public void handleNightfallCue(com.theunseen.network.packet.NightfallEffectCuePacket msg) {
                com.theunseen.client.nightfall.NightfallClientState.triggerCue(
                        msg.animType, msg.recoilKick, msg.durationTicks);
                if (msg.animType == com.theunseen.network.packet.NightfallEffectCuePacket.ANIM_FIRE) {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null) {
                        net.minecraft.item.ItemStack held = mc.player.getMainHandItem();
                        if (held.getItem() instanceof com.theunseen.nightfall.weapon.NightfallWeaponItem) {
                            com.theunseen.nightfall.weapon.NightfallWeaponSpec sp =
                                    ((com.theunseen.nightfall.weapon.NightfallWeaponItem) held.getItem()).spec;
                            boolean sup = com.theunseen.nightfall.weapon.NightfallWeaponItem.getAttachment(
                                    held, com.theunseen.nightfall.weapon.NightfallAttachment.Slot.BARREL)
                                    == com.theunseen.nightfall.weapon.NightfallAttachment.SUPPRESSOR;
                            boolean energy = (sp == com.theunseen.nightfall.weapon.NightfallWeaponSpec.NFX01_OBLIVION
                                    || sp == com.theunseen.nightfall.weapon.NightfallWeaponSpec.NFX02_VOIDBREAKER);
                            com.theunseen.client.nightfall.NightfallVfxManager.spawnShotEffects(sup, energy);
                        }
                    }
                }
            }

            @Override
            public void openNightfallWorkbench() {
                Minecraft.getInstance().setScreen(new com.theunseen.client.nightfall.NightfallWorkbenchScreen());
            }

            @Override
            public void toggleNightfallThermal() {
                com.theunseen.client.nightfall.NightfallClientState.thermalActive =
                        !com.theunseen.client.nightfall.NightfallClientState.thermalActive;
            }
        });

        // Изолированная регистрация кнопки «Config» строго на клиенте (без загрузки Screen на сервере)
        ModLoadingContext.get().registerExtensionPoint(
                ExtensionPoint.CONFIGGUIFACTORY,
                () -> (mc, parent) -> new UnseenConfigScreen(parent)
        );

        Minecraft mc = Minecraft.getInstance();
        if (mc.getResourceManager() instanceof IReloadableResourceManager) {
            ((IReloadableResourceManager) mc.getResourceManager()).registerReloadListener(
                    (ISelectiveResourceReloadListener) (mgr, pred) -> {
                        HorrorPostProcessor.onResourceReload();
                        ClientHorrorEvents.onResourceReload(mc);
                    }
            );
        }

        event.enqueueWork(ClientModEvents::registerInstrumentAnomalies);
    }

    private static void registerInstrumentAnomalies() {
        ResourceLocation compassAngle = new ResourceLocation("angle");
        IItemPropertyGetter originalCompass = ItemModelsProperties.getProperty(Items.COMPASS, compassAngle);
        ItemModelsProperties.register(Items.COMPASS, compassAngle, (stack, world, entity) -> {
            if (ClientHorrorState.isInstrumentAnomalyActive()) {
                double t = System.currentTimeMillis() * 0.0048D;
                float val = (float) (t + Math.sin(t * 7.3D) * 0.42D + Math.cos(t * 13.7D) * 0.25D);
                return Float.isFinite(val) ? (((val % 1.0F) + 1.0F) % 1.0F) : 0.0F;
            }
            return (originalCompass != null) ? originalCompass.call(stack, world, entity) : 0.0F;
        });

        ResourceLocation clockTime = new ResourceLocation("time");
        IItemPropertyGetter originalClock = ItemModelsProperties.getProperty(Items.CLOCK, clockTime);
        ItemModelsProperties.register(Items.CLOCK, clockTime, (stack, world, entity) -> {
            if (ClientHorrorState.isInstrumentAnomalyActive()) {
                double t = System.currentTimeMillis() * 0.0039D;
                float val = (float) (-t * 1.45D + Math.sin(t * 9.1D) * 0.35D + Math.cos(t * 17.3D) * 0.18D);
                return Float.isFinite(val) ? (((val % 1.0F) + 1.0F) % 1.0F) : 0.0F;
            }
            return (originalClock != null) ? originalClock.call(stack, world, entity) : 0.0F;
        });

        if (originalCompass == null || originalClock == null) {
            TheUnseenMod.LOGGER.warn(
                    "ItemModelsProperties vanilla getter missing (compass={}, clock={}) — anomalies active without fallback.",
                    originalCompass != null,
                    originalClock != null
            );
        }

        // Регистрация предиката blocking для 3D-щита Изгнанника (ward_shield_blocking.json)
        ItemModelsProperties.register(
                ModItems.WARD_SHIELD.get(),
                new ResourceLocation("blocking"),
                (stack, world, entity) -> (entity != null && entity.isUsingItem() && entity.getUseItem() == stack) ? 1.0F : 0.0F
        );
    }

    @SubscribeEvent
    public static void onRegisterParticleFactories(final ParticleFactoryRegisterEvent event) {
        Minecraft mc = Minecraft.getInstance();
        mc.particleEngine.register(ModParticles.SHADOW_SMOKE.get(), ShadowSmokeParticle.Factory::new);
        mc.particleEngine.register(ModParticles.BLOOD_MIST.get(), BloodMistParticle.Factory::new);
    }
}
