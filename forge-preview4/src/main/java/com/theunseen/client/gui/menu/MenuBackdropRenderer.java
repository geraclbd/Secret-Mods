package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.renderer.UnseenSkyRenderer;
import com.theunseen.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Zero-allocation multi-layer animated horror backdrop renderer:
 * 1) Environment sky gradient
 * 2) Celestial blood moon / eye moon / abyss glow tracking mouse slightly
 * 3) Far horizon silhouette (woods / gothic ruins / abyss vault)
 * 4) Procedural scrolling mist layer 1 (GL_REPEAT)
 * 5) Lurking creature silhouette (vanishes gently if cursor approaches within 55px)
 * 6) Near framing silhouette + sanctum brazier glow
 * 7) Procedural scrolling mist layer 2 (GL_REPEAT)
 * 8) 64 parallel-array floating ash/ember/soul-spark particles
 * 9) Textured dark vignette
 * 10) Rare subtle visual anomalies (ONLY when !disableMenuFlicker && !photosensitivitySafeMode && intensity > 0.1)
 */
@OnlyIn(Dist.CLIENT)
public final class MenuBackdropRenderer {

    public static final ResourceLocation TITLE_LOGO =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/title_logo.png");
    public static final ResourceLocation LAYER_FOREST_FAR =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_forest_far.png");
    public static final ResourceLocation LAYER_FOREST_NEAR =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_forest_near.png");
    public static final ResourceLocation LAYER_RUINS_FAR =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_ruins_far.png");
    public static final ResourceLocation LAYER_RUINS_NEAR =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_ruins_near.png");
    public static final ResourceLocation LAYER_SANCTUM_ARCH =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_sanctum_arch.png");
    public static final ResourceLocation LAYER_FOG_SHEET =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/layer_fog_sheet.png");
    public static final ResourceLocation SILHOUETTE_UNSEEN =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/silhouette_unseen.png");
    public static final ResourceLocation SILHOUETTE_FRENZIED =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/silhouette_frenzied.png");
    public static final ResourceLocation SILHOUETTE_HORROR_GOD =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/silhouette_horror_god.png");
    public static final ResourceLocation SILHOUETTE_WATCHER =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/silhouette_watcher.png");
    public static final ResourceLocation SILHOUETTE_CRAWLER =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/menu/silhouette_crawler.png");
    private static final ResourceLocation VIGNETTE_BLOOD =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/vignette_blood.png");

    private static final int PARTICLE_COUNT = 64;
    private static final long CROSSFADE_MS = 1200L;
    private static final float CURSOR_SCARE_RADIUS_SQ = 55.0F * 55.0F;

    private static final Random RNG = new Random(0x20DA75L);

    // Parallel primitive arrays — ZERO heap allocations inside render()!
    private static final float[] P_X = new float[PARTICLE_COUNT];
    private static final float[] P_Y = new float[PARTICLE_COUNT];
    private static final float[] P_VX = new float[PARTICLE_COUNT];
    private static final float[] P_VY = new float[PARTICLE_COUNT];
    private static final float[] P_SIZE = new float[PARTICLE_COUNT];
    private static final float[] P_ALPHA = new float[PARTICLE_COUNT];
    private static final float[] P_PHASE = new float[PARTICLE_COUNT];
    private static boolean particlesInitialized = false;

    private static MenuEnvironment currentEnv = MenuEnvironment.ASHEN_WOODS;
    @Nullable
    private static MenuEnvironment previousEnv = null;
    private static long envSwitchTimeMs = 0L;

    private static float smoothedMouseX = 0.0F;
    private static float smoothedMouseY = 0.0F;
    private static long lastFrameMs = 0L;

    // Creature appearance state machine (no object allocations)
    private static int creatureVariant = 0; // 0=Unseen, 1=Frenzied, 2=HorrorGod, 3=Watcher, 4=Crawler
    private static float creatureAnchorX = 0.72F; // normalized [0..1]
    private static float creatureAlpha = 0.0F;
    private static float creatureHoldSeconds = 0.0F;
    private static float creatureCooldownSeconds = 2.8F;
    private static boolean creatureVanishing = false;

