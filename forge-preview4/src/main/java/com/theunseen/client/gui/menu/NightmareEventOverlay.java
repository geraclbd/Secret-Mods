package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Dramatic 4.5-second cinematic letterbox banner for major horror milestones:
 * Day 10 Blood Moon, Day 15 Nightmare, Day 20 Void Ascension,
 * Nightmare Realm entry, Horror God Phase II / III, and Curse Cleared.
 */
@OnlyIn(Dist.CLIENT)
public final class NightmareEventOverlay {

    private static final int BANNER_DURATION_TICKS = 90; // 4.5 seconds

    private static int remainingTicks = 0;
    private static ITextComponent activeTitle = StringTextComponent.EMPTY;
    private static ITextComponent activeSubtitle = StringTextComponent.EMPTY;
    private static int activeAccentRgb = 0xD02434;

    // Edge-detection trackers
    private static int lastDaySeen = -1;
    private static boolean lastNightmare = false;
    private static boolean lastNightmareRealm = false;
    private static int lastBossPhase = 0;
    private static boolean lastCurseCleared = false;
    private static boolean primed = false;

    private NightmareEventOverlay() {
    }

    public static void reset() {
        remainingTicks = 0;
        activeTitle = StringTextComponent.EMPTY;
        activeSubtitle = StringTextComponent.EMPTY;
        lastDaySeen = -1;
        lastNightmare = false;
        lastNightmareRealm = false;
        lastBossPhase = 0;
        lastCurseCleared = false;
        primed = false;
    }

    public static void trigger(String titleKey, String subtitleKey, int accentRgb) {
        activeTitle = new TranslationTextComponent(titleKey).withStyle(TextFormatting.BOLD);
        activeSubtitle = new TranslationTextComponent(subtitleKey);
        activeAccentRgb = accentRgb & 0x00FFFFFF;
        remainingTicks = BANNER_DURATION_TICKS;
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }
        if (remainingTicks > 0) {
            remainingTicks--;
        }

        int day = ClientHorrorState.currentDay;
        boolean nm = ClientHorrorState.nightmareActive && !ClientHorrorState.curseCleared;
        boolean nr = ClientHorrorState.inNightmareRealm;
        int bp = ClientHorrorState.nearbyBossPhase;
        boolean cleared = ClientHorrorState.curseCleared;

        // Avoid firing banners on the very first sync tick after login
        if (!primed) {
            primed = true;
            lastDaySeen = day;
            lastNightmare = nm;
            lastNightmareRealm = nr;
            lastBossPhase = bp;
            lastCurseCleared = cleared;
            return;
        }

        if (cleared && !lastCurseCleared) {
            trigger("gui.theunseen.banner.cleared.title", "gui.theunseen.banner.cleared.sub", 0xE6C67A);
        } else if (nr && !lastNightmareRealm) {
            trigger("gui.theunseen.banner.nightmare_realm.title", "gui.theunseen.banner.nightmare_realm.sub", 0x9E26B0);
        } else if (bp >= 3 && lastBossPhase < 3) {
            trigger("gui.theunseen.banner.boss3.title", "gui.theunseen.banner.boss3.sub", 0xFF2838);
        } else if (bp == 2 && lastBossPhase < 2) {
            trigger("gui.theunseen.banner.boss2.title", "gui.theunseen.banner.boss2.sub", 0xD82038);
        } else if (day >= 20 && lastDaySeen < 20 && !cleared) {
            trigger("gui.theunseen.banner.day20.title", "gui.theunseen.banner.day20.sub", 0xE81E30);
        } else if ((nm && !lastNightmare) || (day >= 15 && lastDaySeen < 15 && !cleared)) {
            trigger("gui.theunseen.banner.day15.title", "gui.theunseen.banner.day15.sub", 0xC81C2E);
        } else if (day >= 10 && lastDaySeen < 10 && !cleared) {
            trigger("gui.theunseen.banner.day10.title", "gui.theunseen.banner.day10.sub", 0xB81828);
        }

        lastDaySeen = day;
        lastNightmare = nm;
        lastNightmareRealm = nr;
        lastBossPhase = bp;
        lastCurseCleared = cleared;
    }

    public static void render(Minecraft mc, MatrixStack ms, int width, int height, float partialTicks) {
        if (remainingTicks <= 0 || !ModConfig.isCustomMenusEnabled()) {
            return;
        }
        float intensity = (float) MathHelper.clamp(ModConfig.getHorrorIntensity(), 0.0D, 1.5D);
        if (intensity <= 0.05F) {
            return;
        }

        float life = 1.0F - ((remainingTicks - partialTicks) / (float) BANNER_DURATION_TICKS);
        float alpha;
        if (life < 0.16F) {
            alpha = life / 0.16F;
        } else if (life > 0.78F) {
            alpha = (1.0F - life) / 0.22F;
        } else {
            alpha = 1.0F;
        }
        alpha = MathHelper.clamp(alpha, 0.0F, 1.0F);
        if (alpha <= 0.02F) {
            return;
        }

        int barH = Math.max(12, Math.round(height * 0.085F * alpha));
        int bannerAlpha = Math.round(0xB8 * alpha);
        int lineAlpha = Math.round(0xD8 * alpha);
        int textAlpha = Math.max(8, Math.round(255.0F * alpha));

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            // Cinematic top & bottom letterbox bars
            AbstractGui.fill(ms, 0, 0, width, barH, (bannerAlpha << 24) | 0x040206);
            AbstractGui.fill(ms, 0, height - barH, width, height, (bannerAlpha << 24) | 0x040206);

            // Center title band
            int cy = Math.round(height * 0.20F);
            int bandHalf = 22;
            AbstractGui.fill(ms, 0, cy - bandHalf, width, cy + bandHalf, (Math.round(0x78 * alpha) << 24) | 0x080308);
            int lineHalfW = Math.round(Math.min(width * 0.36F, 170.0F) * MathHelper.clamp(alpha * 1.15F, 0.0F, 1.0F));
            int cx = width / 2;
            AbstractGui.fill(ms, cx - lineHalfW, cy - bandHalf, cx + lineHalfW, cy - bandHalf + 1, (lineAlpha << 24) | activeAccentRgb);
            AbstractGui.fill(ms, cx - lineHalfW, cy + bandHalf - 1, cx + lineHalfW, cy + bandHalf, (lineAlpha << 24) | activeAccentRgb);

            FontRenderer font = mc.font;
            ms.pushPose();
            try {
                float scale = (width >= 420) ? 1.55F : 1.18F;
                ms.translate(cx, cy - 13, 0.0F);
                ms.scale(scale, scale, 1.0F);
                AbstractGui.drawCenteredString(ms, font, activeTitle, 0, 0, (textAlpha << 24) | 0xF5E6EA);
            } finally {
                ms.popPose();
            }
            AbstractGui.drawCenteredString(ms, font, activeSubtitle, cx, cy + 6, (textAlpha << 24) | 0xD2B8BE);
        } finally {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }
}
