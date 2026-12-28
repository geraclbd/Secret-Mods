package com.theunseen.client.vfx;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.mixin.client.ShaderGroupAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderDefault;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.ModList;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class HorrorPostProcessor {

    private static final ResourceLocation GLITCH_SHADER =
            new ResourceLocation(TheUnseenMod.MOD_ID, "shaders/post/horror_glitch.json");

    private static final boolean EXTERNAL_SHADERS_DETECTED = detectExternalShaders();

    @Nullable
    private static ShaderGroup postChain;
    private static boolean fallbackOnly = EXTERNAL_SHADERS_DETECTED;
    private static boolean warnedFallback = false;
    private static boolean warnedUniformFailure = false;
    private static volatile boolean needsReload = false;
    private static int lastWidth = -1;
    private static int lastHeight = -1;
    private static float shaderTime = 0.0F;
    private static long lastShaderPackCheckMs = 0L;
    private static boolean cachedShaderPackActive = EXTERNAL_SHADERS_DETECTED;

    private HorrorPostProcessor() {
    }

    private static boolean detectExternalShaders() {
        try {
            ModList list = ModList.get();
            if (list == null) {
                return false;
            }
            return list.isLoaded("oculus") || list.isLoaded("iris") || list.isLoaded("optifine");
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isExternalShaderPackActive() {
        if (EXTERNAL_SHADERS_DETECTED) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (now - lastShaderPackCheckMs < 1500L) {
            return cachedShaderPackActive;
        }
        lastShaderPackCheckMs = now;
        cachedShaderPackActive = checkRuntimeShaderPackViaReflection();
        return cachedShaderPackActive;
    }

    private static boolean checkRuntimeShaderPackViaReflection() {
        String[] irisClasses = new String[]{"net.coderbot.iris.Iris", "net.irisshaders.iris.Iris"};
        for (String className : irisClasses) {
            try {
                Class<?> irisCls = Class.forName(className);
                Method getCfg = irisCls.getMethod("getIrisConfig");
                Object cfg = getCfg.invoke(null);
                if (cfg != null) {
                    Method areEnabled = cfg.getClass().getMethod("areShadersEnabled");
                    Object res = areEnabled.invoke(cfg);
                    if (Boolean.TRUE.equals(res)) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
                // Iris/Oculus not present or API differs
            }
        }
        try {
            Class<?> optifineCls = Class.forName("net.optifine.shaders.Shaders");
            Field activeField = optifineCls.getField("shaderPackLoaded");
            if (activeField.getBoolean(null)) {
                return true;
            }
        } catch (Throwable ignored) {
            // OptiFine not present
        }
        return false;
    }

    public static void onResourceReload() {
        needsReload = true;
        warnedUniformFailure = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            mc.execute(() -> {
                close();
                needsReload = false;
                if (!EXTERNAL_SHADERS_DETECTED) {
                    fallbackOnly = false;
                }
            });
        }
    }

    public static boolean isUsing2DFallback() {
        return fallbackOnly || com.theunseen.config.ModConfig.isPostShadersDisabled()
                || com.theunseen.config.ModConfig.isVisualDistortionsDisabled()
                || isExternalShaderPackActive() || postChain == null;
    }

    public static void applyPostProcessing(Minecraft mc, float partialTicks, float intensity) {
        if (mc == null) {
            return;
        }
        if (needsReload) {
            close();
            needsReload = false;
            if (!EXTERNAL_SHADERS_DETECTED) {
                fallbackOnly = false;
            }
        }
        if (com.theunseen.config.ModConfig.isPostShadersDisabled()
                || com.theunseen.config.ModConfig.isVisualDistortionsDisabled()
                || isExternalShaderPackActive()) {
            if (postChain != null) {
                close();
            }
            return;
        }
        if (intensity <= 0.03F) {
            if (postChain != null && mc.getWindow() != null) {
                int w = mc.getWindow().getWidth();
                int h = mc.getWindow().getHeight();
                if (w > 0 && h > 0 && (w != lastWidth || h != lastHeight)) {
                    try {
                        postChain.resize(w, h);
                        lastWidth = w;
                        lastHeight = h;
                    } catch (Throwable t) {
                        switchToFallback("Failed to resize horror_glitch post shader while idle", t);
                    }
                }
            }
            return;
        }
        Framebuffer mainTarget = mc.getMainRenderTarget();
        if (mainTarget == null) {
            return;
        }

        if (fallbackOnly) {
            return;
        }

        if (postChain == null) {
            try {
                postChain = new ShaderGroup(
                        mc.getTextureManager(),
                        mc.getResourceManager(),
                        mainTarget,
                        GLITCH_SHADER
                );
                lastWidth = -1;
                lastHeight = -1;
            } catch (Throwable t) {
                switchToFallback("Failed to load horror_glitch post shader", t);
                return;
            }
        }

        try {
            int w = mc.getWindow().getWidth();
            int h = mc.getWindow().getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            if (w != lastWidth || h != lastHeight) {
                postChain.resize(w, h);
                lastWidth = w;
                lastHeight = h;
            }

            boolean safeMode = com.theunseen.config.ModConfig.isPhotosensitivitySafeMode();
            float clamped = MathHelper.clamp(intensity, 0.0F, safeMode ? 0.35F : 1.0F);
            shaderTime += safeMode ? 0.008F : (0.045F + partialTicks * 0.01F);
            if (shaderTime > 1000.0F) {
                shaderTime -= 1000.0F;
            }
            updateUniforms(clamped, shaderTime);

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.disableAlphaTest();
            RenderSystem.enableTexture();
            RenderSystem.matrixMode(GL11.GL_TEXTURE);
            RenderSystem.pushMatrix();
            BufferBuilder bb = Tessellator.getInstance().getBuilder();
            if (bb.building()) {
                bb.end();
                bb.discard();
            }
            try {
                RenderSystem.loadIdentity();
                postChain.process(partialTicks);
            } finally {
                if (bb.building()) {
                    bb.end();
                    bb.discard();
                }
                RenderSystem.popMatrix();
                RenderSystem.matrixMode(GL11.GL_MODELVIEW);
                RenderSystem.enableTexture();
                mainTarget.bindWrite(true);
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
                RenderSystem.enableAlphaTest();
                RenderSystem.enableDepthTest();
                RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
        } catch (Throwable t) {
            switchToFallback("Post-processing shader error during render", t);
        }
    }

    private static void updateUniforms(float intensity, float time) {
        if (postChain == null || !(postChain instanceof ShaderGroupAccessor)) {
            return;
        }
        try {
            List<Shader> passes = ((ShaderGroupAccessor) postChain).theunseen$getPasses();
            if (passes == null) {
                return;
            }
            for (int i = 0; i < passes.size(); i++) {
                Shader pass = passes.get(i);
                if (pass == null || pass.getEffect() == null) {
                    continue;
                }
                ShaderDefault intensityUniform = pass.getEffect().safeGetUniform("Intensity");
                if (intensityUniform != null) {
                    intensityUniform.set(intensity);
                }
                ShaderDefault timeUniform = pass.getEffect().safeGetUniform("GlitchTime");
                if (timeUniform != null) {
                    timeUniform.set(time);
                }
            }
        } catch (Throwable t) {
            if (!warnedUniformFailure) {
                warnedUniformFailure = true;
                TheUnseenMod.LOGGER.warn("Failed to update horror_glitch shader uniforms; continuing safely.", t);
            }
        }
    }

    public static void render2DGlitchFallback(
            MatrixStack matrixStack,
            int width,
            int height,
            float intensity,
            long tickCount,
            float partialTicks
    ) {
        if (com.theunseen.config.ModConfig.isVisualDistortionsDisabled()) {
            return;
        }
        float strength = MathHelper.clamp(intensity, 0.0F, 1.0F);
        if (strength <= 0.04F || width <= 0 || height <= 0) {
            return;
        }

        boolean safeMode = com.theunseen.config.ModConfig.isPhotosensitivitySafeMode();
        int timeBucket = safeMode
                ? (int) (tickCount / 4L)
                : (int) (tickCount * 2L + (long) (partialTicks * 2.0F));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        matrixStack.pushPose();
        try {
            // 1. Translucent horizontal scanlines
            int lineStep = (strength > 0.55F) ? 4 : 6;
            int scanAlpha = Math.min(safeMode ? 48 : 82, (int) (strength * 56.0F));
            int scanColor = (scanAlpha << 24) | 0x0A0206;
            for (int y = (timeBucket & 3); y < height; y += lineStep) {
                AbstractGui.fill(matrixStack, 0, y, width, y + 1, scanColor);
            }

            // 2. Chromatic crimson/cyan tear strips
            int stripCount = safeMode ? Math.min(3, 1 + (int) (strength * 3.0F)) : (2 + (int) (strength * 7.0F));
            for (int i = 0; i < stripCount; i++) {
                int hHash = fastHash(timeBucket * 31 + i * 17);
                int y = Math.floorMod(hHash, Math.max(1, height - 6));
                int barH = 1 + Math.floorMod(hHash >>> 8, 2 + (int) (strength * 5.0F));
                int offset = (Math.floorMod(hHash >>> 12, 24) - 12);
                int xStart = Math.max(0, Math.floorMod(hHash >>> 4, Math.max(1, width / 2)) + offset);
                int xEnd = Math.min(width, xStart + width / 4 + Math.floorMod(hHash >>> 16, Math.max(1, width / 2)));

                int a = Math.min(safeMode ? 65 : 115, (int) ((28 + strength * 72.0F)));
                int rgb = ((i & 1) == 0) ? 0xC81424 : 0x16809A;
                AbstractGui.fill(matrixStack, xStart, y, xEnd, Math.min(height, y + barH), (a << 24) | rgb);
            }

            // 3. Brief dark-crimson static flash on strong bursts (disabled in Photosensitivity Safe Mode)
            if (!safeMode && strength > 0.55F && (fastHash(timeBucket * 13) & 3) == 0) {
                int flashAlpha = Math.min(68, (int) ((strength - 0.50F) * 115.0F));
                AbstractGui.fill(matrixStack, 0, 0, width, height, (flashAlpha << 24) | 0x3A040A);
            }
        } finally {
            matrixStack.popPose();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    private static int fastHash(int x) {
        x ^= (x << 13);
        x ^= (x >>> 17);
        x ^= (x << 5);
        return x;
    }

    private static void switchToFallback(String reason, Throwable t) {
        close();
        fallbackOnly = true;
        if (!warnedFallback) {
            warnedFallback = true;
            TheUnseenMod.LOGGER.warn("{} — switching to safe 2D glitch fallback (Oculus/Sodium safe).", reason, t);
        }
    }

    public static void close() {
        if (postChain != null) {
            try {
                postChain.close();
            } catch (Throwable ignored) {
            }
            postChain = null;
        }
        lastWidth = -1;
        lastHeight = -1;
    }
}