    // Rare subtle visual anomaly state
    private static float anomalyCooldownSeconds = 8.0F;
    private static float anomalyRemainingSeconds = 0.0F;
    private static float anomalyBandY = 0.45F;
    private static float anomalyBandH = 0.04F;
    private static float anomalyOffsetX = 4.0F;

    private MenuBackdropRenderer() {
    }

    public static void initParticlesIfNeeded() {
        if (particlesInitialized) {
            return;
        }
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            respawnParticle(i, true);
        }
        particlesInitialized = true;
    }

    private static void respawnParticle(int i, boolean anywhere) {
        P_X[i] = RNG.nextFloat();
        P_Y[i] = anywhere ? RNG.nextFloat() : (1.02F + RNG.nextFloat() * 0.10F);
        P_VX[i] = (RNG.nextFloat() - 0.5F) * 0.018F;
        P_VY[i] = -(0.016F + RNG.nextFloat() * 0.042F);
        P_SIZE[i] = 1.0F + RNG.nextFloat() * 2.2F;
        P_ALPHA[i] = 0.16F + RNG.nextFloat() * 0.48F;
        P_PHASE[i] = RNG.nextFloat() * 6.2831855F;
    }

    public static void setEnvironment(MenuEnvironment env, boolean instant) {
        if (env == null) {
            return;
        }
        if (instant || env == currentEnv) {
            currentEnv = env;
            previousEnv = null;
            envSwitchTimeMs = 0L;
            return;
        }
        previousEnv = currentEnv;
        currentEnv = env;
        envSwitchTimeMs = System.currentTimeMillis();
    }

    public static MenuEnvironment getCurrentEnvironment() {
        return currentEnv;
    }

    public static void preloadMenuTextures(@Nullable Minecraft mc) {
        if (mc == null || mc.getTextureManager() == null) {
            return;
        }
        mc.getTextureManager().bind(TITLE_LOGO);
        mc.getTextureManager().bind(LAYER_FOREST_FAR);
        mc.getTextureManager().bind(LAYER_FOREST_NEAR);
        mc.getTextureManager().bind(LAYER_RUINS_FAR);
        mc.getTextureManager().bind(LAYER_RUINS_NEAR);
        mc.getTextureManager().bind(LAYER_SANCTUM_ARCH);
        mc.getTextureManager().bind(LAYER_FOG_SHEET);
        mc.getTextureManager().bind(SILHOUETTE_UNSEEN);
        mc.getTextureManager().bind(SILHOUETTE_FRENZIED);
        mc.getTextureManager().bind(SILHOUETTE_HORROR_GOD);
        mc.getTextureManager().bind(SILHOUETTE_WATCHER);
        mc.getTextureManager().bind(SILHOUETTE_CRAWLER);
        mc.getTextureManager().bind(VIGNETTE_BLOOD);
        mc.getTextureManager().bind(UnseenSkyRenderer.BLOOD_MOON_LOCATION);
        mc.getTextureManager().bind(UnseenSkyRenderer.EYE_MOON_LOCATION);
    }

    public static void renderMainBackdrop(Minecraft mc, MatrixStack ms, int width, int height,
                                          int mouseX, int mouseY, float alphaScale) {
        renderInternal(mc, ms, width, height, mouseX, mouseY, alphaScale, true, 0.0F);
    }

    public static void renderSubScreenBackdrop(Minecraft mc, MatrixStack ms, int width, int height,
                                               int mouseX, int mouseY, float darkenAlpha) {
        renderInternal(mc, ms, width, height, mouseX, mouseY, 1.0F, false, darkenAlpha);
    }

    private static void renderInternal(Minecraft mc, MatrixStack ms, int width, int height,
                                       int mouseX, int mouseY, float alphaScale,
                                       boolean allowCreatureAndAnomalies, float darkenAlpha) {
        if (mc == null || width <= 0 || height <= 0) {
            return;
        }
        initParticlesIfNeeded();

        long now = System.currentTimeMillis();
        float dt = (lastFrameMs == 0L) ? 0.016F : MathHelper.clamp((now - lastFrameMs) / 1000.0F, 0.001F, 0.1F);
        lastFrameMs = now;
        float timeSec = (now % 3600000L) * 0.001F;

        // Smooth normalized mouse parallax in [-1..1]
        float targetMx = MathHelper.clamp((mouseX / (float) width) * 2.0F - 1.0F, -1.0F, 1.0F);
        float targetMy = MathHelper.clamp((mouseY / (float) height) * 2.0F - 1.0F, -1.0F, 1.0F);
        float lerpFactor = MathHelper.clamp(dt * 4.5F, 0.0F, 1.0F);
        smoothedMouseX += (targetMx - smoothedMouseX) * lerpFactor;
        smoothedMouseY += (targetMy - smoothedMouseY) * lerpFactor;

        float intensity = (float) MathHelper.clamp(ModConfig.getHorrorIntensity(), 0.0D, 1.5D);
        float envBlend = 1.0F;
        if (previousEnv != null && envSwitchTimeMs > 0L) {
            envBlend = MathHelper.clamp((now - envSwitchTimeMs) / (float) CROSSFADE_MS, 0.0F, 1.0F);
            if (envBlend >= 1.0F) {
                previousEnv = null;
                envSwitchTimeMs = 0L;
            }
        }

        // Advance particles every frame (zero allocation)
        float pSpeed = 0.65F + 0.45F * intensity;
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            P_X[i] += (P_VX[i] + (float) Math.sin(timeSec * 0.9F + P_PHASE[i]) * 0.006F) * dt * pSpeed;
            P_Y[i] += P_VY[i] * dt * pSpeed;
            if (P_Y[i] < -0.05F || P_X[i] < -0.06F || P_X[i] > 1.06F) {
                respawnParticle(i, false);
            }
        }

        // Update creature silhouette & subtle anomaly timers
        if (allowCreatureAndAnomalies) {
            updateCreature(dt, width, height, mouseX, mouseY);
            updateAnomaly(dt, intensity);
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            // Render previous env underneath during crossfade
            if (previousEnv != null && envBlend < 1.0F) {
                renderEnvironmentLayers(mc, ms, width, height, timeSec, previousEnv, alphaScale, intensity, false);
                renderEnvironmentLayers(mc, ms, width, height, timeSec, currentEnv, alphaScale * envBlend, intensity, allowCreatureAndAnomalies);
            } else {
                renderEnvironmentLayers(mc, ms, width, height, timeSec, currentEnv, alphaScale, intensity, allowCreatureAndAnomalies);
            }

            // 8. Floating ash/ember/soul-spark particles
            if (intensity > 0.01F) {
                int activeCount = Math.min(PARTICLE_COUNT, Math.max(8, Math.round(PARTICLE_COUNT * Math.min(1.0F, 0.35F + intensity * 0.65F))));
                int pRgb = currentEnv.particleColor & 0x00FFFFFF;
                for (int i = 0; i < activeCount; i++) {
                    float twinkle = 0.65F + 0.35F * (float) Math.sin(timeSec * 2.4F + P_PHASE[i]);
                    int a = MathHelper.clamp((int) (P_ALPHA[i] * twinkle * alphaScale * 255.0F), 0, 220);
                    if (a <= 4) {
                        continue;
                    }
                    int px = (int) (P_X[i] * width + smoothedMouseX * (P_SIZE[i] * 5.0F));
                    int py = (int) (P_Y[i] * height + smoothedMouseY * (P_SIZE[i] * 3.0F));
                    int s = Math.max(1, Math.round(P_SIZE[i]));
                    AbstractGui.fill(ms, px, py, px + s, py + s, (a << 24) | pRgb);
                }
            }

            // Optional darkening veil for sub-screens (Options/Config/Pause/World Load)
            if (darkenAlpha > 0.01F) {
                int da = MathHelper.clamp((int) (darkenAlpha * 255.0F), 0, 235);
                AbstractGui.fill(ms, 0, 0, width, height, (da << 24) | 0x050307);
            }

            // 9. Dark crimson-tinted vignette framing screen edges
            float vigAlpha = MathHelper.clamp((0.48F + 0.22F * Math.min(1.0F, intensity)) * alphaScale, 0.0F, 0.88F);
            renderTintedFull(mc, ms, width, height, VIGNETTE_BLOOD,
                    currentEnv == MenuEnvironment.ASHEN_WOODS ? 0.16F : 0.72F,
                    0.12F,
                    currentEnv == MenuEnvironment.NIGHTMARE_SANCTUM ? 0.38F : 0.14F,
                    vigAlpha);

            // Soft bottom & top edge darkening for legibility
            drawGradientQuad(ms, 0, 0, width, (int) (height * 0.22F), 0xB8030206, 0x00030206);
            drawGradientQuad(ms, 0, (int) (height * 0.76F), width, height, 0x00030206, 0xCC030206);

            // 10. Rare visual anomaly (ONLY when allowed by flicker, distortions & intensity settings!)
            if (allowCreatureAndAnomalies && anomalyRemainingSeconds > 0.0F
                    && !ModConfig.isMenuFlickerDisabled() && !ModConfig.isVisualDistortionsDisabled() && intensity > 0.1F) {
                int by = (int) (anomalyBandY * height);
                int bh = Math.max(2, (int) (anomalyBandH * height));
                int aRed = MathHelper.clamp((int) (48 * intensity), 14, 72);
                int aScan = MathHelper.clamp((int) (34 * intensity), 10, 52);
                AbstractGui.fill(ms, (int) anomalyOffsetX, by, width + (int) anomalyOffsetX, by + bh, (aRed << 24) | 0xAA1824);
                AbstractGui.fill(ms, 0, by + bh, width, by + bh + 1, (aScan << 24) | 0xFFFFFF);
            }
        } finally {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    private static void renderEnvironmentLayers(Minecraft mc, MatrixStack ms, int width, int height,
                                                float timeSec, MenuEnvironment env, float layerAlpha,
                                                float intensity, boolean drawCreature) {
        if (layerAlpha <= 0.01F) {
            return;
        }
        int topCol = applyAlpha(env.skyTopColor, layerAlpha);
        int botCol = applyAlpha(env.skyBottomColor, layerAlpha);
        // 1. Sky vertical gradient
        drawGradientQuad(ms, 0, 0, width, height, topCol, botCol);

        // 2. Celestial body (Moon / Eye / Abyss Glow) slightly tracking cursor
        float moonBaseX = width * 0.73F - smoothedMouseX * 9.0F;
        float moonBaseY = height * 0.27F - smoothedMouseY * 6.0F;
        float moonSize = Math.max(74.0F, Math.min(width, height) * 0.34F);

        if (env == MenuEnvironment.BLOOD_MOON_RUINS) {
            // Soft red halo
            int hCol = applyAlpha(0x38C91826, layerAlpha);
            drawRadialGlowSquare(ms, moonBaseX, moonBaseY, moonSize * 1.45F, hCol);
            renderTexturedCentered(mc, ms, UnseenSkyRenderer.BLOOD_MOON_LOCATION,
                    moonBaseX, moonBaseY, moonSize, moonSize, 1.0F, 0.90F, 0.90F, layerAlpha * 0.95F);
        } else if (env == MenuEnvironment.EYE_ABYSS) {
            int hCol = applyAlpha(0x3EC41840, layerAlpha);
            drawRadialGlowSquare(ms, moonBaseX, moonBaseY, moonSize * 1.55F, hCol);
            float pulse = 0.96F + 0.04F * (float) Math.sin(timeSec * 1.3F);
            renderTexturedCentered(mc, ms, UnseenSkyRenderer.EYE_MOON_LOCATION,
                    moonBaseX, moonBaseY, moonSize * pulse, moonSize * pulse, 1.0F, 0.92F, 0.95F, layerAlpha * 0.96F);
        } else if (env == MenuEnvironment.ASHEN_WOODS) {
            // Pale cold moon aura
            drawRadialGlowSquare(ms, moonBaseX, moonBaseY, moonSize * 1.6F, applyAlpha(0x28DCE8F8, layerAlpha));
            drawRadialGlowSquare(ms, moonBaseX, moonBaseY, moonSize * 0.72F, applyAlpha(0x88EBF2FA, layerAlpha));
        } else if (env == MenuEnvironment.CURSED_CATHEDRAL) {
            // Cathedral rose-crimson halo behind ruined arches
            drawRadialGlowSquare(ms, width * 0.66F - smoothedMouseX * 8.0F, height * 0.28F - smoothedMouseY * 5.0F,
                    moonSize * 1.9F, applyAlpha(0x36B01834, layerAlpha));
            renderTexturedCentered(mc, ms, UnseenSkyRenderer.BLOOD_MOON_LOCATION,
                    width * 0.66F - smoothedMouseX * 8.0F, height * 0.28F - smoothedMouseY * 5.0F,
                    moonSize * 0.92F, moonSize * 0.92F, 0.92F, 0.44F, 0.56F, layerAlpha * 0.72F);
        } else {
            // Sanctum cold purple-crimson abyss rift
            drawRadialGlowSquare(ms, width * 0.50F - smoothedMouseX * 6.0F, height * 0.34F,
                    moonSize * 2.1F, applyAlpha(0x32982864, layerAlpha));
            renderTexturedCentered(mc, ms, UnseenSkyRenderer.EYE_MOON_LOCATION,
                    width * 0.50F - smoothedMouseX * 6.0F, height * 0.34F,
                    moonSize * 0.85F, moonSize * 0.85F, 0.86F, 0.58F, 0.95F, layerAlpha * 0.45F);
        }

        // 3. Far horizon silhouette
        ResourceLocation farTex = (env == MenuEnvironment.ASHEN_WOODS) ? LAYER_FOREST_FAR : LAYER_RUINS_FAR;
        float farShiftX = -smoothedMouseX * 12.0F;
        float farShiftY = -smoothedMouseY * 4.0F;
        renderParallaxWideLayer(mc, ms, farTex, width, height, farShiftX, farShiftY,
                0.82F, 0.82F, 0.88F, layerAlpha * (env == MenuEnvironment.EYE_ABYSS ? 0.55F : 0.92F));

        // 4. Procedural scrolling mist layer 1 (GL_REPEAT seamless horizontal wrap)
        float fogMul = 0.45F + 0.55F * Math.min(1.0F, intensity);
        renderScrollingFog(mc, ms, width, height, height * 0.36F, height * 0.56F,
                timeSec * 0.022F + smoothedMouseX * 0.015F,
                env.fogColorFar, layerAlpha * 0.42F * fogMul);

        // 5. Lurking creature silhouette behind foreground mist/trees
        if (drawCreature && creatureAlpha > 0.01F && intensity > 0.05F) {
            ResourceLocation cTex;
            float cw;
            float ch;
            if (creatureVariant == 2) {
                cTex = SILHOUETTE_HORROR_GOD;
                ch = height * 0.68F;
                cw = ch;
            } else if (creatureVariant == 1) {
                cTex = SILHOUETTE_FRENZIED;
                ch = height * 0.36F;
                cw = ch;
            } else if (creatureVariant == 3) {
                cTex = SILHOUETTE_WATCHER;
                ch = height * 0.66F;
                cw = ch * 0.5F;
            } else if (creatureVariant == 4) {
                cTex = SILHOUETTE_CRAWLER;
                ch = height * 0.30F;
                cw = ch * 1.4F;
            } else {
                cTex = SILHOUETTE_UNSEEN;
                ch = height * 0.58F;
                cw = ch * 0.5F;
            }
            float cx = creatureAnchorX * width - smoothedMouseX * 18.0F;
            float cy = height * 0.84F - ch * 0.5F - smoothedMouseY * 5.0F;
            renderTexturedCentered(mc, ms, cTex, cx, cy, cw, ch, 1.0F, 1.0F, 1.0F,
                    creatureAlpha * layerAlpha * 0.85F);
        }

        // 6. Near framing silhouette
        ResourceLocation nearTex;
        if (env == MenuEnvironment.ASHEN_WOODS) {
            nearTex = LAYER_FOREST_NEAR;
        } else if (env == MenuEnvironment.NIGHTMARE_SANCTUM || env == MenuEnvironment.CURSED_CATHEDRAL) {
            nearTex = LAYER_SANCTUM_ARCH;
        } else {
            nearTex = LAYER_RUINS_NEAR;
        }
        float nearShiftX = -smoothedMouseX * 26.0F;
        float nearShiftY = -smoothedMouseY * 8.0F;
        renderParallaxWideLayer(mc, ms, nearTex, width, height, nearShiftX, nearShiftY,
                1.0F, 1.0F, 1.0F, layerAlpha * (env == MenuEnvironment.EYE_ABYSS ? 0.62F : 0.96F));

        // Sanctum soul-fire brazier glow pulse
        if (env == MenuEnvironment.NIGHTMARE_SANCTUM) {
            float flame = 0.72F + 0.28F * (float) Math.sin(timeSec * 4.2F);
            float bxLeft = width * 0.232F + nearShiftX * 0.9F;
            float bxRight = width * 0.768F + nearShiftX * 0.9F;
            float by = height * 0.785F + nearShiftY * 0.5F;
            float br = Math.max(24.0F, height * 0.14F) * flame;
            int gCol = applyAlpha(0x36F0424F, layerAlpha);
            drawRadialGlowSquare(ms, bxLeft, by, br, gCol);
            drawRadialGlowSquare(ms, bxRight, by, br, gCol);
        }

        // 7. Procedural scrolling mist layer 2 (closer, faster, softer)
        renderScrollingFog(mc, ms, width, height, height * 0.56F, height * 0.46F,
                -timeSec * 0.036F + smoothedMouseX * 0.025F,
                env.fogColorNear, layerAlpha * 0.30F * fogMul);
    }

    private static void updateCreature(float dt, int width, int height, int mouseX, int mouseY) {
        if (creatureAlpha <= 0.005F && !creatureVanishing) {
            creatureCooldownSeconds -= dt;
            if (creatureCooldownSeconds <= 0.0F) {
                if (currentEnv == MenuEnvironment.EYE_ABYSS || currentEnv == MenuEnvironment.NIGHTMARE_SANCTUM) {
                    int r = RNG.nextInt(10);
                    creatureVariant = (r < 4) ? 2 : ((r < 7) ? 3 : 0);
                } else if (currentEnv == MenuEnvironment.CURSED_CATHEDRAL) {
                    int r = RNG.nextInt(10);
                    creatureVariant = (r < 4) ? 3 : ((r < 7) ? 4 : 2);
                } else if (currentEnv == MenuEnvironment.BLOOD_MOON_RUINS) {
                    int r = RNG.nextInt(10);
                    creatureVariant = (r < 4) ? 1 : ((r < 7) ? 4 : 0);
                } else {
                    int r = RNG.nextInt(10);
                    creatureVariant = (r < 5) ? 0 : ((r < 8) ? 3 : 1);
                }
                creatureAnchorX = 0.62F + RNG.nextFloat() * 0.24F;
                creatureHoldSeconds = 4.5F + RNG.nextFloat() * 4.0F;
                creatureVanishing = false;
                creatureAlpha = 0.01F;
            }
            return;
        }

        // Scare away immediately if cursor gets too close
        float cx = creatureAnchorX * width - smoothedMouseX * 18.0F;
        float cy = height * 0.62F;
        float dx = mouseX - cx;
        float dy = mouseY - cy;
        if (!creatureVanishing && (dx * dx + dy * dy) < CURSOR_SCARE_RADIUS_SQ) {
            creatureVanishing = true;
        }

        if (creatureVanishing) {
            creatureAlpha = Math.max(0.0F, creatureAlpha - dt * 2.8F);
            if (creatureAlpha <= 0.005F) {
                creatureAlpha = 0.0F;
                creatureVanishing = false;
                creatureCooldownSeconds = 6.5F + RNG.nextFloat() * 6.0F;
            }
        } else {
            if (creatureHoldSeconds > 0.0F) {
                creatureHoldSeconds -= dt;
                creatureAlpha = Math.min(0.88F, creatureAlpha + dt * 0.55F);
            } else {
                creatureAlpha = Math.max(0.0F, creatureAlpha - dt * 0.35F);
                if (creatureAlpha <= 0.005F) {
                    creatureAlpha = 0.0F;
                    creatureCooldownSeconds = 5.5F + RNG.nextFloat() * 6.5F;
                }
            }
        }
    }

    private static void updateAnomaly(float dt, float intensity) {
        if (ModConfig.isMenuFlickerDisabled() || ModConfig.isVisualDistortionsDisabled() || intensity <= 0.1F) {
            anomalyRemainingSeconds = 0.0F;
            return;
        }
        if (anomalyRemainingSeconds > 0.0F) {
            anomalyRemainingSeconds = Math.max(0.0F, anomalyRemainingSeconds - dt);
            return;
        }
        anomalyCooldownSeconds -= dt * (0.6F + 0.6F * intensity);
        if (anomalyCooldownSeconds <= 0.0F) {
            anomalyRemainingSeconds = 0.07F + RNG.nextFloat() * 0.09F;
            anomalyBandY = 0.12F + RNG.nextFloat() * 0.72F;
            anomalyBandH = 0.008F + RNG.nextFloat() * 0.025F;
            anomalyOffsetX = (RNG.nextFloat() - 0.5F) * 18.0F;
            anomalyCooldownSeconds = 9.0F + RNG.nextFloat() * 14.0F;
        }
    }

    private static void renderScrollingFog(Minecraft mc, MatrixStack ms, int width, int height,
                                           float y, float bandH, float scrollU, int rgbColor, float alpha) {
        if (alpha <= 0.008F) {
            return;
        }
        float r = ((rgbColor >> 16) & 0xFF) / 255.0F;
        float g = ((rgbColor >> 8) & 0xFF) / 255.0F;
        float b = (rgbColor & 0xFF) / 255.0F;
        float u0 = scrollU - (float) Math.floor(scrollU);
        float u1 = u0 + 1.35F;

        mc.getTextureManager().bind(LAYER_FOG_SHEET);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        RenderSystem.color4f(r, g, b, MathHelper.clamp(alpha, 0.0F, 1.0F));
        try {
            drawTexturedQuad(ms, 0.0F, y, (float) width, bandH, u0, 0.0F, u1, 1.0F);
        } finally {
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void renderParallaxWideLayer(Minecraft mc, MatrixStack ms, ResourceLocation tex,
                                                int width, int height, float shiftX, float shiftY,
                                                float r, float g, float b, float alpha) {
        if (alpha <= 0.008F) {
            return;
        }
        float padX = 36.0F;
        float padY = 14.0F;
        mc.getTextureManager().bind(tex);
        RenderSystem.color4f(r, g, b, MathHelper.clamp(alpha, 0.0F, 1.0F));
        drawTexturedQuad(ms, -padX + shiftX, -padY + shiftY, width + padX * 2.0F, height + padY * 2.0F,
                0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void renderTexturedCentered(Minecraft mc, MatrixStack ms, ResourceLocation tex,
                                               float cx, float cy, float w, float h,
                                               float r, float g, float b, float alpha) {
        if (alpha <= 0.008F) {
            return;
        }
        mc.getTextureManager().bind(tex);
        RenderSystem.color4f(r, g, b, MathHelper.clamp(alpha, 0.0F, 1.0F));
        drawTexturedQuad(ms, cx - w * 0.5F, cy - h * 0.5F, w, h, 0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void renderTintedFull(Minecraft mc, MatrixStack ms, int width, int height,
                                         ResourceLocation tex, float r, float g, float b, float alpha) {
        if (alpha <= 0.008F) {
            return;
        }
        mc.getTextureManager().bind(tex);
        RenderSystem.color4f(r, g, b, MathHelper.clamp(alpha, 0.0F, 1.0F));
        drawTexturedQuad(ms, 0.0F, 0.0F, (float) width, (float) height, 0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawRadialGlowSquare(MatrixStack ms, float cx, float cy, float size, int argbCenter) {
        // Lightweight soft concentric squares (zero texture/alloc overhead)
        float half = size * 0.5F;
        int a0 = (argbCenter >>> 24) & 0xFF;
        int rgb = argbCenter & 0x00FFFFFF;
        if (a0 <= 1) {
            return;
        }
        AbstractGui.fill(ms, (int) (cx - half), (int) (cy - half), (int) (cx + half), (int) (cy + half),
                ((a0 / 4) << 24) | rgb);
        AbstractGui.fill(ms, (int) (cx - half * 0.72F), (int) (cy - half * 0.72F),
                (int) (cx + half * 0.72F), (int) (cy + half * 0.72F),
                ((a0 / 2) << 24) | rgb);
        AbstractGui.fill(ms, (int) (cx - half * 0.44F), (int) (cy - half * 0.44F),
                (int) (cx + half * 0.44F), (int) (cy + half * 0.44F),
                (a0 << 24) | rgb);
    }

    private static void drawTexturedQuad(MatrixStack ms, float x, float y, float w, float h,
                                         float u0, float v0, float u1, float v1) {
        Matrix4f m = ms.last().pose();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buf.vertex(m, x, y + h, 0.0F).uv(u0, v1).endVertex();
        buf.vertex(m, x + w, y + h, 0.0F).uv(u1, v1).endVertex();
        buf.vertex(m, x + w, y, 0.0F).uv(u1, v0).endVertex();
        buf.vertex(m, x, y, 0.0F).uv(u0, v0).endVertex();
        tess.end();
    }

    public static void drawGradientQuad(MatrixStack ms, int x0, int y0, int x1, int y1, int topColor, int bottomColor) {
        float ta = ((topColor >>> 24) & 0xFF) / 255.0F;
        float tr = ((topColor >>> 16) & 0xFF) / 255.0F;
        float tg = ((topColor >>> 8) & 0xFF) / 255.0F;
        float tb = (topColor & 0xFF) / 255.0F;

        float ba = ((bottomColor >>> 24) & 0xFF) / 255.0F;
        float br = ((bottomColor >>> 16) & 0xFF) / 255.0F;
        float bg = ((bottomColor >>> 8) & 0xFF) / 255.0F;
        float bb = (bottomColor & 0xFF) / 255.0F;

        Matrix4f m = ms.last().pose();
        RenderSystem.disableTexture();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buf.vertex(m, x1, y0, 0.0F).color(tr, tg, tb, ta).endVertex();
        buf.vertex(m, x0, y0, 0.0F).color(tr, tg, tb, ta).endVertex();
        buf.vertex(m, x0, y1, 0.0F).color(br, bg, bb, ba).endVertex();
        buf.vertex(m, x1, y1, 0.0F).color(br, bg, bb, ba).endVertex();
        tess.end();
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.enableTexture();
    }

    public static int applyAlpha(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int na = MathHelper.clamp(Math.round(a * factor), 0, 255);
        return (na << 24) | (argb & 0x00FFFFFF);
    }
}
