package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

/**
 * Custom obsidian & hairline crimson button for The Unseen: 20 Days UI.
 * Smooth hover interpolation, left crimson accent bar, subtle +3px text slide,
 * optional compact subtitle (e.g. world name on Continue), and zero render allocations.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenMenuButton extends Button {

    public enum StyleVariant {
        PRIMARY,
        NORMAL,
        DANGER,
        COMPACT
    }

    private final StyleVariant variant;
    @Nullable
    private final String subtitle;
    private float hoverAnim = 0.0F;
    private boolean wasHovered = false;
    private long lastDrawMs = 0L;

    public UnseenMenuButton(int x, int y, int width, int height, ITextComponent title, IPressable onPress) {
        this(x, y, width, height, title, null, StyleVariant.NORMAL, onPress);
    }

    public UnseenMenuButton(int x, int y, int width, int height, ITextComponent title,
                            StyleVariant variant, IPressable onPress) {
        this(x, y, width, height, title, null, variant, onPress);
    }

    public UnseenMenuButton(int x, int y, int width, int height, ITextComponent title,
                            @Nullable String subtitle, StyleVariant variant, IPressable onPress) {
        super(x, y, width, height, title, onPress);
        this.variant = variant;
        this.subtitle = subtitle;
    }

    @Override
    public void playDownSound(SoundHandler handler) {
        MenuAudioController.playClickSound(Minecraft.getInstance());
    }

    @Override
    public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        FontRenderer font = mc.font;

        long now = System.currentTimeMillis();
        float dt = (lastDrawMs == 0L) ? 0.016F : MathHelper.clamp((now - lastDrawMs) / 1000.0F, 0.001F, 0.1F);
        lastDrawMs = now;

        boolean highlighted = this.active && (this.isHovered || this.isFocused());
        if (highlighted && !this.wasHovered) {
            MenuAudioController.playHoverSound(mc);
        }
        this.wasHovered = highlighted;

        float target = highlighted ? 1.0F : 0.0F;
        this.hoverAnim += (target - this.hoverAnim) * MathHelper.clamp(dt * 14.0F, 0.0F, 1.0F);

        int x0 = this.x;
        int y0 = this.y;
        int x1 = x0 + this.width;
        int y1 = y0 + this.height;

        // Backing fill (obsidian translucent deepening on hover)
        int bgAlpha = !this.active ? 0x62 : (0x92 + (int) (0x46 * this.hoverAnim));
        int bgRgb;
        if (!this.active) {
            bgRgb = 0x0C0A0E;
        } else if (this.variant == StyleVariant.PRIMARY) {
            bgRgb = lerpRgb(0x16090C, 0x310E14, this.hoverAnim);
        } else if (this.variant == StyleVariant.DANGER) {
            bgRgb = lerpRgb(0x140809, 0x3A0C12, this.hoverAnim);
        } else {
            bgRgb = lerpRgb(0x0B0910, 0x1A1118, this.hoverAnim);
        }

        // Border hairline color
        int borderAlpha = !this.active ? 0x44 : (0x78 + (int) (0x77 * this.hoverAnim));
        int borderRgb;
        if (!this.active) {
            borderRgb = 0x423A42;
        } else if (this.variant == StyleVariant.PRIMARY || this.variant == StyleVariant.DANGER) {
            borderRgb = lerpRgb(0x8E1E2C, 0xE23D48, this.hoverAnim);
        } else {
            borderRgb = lerpRgb(0x4E3440, 0xC63544, this.hoverAnim);
        }

        int accentRgb = (this.variant == StyleVariant.DANGER) ? 0xFF3E4A : 0xD92B3B;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Background panel
        AbstractGui.fill(ms, x0, y0, x1, y1, (bgAlpha << 24) | bgRgb);

        // Top, bottom, left, right hairline border (1px)
        int bCol = (borderAlpha << 24) | borderRgb;
        AbstractGui.fill(ms, x0, y0, x1, y0 + 1, bCol);
        AbstractGui.fill(ms, x0, y1 - 1, x1, y1, bCol);
        AbstractGui.fill(ms, x0, y0 + 1, x0 + 1, y1 - 1, bCol);
        AbstractGui.fill(ms, x1 - 1, y0 + 1, x1, y1 - 1, bCol);

        // Subtle left accent bar expanding on hover
        if (this.active) {
            int barW = (this.variant == StyleVariant.PRIMARY) ? 3 : (1 + Math.round(2.0F * this.hoverAnim));
            int barAlpha = MathHelper.clamp(0x60 + (int) (0x9F * this.hoverAnim), 0, 255);
            AbstractGui.fill(ms, x0, y0, x0 + barW, y1, (barAlpha << 24) | accentRgb);
            // Tiny bottom ember sweep on hover
            if (this.hoverAnim > 0.05F) {
                int sweepW = Math.round((this.width - barW) * this.hoverAnim);
                int sweepA = Math.round(0xA0 * this.hoverAnim);
                AbstractGui.fill(ms, x0 + barW, y1 - 1, x0 + barW + sweepW, y1, (sweepA << 24) | accentRgb);
            }
        }

        // Typography with smooth +3px right slide for left-aligned main buttons
        int textColor;
        if (!this.active) {
            textColor = 0xFF6B656D;
        } else if (this.variant == StyleVariant.PRIMARY) {
            textColor = lerpRgb(0xF5E7DC, 0xFFFFFF, this.hoverAnim) | 0xFF000000;
        } else if (this.variant == StyleVariant.DANGER) {
            textColor = lerpRgb(0xD8A8AC, 0xFF6B73, this.hoverAnim) | 0xFF000000;
        } else {
            textColor = lerpRgb(0xCFC6CA, 0xFFF5F2, this.hoverAnim) | 0xFF000000;
        }

        boolean centered = (this.variant == StyleVariant.COMPACT);
        if (centered) {
            ITextComponent msg = this.getMessage();
            int textW = font.width(msg);
            int availW = Math.max(12, this.width - 10);
            if (textW > availW && textW > 0) {
                float textScale = Math.min(1.0F, availW / (float) textW);
                ms.pushPose();
                try {
                    ms.translate(x0 + this.width * 0.5F, y0 + this.height * 0.5F, 0.0F);
                    ms.scale(textScale, textScale, 1.0F);
                    AbstractGui.drawCenteredString(ms, font, msg, 0, -4, textColor);
                } finally {
                    ms.popPose();
                }
            } else {
                AbstractGui.drawCenteredString(ms, font, msg,
                        x0 + this.width / 2, y0 + (this.height - 8) / 2, textColor);
            }
        } else {
            int slideX = Math.round(this.hoverAnim * 3.0F);
            int textX = x0 + 11 + slideX;
            ITextComponent msg = this.getMessage();
            int textW = font.width(msg);
            int availW = Math.max(16, this.width - 18 - slideX);
            if (this.subtitle != null && !this.subtitle.isEmpty() && this.height >= 26) {
                if (textW > availW && textW > 0) {
                    float textScale = Math.min(1.0F, availW / (float) textW);
                    ms.pushPose();
                    try {
                        ms.translate(textX, y0 + 5, 0.0F);
                        ms.scale(textScale, textScale, 1.0F);
                        font.drawShadow(ms, msg, 0, 0, textColor);
                    } finally {
                        ms.popPose();
                    }
                } else {
                    font.drawShadow(ms, msg, textX, y0 + 5, textColor);
                }
                int subColor = this.active ? (0xFF9C8E94) : 0xFF5D565C;
                int subW = font.width(this.subtitle);
                if (subW > availW && subW > 0) {
                    float subScale = Math.min(1.0F, availW / (float) subW);
                    ms.pushPose();
                    try {
                        ms.translate(textX, y0 + 16, 0.0F);
                        ms.scale(subScale, subScale, 1.0F);
                        font.drawShadow(ms, this.subtitle, 0, 0, subColor);
                    } finally {
                        ms.popPose();
                    }
                } else {
                    font.drawShadow(ms, this.subtitle, textX, y0 + 16, subColor);
                }
            } else {
                if (textW > availW && textW > 0) {
                    float textScale = Math.min(1.0F, availW / (float) textW);
                    ms.pushPose();
                    try {
                        ms.translate(textX, y0 + this.height * 0.5F, 0.0F);
                        ms.scale(textScale, textScale, 1.0F);
                        font.drawShadow(ms, msg, 0, -4, textColor);
                    } finally {
                        ms.popPose();
                    }
                } else {
                    font.drawShadow(ms, msg, textX, y0 + (this.height - 8) / 2, textColor);
                }
            }
        }
    }

    private static int lerpRgb(int c0, int c1, float t) {
        int r0 = (c0 >> 16) & 0xFF;
        int g0 = (c0 >> 8) & 0xFF;
        int b0 = c0 & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int r = Math.round(r0 + (r1 - r0) * t);
        int g = Math.round(g0 + (g1 - g0) * t);
        int b = Math.round(b0 + (b1 - b0) * t);
        return (r << 16) | (g << 8) | b;
    }
}
