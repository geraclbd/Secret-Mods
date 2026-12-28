package com.theunseen.client.vfx;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

/**
 * Клиентское вторжение в ночной экран открытого контейнера (сундук, верстак, печь и др.):
 * - сканирует тёмные поля вокруг рамки GUI и выбирает самое просторное место;
 * - плавно проявляет пару глаз (cubic ease-out) с редким естественным морганием;
 * - плавный математический трекинг зрачками за координатами курсора (mouseX, mouseY);
 * - мгновенное растворение с глитчем и static_hit при приближении курсора ближе 45 пикселей!
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContainerStalkerRenderer {

    private static final double HOVER_VANISH_RADIUS = 45.0D;
    private static final long FADE_IN_MS = 1450L;
    private static final long VANISH_GLITCH_MS = 220L;
    private static final long NATURAL_COOLDOWN_MS = 45000L;

    private static final ResourceLocation SOUND_STATIC_HIT =
            new ResourceLocation(TheUnseenMod.MOD_ID, "static_hit");
    private static final Random RNG = new Random();

    private enum State {
        DORMANT,
        FADING_IN,
        WATCHING,
        BLINKING,
        VANISHING_GLITCH,
        DISMISSED
    }

    private static State state = State.DORMANT;
    private static boolean preferLeftMargin = true;
    private static float verticalRatio = 0.40F;
    private static long openTimeMs = 0L;
    private static long vanishStartMs = 0L;
    private static long nextBlinkAtMs = 0L;
    private static long blinkStartMs = 0L;
    private static long lastCooldownMs = 0L;
    private static float curPupilOffsetX = 0.0F;
    private static float curPupilOffsetY = 0.0F;
    private static int lastCenterX = 0;
    private static int lastCenterY = 0;

    private ContainerStalkerRenderer() {
    }

    public static void reset() {
        state = State.DORMANT;
        openTimeMs = 0L;
        vanishStartMs = 0L;
        nextBlinkAtMs = 0L;
        blinkStartMs = 0L;
        lastCooldownMs = 0L;
        curPupilOffsetX = 0.0F;
        curPupilOffsetY = 0.0F;
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        if (!(event.getGui() instanceof ContainerScreen)) {
            state = State.DORMANT;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.getCameraEntity() instanceof PlayerEntity)) {
            state = State.DORMANT;
            return;
        }
        if (!ModConfig.isCinematicSequencesEnabled()
                || mc.level.getDifficulty() == Difficulty.PEACEFUL
                || mc.player.isSpectator()) {
            state = State.DORMANT;
            return;
        }

        long now = System.currentTimeMillis();
        if (ClientHorrorState.guiStalkerForceTicks > 0) {
            ClientHorrorState.guiStalkerForceTicks = 0;
            activateSession(now);
            return;
        }

        if (now - lastCooldownMs < NATURAL_COOLDOWN_MS) {
            state = State.DORMANT;
            return;
        }

        boolean nightOrDanger = mc.level.isNight()
                || ClientHorrorState.nearbyHorrorIn32Blocks
                || ClientHorrorState.nightmareActive
                || ClientHorrorState.shouldRenderBloodMoon()
                || ClientHorrorState.shouldRenderEyeMoon();

        if (!mc.player.isCreative() && nightOrDanger && ClientHorrorState.currentDay >= 5 && RNG.nextFloat() < 0.30F) {
            lastCooldownMs = now;
            activateSession(now);
        } else {
            state = State.DORMANT;
        }
    }

    private static void activateSession(long now) {
        state = State.FADING_IN;
        preferLeftMargin = RNG.nextBoolean();
        verticalRatio = 0.30F + RNG.nextFloat() * 0.28F;
        openTimeMs = now;
        vanishStartMs = 0L;
        nextBlinkAtMs = now + 3100L + RNG.nextInt(1900);
        blinkStartMs = 0L;
        curPupilOffsetX = 0.0F;
        curPupilOffsetY = 0.0F;
    }

    @SubscribeEvent
    public static void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (state == State.DORMANT || state == State.DISMISSED || !(event.getGui() instanceof ContainerScreen)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.getCameraEntity() instanceof PlayerEntity)) {
            return;
        }

        ContainerScreen<?> screen = (ContainerScreen<?>) event.getGui();
        long now = System.currentTimeMillis();
        MatrixStack ms = event.getMatrixStack();

        if (state == State.VANISHING_GLITCH) {
            long elapsedVanish = now - vanishStartMs;
            if (elapsedVanish >= VANISH_GLITCH_MS) {
                state = State.DISMISSED;
                return;
            }
            renderVanishTearEffect(ms, lastCenterX, lastCenterY, elapsedVanish);
            return;
        }

        // Сканируем тёмные поля вокруг окна GUI и выбираем самое просторное (>= 52 px)
        int guiLeft = screen.getGuiLeft();
        int guiRight = guiLeft + screen.getXSize();
        int screenW = screen.width;
        int screenH = screen.height;
        int leftSpace = guiLeft;
        int rightSpace = screenW - guiRight;

        boolean drawOnLeft;
        if (leftSpace >= 52 && rightSpace >= 52) {
            drawOnLeft = preferLeftMargin;
        } else if (leftSpace >= 52) {
            drawOnLeft = true;
        } else if (rightSpace >= 52) {
            drawOnLeft = false;
        } else {
            return;
        }

        int baseCx = drawOnLeft ? (leftSpace / 2) : (guiRight + rightSpace / 2);
        int baseCy = Math.max(28, Math.min(screenH - 28, Math.round(screenH * verticalRatio)));
        float driftY = (float) (Math.sin((now - openTimeMs) * 0.0018D) * 1.6D);
        int cx = baseCx;
        int cy = baseCy + Math.round(driftY);
        lastCenterX = cx;
        lastCenterY = cy;

        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();

        // Мгновенное растворение с глитчем при приближении курсора ближе 45 пикселей
        double distSq = (double) (mouseX - cx) * (mouseX - cx) + (double) (mouseY - cy) * (mouseY - cy);
        if (distSq < HOVER_VANISH_RADIUS * HOVER_VANISH_RADIUS) {
            triggerVanish(mc, now);
            return;
        }

        // Плавное появление (cubic ease-out)
        long elapsed = Math.max(0L, now - openTimeMs);
        float rawFade = MathHelper.clamp((float) elapsed / (float) FADE_IN_MS, 0.0F, 1.0F);
        float easedFade = 1.0F - (float) Math.pow(1.0F - rawFade, 3.0D);
        if (rawFade >= 1.0F && state == State.FADING_IN) {
            state = State.WATCHING;
        }

        // Редкое естественное моргание (3.1–5.0 сек)
        float blinkOpen = 1.0F;
        if (state == State.WATCHING && now >= nextBlinkAtMs) {
            state = State.BLINKING;
            blinkStartMs = now;
        }
        if (state == State.BLINKING) {
            long blinkElapsed = now - blinkStartMs;
            if (blinkElapsed >= 190L) {
                state = State.WATCHING;
                nextBlinkAtMs = now + 3200L + RNG.nextInt(2100);
            } else {
                blinkOpen = Math.abs((blinkElapsed - 95.0F) / 95.0F);
            }
        }

        int eyeHalfH = Math.max(1, Math.round(5.0F * blinkOpen));
        int alpha = Math.min(240, Math.round(easedFade * 232.0F));
        if (alpha <= 6) {
            return;
        }

        // Плавный математический трекинг зрачками за (mouseX, mouseY)
        double angle = Math.atan2(mouseY - cy, mouseX - cx);
        double reach = Math.min(1.0D, Math.hypot(mouseX - cx, mouseY - cy) / 110.0D);
        float targetPx = (float) (Math.cos(angle) * 3.2D * reach);
        float targetPy = (float) (Math.sin(angle) * Math.max(1.0D, eyeHalfH - 2.0D) * reach);
        curPupilOffsetX = MathHelper.lerp(0.18F, curPupilOffsetX, targetPx);
        curPupilOffsetY = MathHelper.lerp(0.18F, curPupilOffsetY, targetPy);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        ms.pushPose();
        try {
            drawDetailedEye(ms, cx - 12, cy, eyeHalfH, alpha, Math.round(curPupilOffsetX), Math.round(curPupilOffsetY));
            drawDetailedEye(ms, cx + 12, cy, eyeHalfH, alpha, Math.round(curPupilOffsetX), Math.round(curPupilOffsetY));
        } finally {
            ms.popPose();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    private static void triggerVanish(Minecraft mc, long now) {
        state = State.VANISHING_GLITCH;
        vanishStartMs = now;
        ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.78F);
        ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, 0.42F);

        float vol = (float) (0.40D * ModConfig.getJumpscareVolume());
        if (vol > 0.01F && mc.getSoundManager() != null) {
            mc.getSoundManager().play(new SimpleSound(
                    SOUND_STATIC_HIT, SoundCategory.MASTER, vol, 1.32F,
                    false, 0, ISound.AttenuationType.NONE,
                    0.0D, 0.0D, 0.0D, true
            ));
        }
    }

    private static void drawDetailedEye(MatrixStack ms, int cx, int cy, int halfH, int alpha, int pxOff, int pyOff) {
        int socketAlpha = Math.min(220, Math.round(alpha * 0.88F));
        int socketColor = (socketAlpha << 24) | 0x050205;
        int scleraColor = (alpha << 24) | 0xEAE0E0;
        int veinColor = (Math.round(alpha * 0.55F) << 24) | 0x991622;
        int irisColor = (alpha << 24) | 0xC81020;
        int pupilColor = (alpha << 24) | 0x0E0204;
        int glintColor = (alpha << 24) | 0xFFFFFF;

        // Глубокая тень глазницы
        AbstractGui.fill(ms, cx - 9, cy - halfH - 4, cx + 9, cy + halfH + 4, socketColor);
        // Белок глаза с тонкими кровавыми прожилками
        AbstractGui.fill(ms, cx - 7, cy - halfH, cx + 7, cy + halfH, scleraColor);
        if (halfH >= 3) {
            AbstractGui.fill(ms, cx - 7, cy - 1, cx - 5, cy, veinColor);
            AbstractGui.fill(ms, cx + 5, cy, cx + 7, cy + 1, veinColor);
        }

        if (halfH >= 2) {
            int ix = cx + pxOff;
            int iy = cy + pyOff;
            // Радужка
            AbstractGui.fill(ms, ix - 2, iy - 2, ix + 3, iy + 2, irisColor);
            // Тёмный вертикальный зрачок
            AbstractGui.fill(ms, ix, iy - 2, ix + 1, iy + 2, pupilColor);
            // Блик света
            AbstractGui.fill(ms, ix - 1, iy - 1, ix, iy, glintColor);
        }
    }

    private static void renderVanishTearEffect(MatrixStack ms, int cx, int cy, long elapsedMs) {
        float fade = 1.0F - MathHelper.clamp((float) elapsedMs / (float) VANISH_GLITCH_MS, 0.0F, 1.0F);
        int a = Math.round(fade * 195.0F);
        if (a <= 4) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        ms.pushPose();
        try {
            int shift = Math.round((1.0F - fade) * 26.0F);
            AbstractGui.fill(ms, cx - 26 - shift, cy - 6, cx + 26 - shift, cy - 3, (a << 24) | 0xD8182C);
            AbstractGui.fill(ms, cx - 24 + shift, cy - 1, cx + 24 + shift, cy + 2, (a << 24) | 0x1692AC);
            AbstractGui.fill(ms, cx - 18 - shift / 2, cy + 4, cx + 18 + shift / 2, cy + 6, (a << 24) | 0xFFFFFF);
        } finally {
            ms.popPose();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }
}
