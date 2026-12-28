package com.theunseen.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.audio.AmbientSoundController;
import com.theunseen.client.gui.menu.MenuAudioController;
import com.theunseen.client.gui.menu.MenuBackdropRenderer;
import com.theunseen.client.gui.menu.NightmareEventOverlay;
import com.theunseen.client.renderer.UnseenSkyRenderer;
import com.theunseen.client.vfx.HorrorPostProcessor;
import com.theunseen.client.vfx.VolumeScaledSound;
import com.theunseen.config.ModConfig;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorParkourManager;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.DimensionRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientHorrorEvents {
    @SubscribeEvent
    public static void onFarmRender(RenderLivingEvent.Pre<?, ?> event) {
        if (FarmIllusion.hides(event.getEntity())) event.setCanceled(true);
    }


    private static final ResourceLocation SCREAMER_OVERLAY =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/screamer_overlay.png");
    private static final ResourceLocation SCREAMER_FRENZIED =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/screamer_frenzied.png");
    private static final ResourceLocation SCREAMER_GOD =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/screamer_god.png");
    private static final ResourceLocation VIGNETTE_BLOOD =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/vignette_blood.png");
    private static final ResourceLocation VIGNETTE_FROST =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/vignette_frost.png");
    private static final ResourceLocation SOUND_STATIC_HIT =
            new ResourceLocation(TheUnseenMod.MOD_ID, "static_hit");
    private static final ResourceLocation SOUND_HEARTBEAT =
            new ResourceLocation(TheUnseenMod.MOD_ID, "heartbeat");
    private static final ResourceLocation SOUND_GOD_ROAR =
            new ResourceLocation(TheUnseenMod.MOD_ID, "god_roar");
    private static final ResourceLocation SOUND_SCREAMER =
            new ResourceLocation(TheUnseenMod.MOD_ID, "screamer");
    private static final ResourceLocation SOUND_FRENZIED_SHRIEK =
            new ResourceLocation(TheUnseenMod.MOD_ID, "frenzied_shriek");
    private static final ResourceLocation SOUND_FRENZIED_DASH =
            new ResourceLocation(TheUnseenMod.MOD_ID, "frenzied_dash");
    private static final ResourceLocation SOUND_FOOTSTEP_ANOMALY =
            new ResourceLocation(TheUnseenMod.MOD_ID, "footstep_anomaly");
    private static final ResourceLocation SOUND_WHISPER =
            new ResourceLocation(TheUnseenMod.MOD_ID, "whisper");
    private static final ResourceLocation SOUND_EYE_ACTIVATE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "eye_activate");

    private static final Map<ResourceLocation, Long> CLIENT_SOUND_LAST_TICK = new HashMap<ResourceLocation, Long>();
    private static final Random VFX_RANDOM = new Random();
    private static final MatrixStack HIDDEN_GUI_MATRIX_STACK = new MatrixStack();

    private ClientHorrorEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.level;
        FarmIllusion.tick(mc);

        if (player == null || world == null) {
            ClientHorrorState.inNightmareRealm = false;
            ClientHorrorState.nearbyHorrorIn32Blocks = false;
            ClientHorrorState.nearbyBossPhase = 0;
            restoreDebugInfoIfNeeded(mc);
            restoreWindowTitleIfNeeded(mc);
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        enforceFirstPersonCameraIfNeeded(mc);
        if (ClientHorrorState.absoluteSilenceTicks > 0) {
            ClientHorrorState.absoluteSilenceTicks--;
        }
        com.theunseen.client.vfx.ClientIllusionRenderer.tick(mc);

        boolean inNightmareRealm = NightmareRealmManager.NIGHTMARE_REALM.equals(world.dimension());
        ClientHorrorState.inNightmareRealm = inNightmareRealm;
        if (inNightmareRealm) {
            if (!ClientHorrorState.savedDebugInfoCaptured) {
                ClientHorrorState.savedReducedDebugInfo = mc.options.reducedDebugInfo;
                ClientHorrorState.savedDebugInfoCaptured = true;
            }
            mc.options.reducedDebugInfo = true;
            if (player.tickCount % 10 == 0) {
                if (mc.getMusicManager() != null) {
                    mc.getMusicManager().stopPlaying();
                }
                if (mc.getSoundManager() != null) {
                    mc.getSoundManager().stop(null, SoundCategory.MUSIC);
                }
            }
        } else {
            restoreDebugInfoIfNeeded(mc);
        }

        if (ClientHorrorState.screamerTicks > 0) {
            ClientHorrorState.screamerTicks--;
        }
        if (ClientHorrorState.screamerVariantTicks > 0) {
            ClientHorrorState.screamerVariantTicks--;
            if (ClientHorrorState.screamerVariantTicks == 0) {
                ClientHorrorState.screamerVariant = 0;
            }
        }
        if (ClientHorrorState.cameraShakeTicks > 0) {
            ClientHorrorState.cameraShakeTicks--;
        }
        if (ClientHorrorState.parkourFlashTicks > 0) {
            ClientHorrorState.parkourFlashTicks--;
        }
        if (ClientHorrorState.eyelidTicks > 0) {
            ClientHorrorState.eyelidTicks--;
            if (ClientHorrorState.eyelidTicks == 0) {
                ClientHorrorState.eyelidDampAudio = false;
            }
        }
        if (ClientHorrorState.guiStalkerForceTicks > 0) {
            ClientHorrorState.guiStalkerForceTicks--;
        }
        if (ClientHorrorState.moonOverrideTicks > 0) {
            ClientHorrorState.moonOverrideTicks--;
            if (ClientHorrorState.moonOverrideTicks == 0) {
                ClientHorrorState.moonOverrideMode = 0;
            }
        }

        // Сохраняем предыдущие значения для плавного lerp по partialTicks
        ClientHorrorState.prevVignetteAlpha = ClientHorrorState.currentVignetteAlpha;
        ClientHorrorState.prevFrostAlpha = ClientHorrorState.currentFrostAlpha;
        ClientHorrorState.prevShakeIntensity = ClientHorrorState.currentShakeIntensity;
        ClientHorrorState.prevGlitchIntensity = ClientHorrorState.currentGlitchIntensity;

        // Троттлинг сканирования ближайших хоррор-сущностей (каждые 5 тиков)
        if (player.tickCount % 5 == 0) {
            updateNearbyHorrorProximity(world, player);
        }

        // Плавная пульсирующая виньетка (близость монстров, blood_moon / eye_moon, кошмар, паркур)
        boolean customMoon = ClientHorrorState.shouldRenderBloodMoon() || ClientHorrorState.shouldRenderEyeMoon();
        float moonVignette = 0.0F;
        if (customMoon) {
            long timeOfDay = world.getDayTime() % 24000L;
            boolean isNight = timeOfDay >= 12500L && timeOfDay <= 23500L;
            float baseMoon = ClientHorrorState.shouldRenderEyeMoon() ? 0.24F : 0.17F;
            float moonPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.085F);
            moonVignette = (isNight ? baseMoon : baseMoon * 0.35F) + moonPulse * (isNight ? 0.10F : 0.03F);
        }

        float targetVignette = moonVignette;
        boolean crimson = true;
        if (ClientHorrorState.iSeeYouActive) {
            float proximity = 1.0F - MathHelper.clamp(ClientHorrorState.distanceToEntity / 65.0F, 0.0F, 1.0F);
            float pulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * (0.25F + proximity * 0.55F));
            targetVignette = Math.max(targetVignette, 0.20F + proximity * 0.54F + pulse * 0.14F);
        } else if (ClientHorrorState.parkourActive) {
            float pPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.12F);
            targetVignette = Math.max(targetVignette, 0.38F + pPulse * 0.10F);
            crimson = false;
        } else if (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared) {
            float flicker = ((player.tickCount % 113) < 3) ? 0.36F : 0.16F;
            targetVignette = Math.max(targetVignette, flicker);
        } else if (inNightmareRealm) {
            float nrPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.14F);
            targetVignette = Math.max(targetVignette, 0.36F + nrPulse * 0.16F);
            crimson = true;
        }
        if (ClientHorrorState.nearbyHorrorProximity > 0.02F) {
            float p = ClientHorrorState.nearbyHorrorProximity;
            float pulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * (0.18F + p * 0.42F));
            targetVignette = Math.max(targetVignette, p * 0.52F + pulse * p * 0.18F);
            crimson = true;
        }
        boolean dreadParalyzed = player.hasEffect(ModEffects.DREAD_PARALYSIS.get());
        if (dreadParalyzed) {
            float dPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.34F);
            targetVignette = Math.max(targetVignette, 0.35F + dPulse * 0.20F);
            crimson = true;
        }
        if (ClientHorrorState.nearbyBossPhase >= 2) {
            float bPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.22F);
            targetVignette = Math.max(targetVignette, 0.42F + bPulse * 0.14F);
            crimson = true;
        }

        float intensityMult = (float) ModConfig.getHorrorIntensity();
        ClientHorrorState.vignetteCrimson = crimson;
        ClientHorrorState.currentVignetteAlpha = MathHelper.lerp(
                0.18F,
                ClientHorrorState.currentVignetteAlpha,
                MathHelper.clamp(targetVignette * intensityMult, 0.0F, 0.90F)
        );
        ClientHorrorState.currentFrostAlpha = MathHelper.lerp(
                0.14F,
                ClientHorrorState.currentFrostAlpha,
                MathHelper.clamp(ClientHorrorState.unseenFrostProximity * 0.62F * intensityMult, 0.0F, 0.68F)
        );

        // Травма-тряска камеры и всплеск глитча с плавным затуханием
        ClientHorrorState.traumaShake *= 0.84F;
        if (ClientHorrorState.traumaShake < 0.008F) {
            ClientHorrorState.traumaShake = 0.0F;
        }
        float ambientShake = 0.0F;
        if (ClientHorrorState.cameraShakeTicks > 0) {
            ambientShake = Math.min(1.0F, ClientHorrorState.cameraShakeTicks / 8.0F);
        } else if (ClientHorrorState.iSeeYouActive && ClientHorrorState.distanceToEntity < 16.0F) {
            ambientShake = (1.0F - (ClientHorrorState.distanceToEntity / 16.0F)) * 0.55F;
        } else if (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared && (player.tickCount % 180) < 12) {
            ambientShake = 0.32F;
        }
        if (ClientHorrorState.nearbyBossPhase >= 3) {
            float agonyPulse = 0.5F + 0.5F * MathHelper.sin(player.tickCount * 0.65F);
            ambientShake = Math.max(ambientShake, 0.48F + agonyPulse * 0.22F);
        }
        float targetShake = MathHelper.clamp(Math.max(ClientHorrorState.traumaShake, ambientShake) * intensityMult, 0.0F, 1.0F);
        ClientHorrorState.currentShakeIntensity = MathHelper.lerp(0.42F, ClientHorrorState.currentShakeIntensity, targetShake);

        ClientHorrorState.glitchBurst *= 0.82F;
        if (ClientHorrorState.glitchBurst < 0.008F) {
            ClientHorrorState.glitchBurst = 0.0F;
        }
        float ambientGlitch = 0.0F;
        if (ClientHorrorState.iSeeYouActive) {
            float proximity = 1.0F - MathHelper.clamp(ClientHorrorState.distanceToEntity / 42.0F, 0.0F, 1.0F);
            ambientGlitch = proximity * 0.38F;
        } else if (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared && (player.tickCount % 137) < 5) {
            ambientGlitch = 0.28F;
        } else if (ClientHorrorState.nearbyHorrorProximity > 0.45F) {
            ambientGlitch = (ClientHorrorState.nearbyHorrorProximity - 0.45F) * 0.45F;
        }
        if (dreadParalyzed) {
            ambientGlitch = Math.max(ambientGlitch, 0.18F);
        }
        if (ClientHorrorState.nearbyBossPhase >= 3) {
            ambientGlitch = Math.max(ambientGlitch, 0.24F);
        }
        float targetGlitch = MathHelper.clamp(Math.max(ClientHorrorState.glitchBurst, ambientGlitch) * intensityMult, 0.0F, 1.0F);
        ClientHorrorState.currentGlitchIntensity = MathHelper.lerp(0.45F, ClientHorrorState.currentGlitchIntensity, targetGlitch);

        // Атмосферные кастомные частицы BLOOD_MIST и SHADOW_SMOKE (раз в 4 тика)
        if (player.tickCount % 4 == 0) {
            if (inNightmareRealm || customMoon || (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared)) {
                for (int i = 0; i < 2; i++) {
                    double px = player.getX() + (VFX_RANDOM.nextDouble() - 0.5D) * 20.0D;
                    double py = player.getY() - 1.0D + VFX_RANDOM.nextDouble() * 6.0D;
                    double pz = player.getZ() + (VFX_RANDOM.nextDouble() - 0.5D) * 20.0D;
                    world.addParticle(
                            ModParticles.BLOOD_MIST.get(),
                            px, py, pz,
                            (VFX_RANDOM.nextDouble() - 0.5D) * 0.04D,
                            0.008D,
                            (VFX_RANDOM.nextDouble() - 0.5D) * 0.04D
                    );
                }
            }
            if (ClientHorrorState.nearbyHorrorProximity > 0.15F) {
                spawnAmbientUnseenSmoke(world, player);
            }
        }

        // Принудительный поворот камеры игрока (ForcedLookPacket, ~0.4 сек)
        if (ClientHorrorState.forcedLookActive) {
            if (ClientHorrorState.forcedLookRemainingTicks > 0) {
                applyForcedLook(player);
                ClientHorrorState.forcedLookRemainingTicks--;
            } else {
                ClientHorrorState.forcedLookActive = false;
            }
        }

        // Глушение и блокировка весёлой ванильной музыки во время слежки/погони, кошмара, паркура и blood_moon/eye_moon
        if (shouldSilenceVanillaMusic() && player.tickCount % 10 == 0) {
            if (mc.getMusicManager() != null) {
                mc.getMusicManager().stopPlaying();
            }
            if (mc.getSoundManager() != null) {
                mc.getSoundManager().stop(null, SoundCategory.MUSIC);
            }
        }

        // Плавный контроллер длинных потоковых эмбиентов (stream: true)
        AmbientSoundController.tick(mc);
        NightmareEventOverlay.tick(mc);

        // Подмена заголовка окна через GLFW (если разрешено конфигом)
        updateWindowTitle(mc);

        // Подмена луны строго в Обычном мире (дни 10-14: blood_moon, дни 15-19: eye_moon)
        DimensionRenderInfo renderInfo = world.effects();
        if (World.OVERWORLD.equals(world.dimension()) && ClientHorrorState.shouldUseCustomSky()) {
            if (renderInfo.getSkyRenderHandler() != UnseenSkyRenderer.INSTANCE) {
                renderInfo.setSkyRenderHandler(UnseenSkyRenderer.INSTANCE);
            }
        } else if (renderInfo.getSkyRenderHandler() == UnseenSkyRenderer.INSTANCE) {
            renderInfo.setSkyRenderHandler(null);
        }
    }

    private static int getMinSoundIntervalTicks(ResourceLocation loc) {
        if (SOUND_HEARTBEAT.equals(loc) || SOUND_FOOTSTEP_ANOMALY.equals(loc)
                || SOUND_FRENZIED_DASH.equals(loc) || SOUND_EYE_ACTIVATE.equals(loc)) {
            return 15;
        }
        if (SOUND_WHISPER.equals(loc)) {
            return 30;
        }
        if (SOUND_STATIC_HIT.equals(loc) || SOUND_SCREAMER.equals(loc)) {
            return 20;
        }
        return 0;
    }

    public static boolean shouldSilenceVanillaMusic() {
        return ClientHorrorState.muteVanillaMusic
                || ClientHorrorState.eyelidDampAudio
                || ClientHorrorState.iSeeYouActive
                || ClientHorrorState.parkourActive
                || ClientHorrorState.inNightmareRealm
                || (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared)
                || ClientHorrorState.shouldRenderBloodMoon()
                || ClientHorrorState.shouldRenderEyeMoon()
                || ClientHorrorState.nearbyHorrorIn32Blocks
                || ClientHorrorState.nearbyBossPhase >= 1;
    }

    public static void preloadHorrorTextures(Minecraft mc) {
        if (mc == null || mc.getTextureManager() == null) {
            return;
        }
        mc.getTextureManager().bind(SCREAMER_OVERLAY);
        mc.getTextureManager().bind(SCREAMER_FRENZIED);
        mc.getTextureManager().bind(SCREAMER_GOD);
        mc.getTextureManager().bind(VIGNETTE_BLOOD);
        mc.getTextureManager().bind(VIGNETTE_FROST);
        mc.getTextureManager().bind(UnseenSkyRenderer.BLOOD_MOON_LOCATION);
        mc.getTextureManager().bind(UnseenSkyRenderer.EYE_MOON_LOCATION);
    }

    public static void onResourceReload(Minecraft mc) {
        if (mc == null) {
            return;
        }
        mc.execute(() -> {
            AmbientSoundController.stopAll(mc);
            MenuAudioController.stopAll(mc);
            UnseenSkyRenderer.resetErrorFlag();
            preloadHorrorTextures(mc);
            MenuBackdropRenderer.preloadMenuTextures(mc);
            if (mc.level != null && World.OVERWORLD.equals(mc.level.dimension()) && ClientHorrorState.shouldUseCustomSky()) {
                DimensionRenderInfo renderInfo = mc.level.effects();
                if (renderInfo.getSkyRenderHandler() != UnseenSkyRenderer.INSTANCE) {
                    renderInfo.setSkyRenderHandler(UnseenSkyRenderer.INSTANCE);
                }
            }
        });
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        if (event.getSound() == null || event.getSound().getLocation() == null) {
            return;
        }
        if (event.getSound().getSource() == SoundCategory.MUSIC && shouldSilenceVanillaMusic()) {
            event.setResultSound(null);
            return;
        }
        ResourceLocation loc = event.getSound().getLocation();
        int minInterval = getMinSoundIntervalTicks(loc);
        if (minInterval > 0) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                long now = mc.level.getGameTime();
                Long lastTick = CLIENT_SOUND_LAST_TICK.get(loc);
                if (lastTick != null && (now - lastTick) >= 0L && (now - lastTick) < minInterval) {
                    event.setResultSound(null);
                    return;
                }
                if (CLIENT_SOUND_LAST_TICK.size() >= 64 && !CLIENT_SOUND_LAST_TICK.containsKey(loc)) {
                    CLIENT_SOUND_LAST_TICK.clear();
                }
                CLIENT_SOUND_LAST_TICK.put(loc, now);
            }
        }
        boolean isUiStereoSound = SOUND_SCREAMER.equals(loc)
                || SOUND_HEARTBEAT.equals(loc)
                || SOUND_STATIC_HIT.equals(loc);
        boolean isScareSound = SOUND_GOD_ROAR.equals(loc)
                || SOUND_STATIC_HIT.equals(loc)
                || SOUND_SCREAMER.equals(loc)
                || SOUND_FRENZIED_SHRIEK.equals(loc);

        float mult = isScareSound ? (float) ModConfig.getJumpscareVolume() : 1.0F;
        if (isScareSound && mult <= 0.001F) {
            event.setResultSound(null);
            return;
        }
        if (!(event.getSound() instanceof VolumeScaledSound)) {
            if (isUiStereoSound) {
                event.setResultSound(VolumeScaledSound.wrap(event.getSound(), mult, true));
            } else if (ClientHorrorState.eyelidDampAudio
                    && !TheUnseenMod.MOD_ID.equals(loc.getNamespace())) {
                // Приглушение звуков мира во время сонного паралича (с сохранением ITickableSound!)
                event.setResultSound(VolumeScaledSound.wrap(event.getSound(), 0.22F, false));
            } else {
                // Sound Engine 2.0: occlusion muffling behind solid walls for 3D positional horror sounds
                float occlusionVol = 1.0F;
                float occlusionPitch = 1.0F;
                if (TheUnseenMod.MOD_ID.equals(loc.getNamespace())
                        && !event.getSound().isRelative()
                        && event.getSound().getAttenuation() != net.minecraft.client.audio.ISound.AttenuationType.NONE) {
                    Minecraft mcOcc = Minecraft.getInstance();
                    if (mcOcc.player != null && mcOcc.level != null) {
                        Vector3d eye = mcOcc.player.getEyePosition(1.0F);
                        Vector3d sp = new Vector3d(event.getSound().getX(), event.getSound().getY(), event.getSound().getZ());
                        double dSq = eye.distanceToSqr(sp);
                        if (dSq > 9.0D && dSq < 2500.0D) {
                            net.minecraft.util.math.BlockRayTraceResult hit = mcOcc.level.clip(new net.minecraft.util.math.RayTraceContext(
                                    eye, sp, net.minecraft.util.math.RayTraceContext.BlockMode.COLLIDER,
                                    net.minecraft.util.math.RayTraceContext.FluidMode.NONE, mcOcc.player
                            ));
                            if (hit.getType() == net.minecraft.util.math.RayTraceResult.Type.BLOCK
                                    && hit.getLocation().distanceToSqr(eye) < dSq * 0.85D) {
                                occlusionVol = 0.55F;
                                occlusionPitch = 0.92F;
                            }
                        }
                    }
                }
                float finalVol = (isScareSound ? mult : 1.0F) * occlusionVol;
                // Temporary non-persistent Absolute Silence dampening (never changes GameSettings!)
                if (ClientHorrorState.absoluteSilenceTicks > 0 && !TheUnseenMod.MOD_ID.equals(loc.getNamespace())) {
                    float damp = Math.max(0.08F, 1.0F - ClientHorrorState.absoluteSilenceStrength);
                    finalVol *= damp;
                }
                if (Math.abs(finalVol - 1.0F) > 0.01F || Math.abs(occlusionPitch - 1.0F) > 0.01F) {
                    event.setResultSound(VolumeScaledSound.wrap(event.getSound(), finalVol, occlusionPitch, false));
                }
            }
        }

        if (SOUND_GOD_ROAR.equals(loc)) {
            ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, 0.95F);
            ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.70F);
        } else if (SOUND_STATIC_HIT.equals(loc)) {
            ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, 0.78F);
            ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.85F);
        } else if (SOUND_SCREAMER.equals(loc) || SOUND_FRENZIED_SHRIEK.equals(loc)) {
            ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, 0.85F);
            ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.75F);
        }
    }

    private static void clearClientHorrorSession(Minecraft mc) {
        FarmIllusion.clearFarmIllusion();
        if (mc.level != null && mc.level.effects().getSkyRenderHandler() == UnseenSkyRenderer.INSTANCE) {
            mc.level.effects().setSkyRenderHandler(null);
        }
        com.theunseen.client.vfx.ClientIllusionRenderer.clearAll();
        HorrorPostProcessor.close();
        UnseenSkyRenderer.resetErrorFlag();
        AmbientSoundController.stopAll(mc);
        MenuAudioController.stopAll(mc);
        FieldDisplay.reset();
        NightmareEventOverlay.reset();
        if (mc.getToasts() != null) {
            mc.getToasts().clear();
        }
        CLIENT_SOUND_LAST_TICK.clear();
        com.theunseen.client.vfx.ContainerStalkerRenderer.reset();
        restoreDebugInfoIfNeeded(mc);
        ClientHorrorState.reset();
        com.theunseen.client.nightfall.NightfallClientState.reset();
        restoreWindowTitleIfNeeded(mc);
    }

    @SubscribeEvent
    public static void onClientLogin(ClientPlayerNetworkEvent.LoggedInEvent event) {
        Minecraft mc = Minecraft.getInstance();
        clearClientHorrorSession(mc);
        mc.execute(() -> preloadHorrorTextures(mc));
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        clearClientHorrorSession(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        float glitch = MathHelper.lerp(
                event.getPartialTicks(),
                ClientHorrorState.prevGlitchIntensity,
                ClientHorrorState.currentGlitchIntensity
        );
        HorrorPostProcessor.applyPostProcessing(mc, event.getPartialTicks(), glitch);
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        MatrixStack matrixStack = event.getMatrixStack();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        float partialTicks = event.getPartialTicks();

        // 1. Плавная пульсирующая тёмно-кровавая / бездны виньетка (vignette_blood.png)
        float vignetteAlpha = MathHelper.lerp(
                partialTicks,
                ClientHorrorState.prevVignetteAlpha,
                ClientHorrorState.currentVignetteAlpha
        );
        if (vignetteAlpha > 0.015F) {
            renderHorrorVignette(mc, matrixStack, width, height, vignetteAlpha, ClientHorrorState.vignetteCrimson);
        }

        // 1b. Морозная виньетка рядом с UnseenEntity (vignette_frost.png)
        float frostAlpha = MathHelper.lerp(
                partialTicks,
                ClientHorrorState.prevFrostAlpha,
                ClientHorrorState.currentFrostAlpha
        );
        if (frostAlpha > 0.02F) {
            renderTexturedVignette(mc, matrixStack, width, height, VIGNETTE_FROST, frostAlpha);
        }

        // 2. Помехи / глитч-оверлей (безопасный 2D-fallback для Oculus/Sodium или пиковые всплески)
        float glitch = MathHelper.lerp(
                partialTicks,
                ClientHorrorState.prevGlitchIntensity,
                ClientHorrorState.currentGlitchIntensity
        );
        if (!ModConfig.isVisualDistortionsDisabled() && glitch > 0.04F && (HorrorPostProcessor.isUsing2DFallback() || glitch > 0.55F)) {
            HorrorPostProcessor.render2DGlitchFallback(
                    matrixStack,
                    width,
                    height,
                    glitch,
                    mc.player.tickCount,
                    partialTicks
            );
        }

        // 3. Трекер "I SEE YOU" / "BEHIND YOU" + дистанция по центру экрана
        if (ClientHorrorState.iSeeYouActive) {
            renderISeeYouHud(mc, matrixStack, width, height);
        }

        // 4. Мигающие надписи паркура (FASTER / IT WATCHES)
        if (ClientHorrorState.parkourActive && ClientHorrorState.parkourFlashTicks > 0
                && !ClientHorrorState.parkourFlashText.isEmpty()) {
            renderParkourFlashText(mc, matrixStack, width, height);
        }

        // 5. Полноэкранный 2D-скример (Streamer Mode: отключается в Config GUI)
        if (!mc.player.isDeadOrDying() && ClientHorrorState.screamerTicks > 0 && ModConfig.isJumpscareOverlaysEnabled()) {
            renderFullScreenScreamer(mc, matrixStack, width, height);
        }

        // 6. Шторка век сонного паралича (BedsideNightmareSequence)
        if (ClientHorrorState.eyelidTicks > 0) {
            renderEyelidCurtain(matrixStack, width, height);
        }

        // 7. Кинематографичные баннеры ключевых событий (День 10/15/20, Кошмар, Фазы Босса, Очищение)
        NightmareEventOverlay.render(mc, matrixStack, width, height, partialTicks);
        FieldDisplay.render(mc, matrixStack, width, height);
    }

    @SubscribeEvent
    public static void onRenderDebugText(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.renderDebug
                || mc.player.isCreative() || mc.player.isSpectator()
                || !(mc.getCameraEntity() instanceof net.minecraft.entity.player.PlayerEntity)) {
            return;
        }
        if (!ClientHorrorState.nearbyHorrorIn32Blocks
                && !ClientHorrorState.iSeeYouActive
                && ClientHorrorState.nearbyBossPhase <= 0
                && !ClientHorrorState.inNightmareRealm) {
            return;
        }
        List<String> left = event.getLeft();
        for (int i = 0; i < left.size(); i++) {
            String line = left.get(i);
            if (line != null && line.startsWith("E: ")) {
                String distorted = (ClientHorrorState.iSeeYouActive && ((mc.player.tickCount & 4) == 0))
                        ? "E: ?/?, B: ?"
                        : "E: 0/0, B: 0";
                left.set(i, distorted);
                break;
            }
        }
    }

    public static boolean shouldForceFirstPerson() {
        return ClientHorrorState.iSeeYouActive
                || ClientHorrorState.parkourActive
                || ClientHorrorState.forcedLookActive
                || (ClientHorrorState.screamerTicks > 0 && ModConfig.isJumpscareOverlaysEnabled());
    }

    private static void enforceFirstPersonCameraIfNeeded(Minecraft mc) {
        if (mc.player != null && !mc.player.isSpectator()
                && (mc.getCameraEntity() instanceof net.minecraft.entity.player.PlayerEntity)
                && shouldForceFirstPerson()) {
            if (mc.options.getCameraType() != PointOfView.FIRST_PERSON) {
                mc.options.setCameraType(PointOfView.FIRST_PERSON);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderTickEnd(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        // GameRenderer.render пропускает ForgeIngameGui только при hideGui && screen == null
        if (!mc.options.hideGui || mc.screen != null || mc.overlay != null
                || mc.player == null || mc.level == null || mc.player.isDeadOrDying()) {
            return;
        }

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        float partialTicks = event.renderTickTime;

        float vignetteAlpha = MathHelper.lerp(
                partialTicks,
                ClientHorrorState.prevVignetteAlpha,
                ClientHorrorState.currentVignetteAlpha
        );
        if (vignetteAlpha > 0.015F) {
            renderHorrorVignette(mc, HIDDEN_GUI_MATRIX_STACK, width, height, vignetteAlpha, ClientHorrorState.vignetteCrimson);
        }
        if (ClientHorrorState.screamerTicks > 0 && ModConfig.isJumpscareOverlaysEnabled()) {
            renderFullScreenScreamer(mc, HIDDEN_GUI_MATRIX_STACK, width, height);
        }
        if (ClientHorrorState.eyelidTicks > 0) {
            renderEyelidCurtain(HIDDEN_GUI_MATRIX_STACK, width, height);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.isDeadOrDying()
                && ClientHorrorState.screamerTicks > 0
                && ModConfig.isJumpscareOverlaysEnabled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        if (!(event.getGui() instanceof IngameMenuScreen)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.isDeadOrDying()) {
            return;
        }
        if (ClientHorrorState.screamerTicks > 0
                && ModConfig.isJumpscareOverlaysEnabled()
                && ModConfig.isBlockPauseDuringScreamerEnabled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.getCameraEntity() instanceof net.minecraft.entity.player.PlayerEntity)) {
            return;
        }
        enforceFirstPersonCameraIfNeeded(mc);
        if (ClientHorrorState.absoluteSilenceTicks > 0) {
            ClientHorrorState.absoluteSilenceTicks--;
        }
        com.theunseen.client.vfx.ClientIllusionRenderer.tick(mc);

        if (ModConfig.isCameraShakeDisabled()) {
            return;
        }
        float partial = (float) event.getRenderPartialTicks();
        float shake = MathHelper.lerp(
                partial,
                ClientHorrorState.prevShakeIntensity,
                ClientHorrorState.currentShakeIntensity
        );
        float intensity = shake * shake * (ModConfig.isPhotosensitivitySafeMode() ? 2.1F : 4.8F);

        if (intensity > 0.015F) {
            double t = (mc.player.tickCount + partial) * 3.1D;
            float roll = (float) (Math.sin(t * 2.3D) * intensity);
            float pitchOffset = (float) (Math.cos(t * 2.9D) * intensity * 0.65F);
            float yawOffset = (float) (Math.sin(t * 3.7D) * intensity * 0.65F);

            if (Float.isFinite(roll)) {
                event.setRoll(event.getRoll() + roll);
            }
            if (Float.isFinite(pitchOffset)) {
                event.setPitch(MathHelper.clamp(event.getPitch() + pitchOffset, -89.9F, 89.9F));
            }
            if (Float.isFinite(yawOffset)) {
                event.setYaw(event.getYaw() + yawOffset);
            }
        }
    }

    private static float computeOverworldNightFactor(ClientWorld world, float partialTicks) {
        float cos = MathHelper.cos(world.getTimeOfDay(partialTicks) * ((float) Math.PI * 2.0F));
        return MathHelper.clamp((-cos + 0.12F) / 0.48F, 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (event.getInfo() != null && !event.getInfo().getFluidInCamera().isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean inNightmareRealm = mc.level != null && NightmareRealmManager.NIGHTMARE_REALM.equals(mc.level.dimension());
        if (inNightmareRealm) {
            // Густой чёрно-багровый туман карманного Измерения Кошмара
            event.setRed(0.12F);
            event.setGreen(0.008F);
            event.setBlue(0.015F);
        } else if (ClientHorrorState.parkourActive) {
            // Абсолютно чёрный туман бездны на паркуре 20-го дня
            event.setRed(0.01F);
            event.setGreen(0.0F);
            event.setBlue(0.01F);
        } else if (ClientHorrorState.iSeeYouActive) {
            // Активная погоня I SEE YOU: подавление Fullbright/gamma густым багрово-чёрным туманом
            event.setRed(0.07F);
            event.setGreen(0.005F);
            event.setBlue(0.010F);
        } else if (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared) {
            // Густой багрово-чёрный туман кошмара 15–19 дней во всех измерениях
            event.setRed(0.16F);
            event.setGreen(0.015F);
            event.setBlue(0.02F);
        } else if (ClientHorrorState.nearbyBossPhase >= 1) {
            // Рядом Бог Ужаса: подавление Night Vision / Fullbright
            event.setRed(0.08F);
            event.setGreen(0.006F);
            event.setBlue(0.015F);
        } else if (mc.level != null && World.OVERWORLD.equals(mc.level.dimension())
                && (ClientHorrorState.shouldRenderBloodMoon() || ClientHorrorState.shouldRenderEyeMoon())) {
            // Ночной багровый туман во время Кровавой Луны и Луны-Глаза (работает поверх сторонних шейдеров/Oculus)
            float nightFactor = computeOverworldNightFactor(mc.level, (float) event.getRenderPartialTicks());
            if (nightFactor > 0.02F) {
                boolean eyeMoon = ClientHorrorState.shouldRenderEyeMoon();
                float targetR = eyeMoon ? 0.19F : 0.22F;
                float targetG = eyeMoon ? 0.014F : 0.022F;
                float targetB = eyeMoon ? 0.020F : 0.028F;
                event.setRed(MathHelper.lerp(nightFactor, event.getRed(), targetR));
                event.setGreen(MathHelper.lerp(nightFactor, event.getGreen(), targetG));
                event.setBlue(MathHelper.lerp(nightFactor, event.getBlue(), targetB));
            }
        }
    }

    @SubscribeEvent
    public static void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.getInfo() != null && !event.getInfo().getFluidInCamera().isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float intensityMult = MathHelper.clamp((float) ModConfig.getHorrorIntensity(), 0.0F, 1.5F);
        boolean blinded = mc.player != null && mc.player.hasEffect(Effects.BLINDNESS);
        boolean inNightmareRealm = mc.level != null && NightmareRealmManager.NIGHTMARE_REALM.equals(mc.level.dimension());

        if (intensityMult <= 0.01F && !blinded) {
            if (inNightmareRealm) {
                RenderSystem.fogMode(GlStateManager.FogMode.EXP);
                RenderSystem.setupNvFogDistance();
                event.setDensity(0.04F);
                event.setCanceled(true);
            }
            return;
        }

        if (inNightmareRealm) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.setupNvFogDistance();
            event.setDensity(blinded ? 0.28F : MathHelper.clamp(0.115F * intensityMult, 0.04F, 0.22F));
            event.setCanceled(true);
        } else if (ClientHorrorState.parkourActive) {
            // Обязательно включаем FogMode.EXP: иначе при отмене FogDensity остаётся LINEAR-режим и туман не работает
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.setupNvFogDistance();
            event.setDensity(blinded ? 0.28F : MathHelper.clamp(0.115F * intensityMult, 0.03F, 0.22F));
            event.setCanceled(true);
        } else if (ClientHorrorState.iSeeYouActive) {
            float proximity = 1.0F - MathHelper.clamp(ClientHorrorState.distanceToEntity / 65.0F, 0.0F, 1.0F);
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.setupNvFogDistance();
            event.setDensity(blinded ? 0.28F : MathHelper.clamp((0.085F + proximity * 0.125F) * intensityMult, 0.02F, 0.24F));
            event.setCanceled(true);
        } else if (ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.setupNvFogDistance();
            event.setDensity(blinded ? 0.26F : MathHelper.clamp(0.082F * intensityMult, 0.02F, 0.18F));
            event.setCanceled(true);
        } else if (ClientHorrorState.nearbyBossPhase >= 1) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.setupNvFogDistance();
            float baseFog = (ClientHorrorState.nearbyBossPhase >= 2) ? 0.115F : 0.095F;
            event.setDensity(blinded ? 0.26F : MathHelper.clamp(baseFog * intensityMult, 0.02F, 0.20F));
            event.setCanceled(true);
        } else if (mc.level != null && World.OVERWORLD.equals(mc.level.dimension())
                && (ClientHorrorState.shouldRenderBloodMoon() || ClientHorrorState.shouldRenderEyeMoon())) {
            float nightFactor = computeOverworldNightFactor(mc.level, (float) event.getRenderPartialTicks());
            if (nightFactor > 0.15F) {
                boolean eyeMoon = ClientHorrorState.shouldRenderEyeMoon();
                RenderSystem.fogMode(GlStateManager.FogMode.EXP);
                RenderSystem.setupNvFogDistance();
                float moonFog = eyeMoon ? 0.022F + nightFactor * 0.055F : 0.016F + nightFactor * 0.042F;
                event.setDensity(blinded ? 0.26F : MathHelper.clamp(moonFog * intensityMult, 0.01F, 0.14F));
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onClientHeartBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getPlayer() == null || !event.getPlayer().level.isClientSide) {
            return;
        }
        if (ClientHorrorState.parkourActive
                && event.getState().is(Blocks.CRYING_OBSIDIAN)
                && event.getPos().getY() >= HorrorParkourManager.PARKOUR_Y) {
            // Синхронизируем клиентскую анимацию разрушения Сердец Ужаса с серверным ускорением
            event.setNewSpeed(Math.max(event.getOriginalSpeed(), 65.0F));
        }
    }

    private static void applyForcedLook(ClientPlayerEntity player) {
        if (!Double.isFinite(ClientHorrorState.forcedLookTargetX)
                || !Double.isFinite(ClientHorrorState.forcedLookTargetY)
                || !Double.isFinite(ClientHorrorState.forcedLookTargetZ)
                || !Float.isFinite(player.yRot)
                || !Float.isFinite(player.xRot)) {
            ClientHorrorState.forcedLookActive = false;
            return;
        }
        double dx = ClientHorrorState.forcedLookTargetX - player.getX();
        double dy = ClientHorrorState.forcedLookTargetY - player.getEyeY();
        double dz = ClientHorrorState.forcedLookTargetZ - player.getZ();
        double horizSq = dx * dx + dz * dz;
        if (horizSq + dy * dy <= 1.0E-6D) {
            return;
        }
        double horizDist = MathHelper.sqrt(horizSq);

        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float targetPitch = (float) (-(MathHelper.atan2(dy, horizDist) * (180.0D / Math.PI)));
        if (!Float.isFinite(targetYaw) || !Float.isFinite(targetPitch)) {
            ClientHorrorState.forcedLookActive = false;
            return;
        }

        float prevYaw = player.yRot;
        float prevPitch = player.xRot;
        float yawDiff = MathHelper.wrapDegrees(targetYaw - prevYaw);
        float pitchDiff = MathHelper.clamp(targetPitch, -89.9F, 89.9F) - prevPitch;
        float lerpAlpha = MathHelper.clamp(1.0F / Math.max(1, ClientHorrorState.forcedLookRemainingTicks), 0.22F, 0.55F);

        float yawStep = MathHelper.clamp(yawDiff * lerpAlpha, -45.0F, 45.0F);
        float pitchStep = MathHelper.clamp(pitchDiff * lerpAlpha, -35.0F, 35.0F);

        float nextYaw = MathHelper.wrapDegrees(prevYaw + yawStep);
        float nextPitch = MathHelper.clamp(prevPitch + pitchStep, -89.9F, 89.9F);
        if (Float.isFinite(nextYaw) && Float.isFinite(nextPitch)) {
            float adjustedPrevYaw = prevYaw;
            if (nextYaw - adjustedPrevYaw > 180.0F) {
                adjustedPrevYaw += 360.0F;
            } else if (nextYaw - adjustedPrevYaw < -180.0F) {
                adjustedPrevYaw -= 360.0F;
            }
            player.yRotO = adjustedPrevYaw;
            player.xRotO = prevPitch;
            player.yHeadRotO = adjustedPrevYaw;

            player.yRot = nextYaw;
            player.xRot = nextPitch;
            player.yHeadRot = nextYaw;
        }
    }

    private static void updateNearbyHorrorProximity(ClientWorld world, ClientPlayerEntity player) {
        double anomalyRange = 32.0D;
        double proximityRange = 26.0D;
        double closestSq = proximityRange * proximityRange;

        List<LivingEntity> horrors = world.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(anomalyRange),
                e -> e.isAlive() && isHorrorEntity(e)
        );
        ClientHorrorState.nearbyHorrorIn32Blocks = !horrors.isEmpty();

        int maxBossPhase = 0;
        double closestUnseenSq = 14.0D * 14.0D + 1.0D;
        for (int i = 0; i < horrors.size(); i++) {
            LivingEntity entity = horrors.get(i);
            double dSq = player.distanceToSqr(entity);
            if (dSq < closestSq) {
                closestSq = dSq;
            }
            if (entity instanceof UnseenEntity && dSq < closestUnseenSq) {
                closestUnseenSq = dSq;
            }
            if (entity instanceof HorrorGodEntity) {
                int bp = ((HorrorGodEntity) entity).getBossPhase();
                if (bp > maxBossPhase) {
                    maxBossPhase = bp;
                }
            }
        }
        ClientHorrorState.nearbyBossPhase = maxBossPhase;
        ClientHorrorState.unseenFrostProximity = (closestUnseenSq <= 14.0D * 14.0D)
                ? MathHelper.clamp((float) (1.0D - Math.sqrt(closestUnseenSq) / 14.0D), 0.0F, 1.0F)
                : 0.0F;

        double dist = Math.sqrt(closestSq);
        ClientHorrorState.nearbyHorrorProximity = MathHelper.clamp(
                (float) (1.0D - (dist / proximityRange)), 0.0F, 1.0F
        );
    }

    public static boolean shouldSuppressEntityHitbox(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity) || !isHorrorEntity((LivingEntity) entity)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return false;
        }
        return !mc.player.isCreative() && !mc.player.isSpectator();
    }

    private static boolean isHorrorEntity(LivingEntity entity) {
        return ModEntities.HORRORS_TAG.contains(entity.getType())
                || entity instanceof UnseenEntity
                || entity instanceof FrenziedEntity
                || entity instanceof HorrorGodEntity;
    }

    private static void spawnAmbientUnseenSmoke(ClientWorld world, ClientPlayerEntity player) {
        List<UnseenEntity> unseenList = world.getEntitiesOfClass(
                UnseenEntity.class, player.getBoundingBox().inflate(26.0D), UnseenEntity::isAlive);
        if (unseenList.isEmpty()) {
            return;
        }
        UnseenEntity closest = unseenList.get(0);
        double bestSq = player.distanceToSqr(closest);
        for (int i = 1; i < unseenList.size(); i++) {
            UnseenEntity e = unseenList.get(i);
            double dSq = player.distanceToSqr(e);
            if (dSq < bestSq) {
                bestSq = dSq;
                closest = e;
            }
        }
        world.addParticle(
                ModParticles.SHADOW_SMOKE.get(),
                closest.getX() + (VFX_RANDOM.nextDouble() - 0.5D) * 0.8D,
                closest.getY() + 0.3D + VFX_RANDOM.nextDouble() * 1.9D,
                closest.getZ() + (VFX_RANDOM.nextDouble() - 0.5D) * 0.8D,
                0.0D, 0.02D, 0.0D
        );
    }

    private static void updateWindowTitle(Minecraft mc) {
        if (!ModConfig.isWindowTitleHijackEnabled()
                || ClientHorrorState.curseCleared
                || ClientHorrorState.windowTitleMode <= 0) {
            restoreWindowTitleIfNeeded(mc);
            return;
        }

        if (ClientHorrorState.appliedTitleMode == ClientHorrorState.windowTitleMode
                && ClientHorrorState.windowTitleHijacked) {
            return;
        }

        long windowHandle = mc.getWindow().getWindow();
        String title;
        switch (ClientHorrorState.windowTitleMode) {
            case 1:
                title = "I SEE YOU";
                break;
            case 2:
                title = "DON'T CLOSE THE GAME";
                break;
            case 3:
                String playerName = (mc.player != null && mc.player.getGameProfile() != null
                        && mc.player.getGameProfile().getName() != null)
                        ? mc.player.getGameProfile().getName()
                        : ((mc.getUser() != null && mc.getUser().getName() != null) ? mc.getUser().getName() : "YOU");
                title = "I SEE YOU, " + playerName;
                break;
            default:
                restoreWindowTitleIfNeeded(mc);
                return;
        }

        GLFW.glfwSetWindowTitle(windowHandle, title);
        ClientHorrorState.windowTitleHijacked = true;
        ClientHorrorState.appliedTitleMode = ClientHorrorState.windowTitleMode;
    }

    private static void restoreWindowTitleIfNeeded(Minecraft mc) {
        if (ClientHorrorState.windowTitleHijacked) {
            ClientHorrorState.windowTitleHijacked = false;
            ClientHorrorState.appliedTitleMode = 0;
            mc.updateTitle();
        }
    }

    private static void restoreDebugInfoIfNeeded(Minecraft mc) {
        if (ClientHorrorState.savedDebugInfoCaptured) {
            mc.options.reducedDebugInfo = ClientHorrorState.savedReducedDebugInfo;
            ClientHorrorState.savedDebugInfoCaptured = false;
        }
    }

    private static void renderHorrorVignette(Minecraft mc, MatrixStack matrixStack, int width, int height,
                                             float alpha, boolean crimsonTint) {
        if (crimsonTint) {
            renderTexturedVignette(mc, matrixStack, width, height, VIGNETTE_BLOOD, Math.min(1.0F, alpha * 1.15F));
            return;
        }
        int thicknessX = Math.max(24, width / 5);
        int thicknessY = Math.max(24, height / 5);
        int steps = 10;

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        matrixStack.pushPose();
        try {
            for (int i = 0; i < steps; i++) {
                float fraction = 1.0F - ((float) i / (float) steps);
                int a = (int) (alpha * fraction * fraction * 255.0F);
                if (a <= 2) {
                    continue;
                }
                int color = (a << 24);
                int x0 = (i * thicknessX) / steps;
                int x1 = ((i + 1) * thicknessX) / steps;
                int y0 = (i * thicknessY) / steps;
                int y1 = ((i + 1) * thicknessY) / steps;
                AbstractGui.fill(matrixStack, 0, y0, width, y1, color);
                AbstractGui.fill(matrixStack, 0, height - y1, width, height - y0, color);
                AbstractGui.fill(matrixStack, x0, thicknessY, x1, height - thicknessY, color);
                AbstractGui.fill(matrixStack, width - x1, thicknessY, width - x0, height - thicknessY, color);
            }
        } finally {
            matrixStack.popPose();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    private static void renderTexturedVignette(Minecraft mc, MatrixStack matrixStack, int width, int height,
                                               ResourceLocation tex, float alpha) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableAlphaTest();
        RenderSystem.enableBlend();
        // Preserve destination framebuffer alpha (1.0) so feathered vignettes never punch transparent holes.
        RenderSystem.blendFuncSeparate(
                org.lwjgl.opengl.GL11.GL_SRC_ALPHA,
                org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA,
                org.lwjgl.opengl.GL11.GL_ZERO,
                org.lwjgl.opengl.GL11.GL_ONE
        );
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, MathHelper.clamp(alpha, 0.0F, 1.0F));
        try {
            mc.getTextureManager().bind(tex);
            AbstractGui.blit(matrixStack, 0, 0, 0.0F, 0.0F, width, height, width, height);
        } finally {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableAlphaTest();
            RenderSystem.enableDepthTest();
        }
    }

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.level;
        if (player == null || world == null) {
            return;
        }
        com.theunseen.client.vfx.ClientIllusionRenderer.render(event.getMatrixStack(), mc, event.getPartialTicks());
        if (!ModItems.ABYSSAL_LANTERN.isPresent()) {
            return;
        }
        boolean holdingLantern = player.getMainHandItem().getItem() == ModItems.ABYSSAL_LANTERN.get()
                || player.getOffhandItem().getItem() == ModItems.ABYSSAL_LANTERN.get();
        if (!holdingLantern) {
            return;
        }

        List<UnseenEntity> unseenList = world.getEntitiesOfClass(
                UnseenEntity.class,
                player.getBoundingBox().inflate(24.0D),
                UnseenEntity::isAlive
        );
        if (unseenList.isEmpty()) {
            return;
        }

        MatrixStack ms = event.getMatrixStack();
        Vector3d camPos = mc.gameRenderer.getMainCamera().getPosition();
        IRenderTypeBuffer.Impl buffer = mc.renderBuffers().bufferSource();
        com.mojang.blaze3d.vertex.IVertexBuilder lineBuf = buffer.getBuffer(RenderType.lines());

        RenderSystem.disableDepthTest();
        ms.pushPose();
        try {
            ms.translate(-camPos.x, -camPos.y, -camPos.z);
            float pulse = 0.62F + 0.38F * MathHelper.sin(player.tickCount * 0.25F);
            for (int i = 0; i < unseenList.size(); i++) {
                UnseenEntity u = unseenList.get(i);
                AxisAlignedBB bb = u.getBoundingBox().inflate(0.08D);
                WorldRenderer.renderLineBox(ms, lineBuf, bb, 0.95F, 0.08F, 0.20F, pulse);
            }
            buffer.endBatch(RenderType.lines());
        } finally {
            ms.popPose();
            RenderSystem.enableDepthTest();
        }
    }

    private static void renderISeeYouHud(Minecraft mc, MatrixStack matrixStack, int width, int height) {
        FontRenderer font = mc.font;
        String headline = ClientHorrorState.isBehindYouPhase ? "BEHIND YOU" : "I SEE YOU";
        int distRounded = Math.max(0, Math.round(ClientHorrorState.distanceToEntity));
        String subline = ClientHorrorState.isBehindYouPhase
                ? "0 blocks away..."
                : (distRounded + " blocks away...");

        long timeSeed = System.currentTimeMillis();
        float shakeAmp = ModConfig.isMenuFlickerDisabled() ? 0.0F : (ClientHorrorState.isBehindYouPhase ? 5.0F : 2.2F);
        float jitterX = (float) (Math.sin(timeSeed * 0.09D) * shakeAmp);
        float jitterY = (float) (Math.cos(timeSeed * 0.13D) * shakeAmp);

        // Крупный дрожащий красный заголовок
        matrixStack.pushPose();
        try {
            float scale = 3.2F;
            matrixStack.translate((width / 2.0F) + jitterX, (height * 0.30F) + jitterY, 0.0F);
            matrixStack.scale(scale, scale, 1.0F);
            int textWidth = font.width(headline);
            font.drawShadow(matrixStack, headline, -textWidth / 2.0F, 0.0F, 0xFFCC0000);
        } finally {
            matrixStack.popPose();
        }

        // Счётчик дистанции прямо под заголовком
        matrixStack.pushPose();
        try {
            float subScale = 1.4F;
            matrixStack.translate((width / 2.0F) - jitterX * 0.5F, (height * 0.30F) + 34.0F, 0.0F);
            matrixStack.scale(subScale, subScale, 1.0F);
            int subWidth = font.width(subline);
            font.drawShadow(matrixStack, subline, -subWidth / 2.0F, 0.0F, 0xFFFF3333);
        } finally {
            matrixStack.popPose();
        }
    }

    private static void renderParkourFlashText(Minecraft mc, MatrixStack matrixStack, int width, int height) {
        FontRenderer font = mc.font;
        String text = ClientHorrorState.parkourFlashText;
        long seed = System.currentTimeMillis();
        double pAmp = ModConfig.isMenuFlickerDisabled() ? 0.0D : 3.0D;
        float jitterX = (float) (Math.sin(seed * 0.11D) * pAmp);
        float jitterY = (float) (Math.cos(seed * 0.15D) * pAmp);

        matrixStack.pushPose();
        try {
            matrixStack.translate((width / 2.0F) + jitterX, (height * 0.24F) + jitterY, 0.0F);
            matrixStack.scale(2.6F, 2.6F, 1.0F);
            int textWidth = font.width(text);
            font.drawShadow(matrixStack, text, -textWidth / 2.0F, 0.0F, 0xFFB80000);
        } finally {
            matrixStack.popPose();
        }
    }

    private static void renderFullScreenScreamer(Minecraft mc, MatrixStack matrixStack, int width, int height) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        ResourceLocation tex = resolveScreamerTexture(mc);
        mc.getTextureManager().bind(tex);

        long seed = System.currentTimeMillis();
        double jitterAmp = ModConfig.isPhotosensitivitySafeMode() ? 2.0D : 10.0D;
        int jx = (int) (Math.sin(seed * 0.25D) * jitterAmp);
        int jy = (int) (Math.cos(seed * 0.31D) * jitterAmp);
        int pad = 14;

        // Aspect-ratio safe cover scaling (prevents stretched face on 16:9 and 21:9 ultrawide monitors)
        int drawSize = Math.max(width, height) + pad * 2;
        int drawX = (width - drawSize) / 2 + jx;
        int drawY = (height - drawSize) / 2 + jy;

        AbstractGui.blit(
                matrixStack,
                drawX,
                drawY,
                0.0F,
                0.0F,
                drawSize,
                drawSize,
                drawSize,
                drawSize
        );

        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static ResourceLocation resolveScreamerTexture(Minecraft mc) {
        if (ClientHorrorState.screamerVariant == 2 || ClientHorrorState.nearbyBossPhase >= 1) {
            return SCREAMER_GOD;
        }
        if (ClientHorrorState.screamerVariant == 1) {
            return SCREAMER_FRENZIED;
        }
        if (mc.player != null && mc.level != null) {
            List<FrenziedEntity> nearbyF = mc.level.getEntitiesOfClass(
                    FrenziedEntity.class, mc.player.getBoundingBox().inflate(10.0D), FrenziedEntity::isAlive
            );
            if (!nearbyF.isEmpty()) {
                return SCREAMER_FRENZIED;
            }
        }
        return SCREAMER_OVERLAY;
    }

    private static void renderEyelidCurtain(MatrixStack matrixStack, int width, int height) {
        int ticks = ClientHorrorState.eyelidTicks;
        int maxTicks = Math.max(1, ClientHorrorState.eyelidMaxTicks);
        float progress = 1.0F - ((float) ticks / (float) maxTicks);
        float envelope;
        if (progress < 0.22F) {
            envelope = progress / 0.22F;
        } else if (progress > 0.80F) {
            envelope = (1.0F - progress) / 0.20F;
        } else {
            envelope = 0.82F + 0.16F * MathHelper.sin(progress * 18.0F);
        }
        float closed = MathHelper.clamp(envelope * ClientHorrorState.eyelidIntensity, 0.0F, 0.96F);
        int lidH = Math.round(height * 0.40F * closed);
        if (lidH <= 2) {
            return;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            AbstractGui.fill(matrixStack, 0, 0, width, lidH, 0xF0000000);
            AbstractGui.fill(matrixStack, 0, height - lidH, width, height, 0xF0000000);
            AbstractGui.fill(matrixStack, 0, lidH, width, Math.min(height, lidH + 10), 0x88000000);
            AbstractGui.fill(matrixStack, 0, Math.max(0, height - lidH - 10), width, height - lidH, 0x88000000);
        } finally {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }
}
