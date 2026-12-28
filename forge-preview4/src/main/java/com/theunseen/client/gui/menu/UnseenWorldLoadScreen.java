package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.chunk.listener.TrackingChunkStatusListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

/**
 * Atmospheric horror world-loading screen preserving the live chunk radar.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenWorldLoadScreen extends WorldLoadProgressScreen {

    private static final String[] TIP_KEYS = {
            "gui.theunseen.loading.tip.1",
            "gui.theunseen.loading.tip.2",
            "gui.theunseen.loading.tip.3",
            "gui.theunseen.loading.tip.4",
            "gui.theunseen.loading.tip.5",
            "gui.theunseen.loading.tip.6",
            "gui.theunseen.loading.tip.7",
            "gui.theunseen.loading.tip.8"
    };
    private static final ITextComponent[] TIP_COMPONENTS = new ITextComponent[TIP_KEYS.length];
    private static final ITextComponent[] PCT_LABELS = new ITextComponent[101];
    private static final Random RNG = new Random();

    static {
        for (int i = 0; i < TIP_KEYS.length; i++) {
            TIP_COMPONENTS[i] = new TranslationTextComponent(TIP_KEYS[i]);
        }
        for (int i = 0; i <= 100; i++) {
            PCT_LABELS[i] = new StringTextComponent(i + "%");
        }
    }

    private final TrackingChunkStatusListener listener;
    private ITextComponent cachedTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedTip = StringTextComponent.EMPTY;
    private int tipIndex = 0;
    private long nextTipMs = 0L;
    private int lastShownPct = -1;
    private ITextComponent cachedPct = PCT_LABELS[0];

    public UnseenWorldLoadScreen(TrackingChunkStatusListener listener) {
        super(listener);
        this.listener = listener;
        this.tipIndex = RNG.nextInt(TIP_KEYS.length);
        this.cachedTitle = new TranslationTextComponent("gui.theunseen.loading.title")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
        this.cachedTip = TIP_COMPONENTS[this.tipIndex];
        this.nextTipMs = System.currentTimeMillis() + 4500L;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        // Do NOT call super.render() — avoids vanilla dirt background.
        MenuBackdropRenderer.renderSubScreenBackdrop(this.minecraft, ms, this.width, this.height, mouseX, mouseY, 0.56F);

        long now = System.currentTimeMillis();
        if (now >= this.nextTipMs) {
            this.tipIndex = (this.tipIndex + 1) % TIP_COMPONENTS.length;
            this.cachedTip = TIP_COMPONENTS[this.tipIndex];
            this.nextTipMs = now + 4500L;
        }

        int pct = MathHelper.clamp(this.listener.getProgress(), 0, 100);
        if (pct != this.lastShownPct) {
            this.lastShownPct = pct;
            this.cachedPct = PCT_LABELS[pct];
        }

        int cx = this.width / 2;
        int cy = this.height / 2;

        // Top crimson title
        AbstractGui.drawCenteredString(ms, this.font, this.cachedTitle, cx, Math.max(16, cy - 78), 0xFFFFFF);

        // Subtle framed chunk radar (clamped cleanly for compact windows)
        int frameSize = 86;
        int radarCenterY = Math.max(frameSize / 2 + 28, Math.min(cy - 4, this.height - frameSize / 2 - 46));
        int fx0 = cx - frameSize / 2;
        int fy0 = radarCenterY - frameSize / 2;
        AbstractGui.fill(ms, fx0 - 2, fy0 - 2, fx0 + frameSize + 2, fy0 + frameSize + 2, 0xCC12080E);
        AbstractGui.fill(ms, fx0 - 2, fy0 - 2, fx0 + frameSize + 2, fy0 - 1, 0xAA8E1E2C);
        AbstractGui.fill(ms, fx0 - 2, fy0 + frameSize + 1, fx0 + frameSize + 2, fy0 + frameSize + 2, 0xAA8E1E2C);
        AbstractGui.fill(ms, fx0 - 2, fy0 - 1, fx0 - 1, fy0 + frameSize + 1, 0xAA8E1E2C);
        AbstractGui.fill(ms, fx0 + frameSize + 1, fy0 - 1, fx0 + frameSize + 2, fy0 + frameSize + 1, 0xAA8E1E2C);
        WorldLoadProgressScreen.renderChunks(ms, this.listener, cx, radarCenterY, 2, 0);

        // Sleek progress bar
        int barW = Math.min(240, Math.max(140, this.width - 60));
        int barX = cx - barW / 2;
        int barY = fy0 + frameSize + 14;
        int fillW = Math.round((barW - 2) * (pct / 100.0F));
        AbstractGui.fill(ms, barX, barY, barX + barW, barY + 6, 0xCC140C10);
        AbstractGui.fill(ms, barX, barY, barX + barW, barY + 1, 0x995B2430);
        AbstractGui.fill(ms, barX, barY + 5, barX + barW, barY + 6, 0x995B2430);
        if (fillW > 0) {
            AbstractGui.fill(ms, barX + 1, barY + 1, barX + 1 + fillW, barY + 5, 0xFFD02636);
        }

        AbstractGui.drawCenteredString(ms, this.font, this.cachedPct, cx, barY + 11, 0xFFE6D4D8);

        // Rotating atmospheric lore tip at bottom
        if (this.height >= 180) {
            AbstractGui.drawCenteredString(ms, this.font, this.cachedTip, cx, this.height - 26, 0xC8A89AA2);
        }
    }
}
