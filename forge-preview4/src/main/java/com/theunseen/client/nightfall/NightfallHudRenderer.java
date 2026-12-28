package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.config.ModConfig;
import com.theunseen.nightfall.armor.NightfallArmorItem;
import com.theunseen.nightfall.weapon.NightfallAmmoItem;
import com.theunseen.nightfall.weapon.NightfallAmmoType;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tactical HUD 2.0 & Customizable Dynamic Crosshair for Project NIGHTFALL.
 * Steady-state rendering caches all formatted Strings so 0 Strings are allocated per frame.
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallHudRenderer {

    private static final StringBuilder SB = new StringBuilder(64);
    private static final String[] AMMO_KEYS;
    private static final String[] WEAPON_KEYS;

    static {
        NightfallAmmoType[] types = NightfallAmmoType.values();
        AMMO_KEYS = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            AMMO_KEYS[i] = "item.theunseen." + types[i].itemId;
        }
        NightfallWeaponSpec[] specs = NightfallWeaponSpec.values();
        WEAPON_KEYS = new String[specs.length];
        for (int i = 0; i < specs.length; i++) {
            WEAPON_KEYS[i] = "item.theunseen." + specs[i].id;
        }
    }

    private static int lastAmmo = -1, lastCap = -1, lastReserve = -1;
    private static String lastAmmoStr = "";
    private static String lastReserveStr = "";

    private static int lastCondPct = -1;
    private static String lastCondStr = "";

    private static int lastExoPct = -1;
    private static String lastExoStr = "";

    private static int reserveScanTick = 0;
    private static int cachedReserve = 0;
    private static int cachedAmmoOrd = -1;

    private NightfallHudRenderer() {
    }

    public static void render(Minecraft mc, MatrixStack ms, int width, int height, float partialTicks) {
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        // Thermal visor phosphor overlay
        if (NightfallClientState.thermalActive && ModConfig.isNightfallVfxEnabled()) {
            AbstractGui.fill(ms, 0, 0, width, height, 0x241A3E4A);
            AbstractGui.fill(ms, 0, 0, width, 2, 0x8842E5FF);
            AbstractGui.fill(ms, 0, height - 2, width, height, 0x8842E5FF);
        }

        FontRenderer font = mc.font;

        // MK-IV Exo Energy indicator
        ItemStack chest = mc.player.getItemBySlot(EquipmentSlotType.CHEST);
        if (!chest.isEmpty() && chest.getItem() instanceof NightfallArmorItem
                && ((NightfallArmorItem) chest.getItem()).tier == 4) {
            int energy = chest.hasTag() ? chest.getTag().getInt("ExoEnergy") : 0;
            int exoPct = energy / 10;
            if (exoPct != lastExoPct) {
                lastExoPct = exoPct;
                SB.setLength(0);
                SB.append("EXO ").append(exoPct).append('%');
                lastExoStr = SB.toString();
            }
            int ex = 10, ey = height - 28;
            AbstractGui.fill(ms, ex - 2, ey - 2, ex + 84, ey + 14, 0xAA0C131B);
            AbstractGui.fill(ms, ex, ey + 7, ex + 80, ey + 11, 0xFF1F2B38);
            int fillW = Math.min(80, Math.round(energy * 80.0F / 1000.0F));
            AbstractGui.fill(ms, ex, ey + 7, ex + fillW, ey + 11, 0xFF39D8FF);
            font.drawShadow(ms, lastExoStr, ex, ey - 1, 0xFF8BEFFF);
        }

        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        NightfallWeaponItem item = (NightfallWeaponItem) held.getItem();
        NightfallWeaponSpec spec = item.spec;
        NightfallAmmoType at = NightfallWeaponItem.getAmmoType(held, spec);
        NightfallAttachment optic = NightfallWeaponItem.getAttachment(held, NightfallAttachment.Slot.OPTIC);

        // Sniper Scope ADS reticle overlay
        float ads = NightfallClientState.adsProgress;
        boolean hasBuiltInScope = (spec == NightfallWeaponSpec.NF308_SENTINEL);
        if (ads > 0.65F && (optic == NightfallAttachment.SCOPE || hasBuiltInScope)) {
            renderScopeOverlay(ms, width, height);
        } else {
            renderCrosshair(ms, width, height, ads);
        }

        // Hitmarker X (white normal / crimson weakness hit)
        if (NightfallClientState.hitmarkerTicks > 0) {
            int cx = width / 2, cy = height / 2;
            int col = NightfallClientState.hitmarkerWeak ? 0xFFFF3648 : 0xF0FFFFFF;
            for (int d = 4; d <= 8; d++) {
                AbstractGui.fill(ms, cx - d, cy - d, cx - d + 1, cy - d + 1, col);
                AbstractGui.fill(ms, cx + d, cy - d, cx + d + 1, cy - d + 1, col);
                AbstractGui.fill(ms, cx - d, cy + d, cx - d + 1, cy + d + 1, col);
                AbstractGui.fill(ms, cx + d, cy + d, cx + d + 1, cy + d + 1, col);
            }
        }

        // Scan inventory ammo reserve periodically (every 8 ticks or ammo type switch)
        if (mc.player.tickCount >= reserveScanTick || cachedAmmoOrd != at.ordinal()) {
            reserveScanTick = mc.player.tickCount + 8;
            cachedAmmoOrd = at.ordinal();
            int total = 0;
            for (int i = 0; i < mc.player.inventory.getContainerSize(); i++) {
                ItemStack s = mc.player.inventory.getItem(i);
                if (!s.isEmpty() && s.getItem() instanceof NightfallAmmoItem
                        && ((NightfallAmmoItem) s.getItem()).ammoType == at) {
                    total += s.getCount();
                }
            }
            cachedReserve = total;
        }

        int ammo = NightfallWeaponItem.getAmmo(held);
        int cap = NightfallWeaponItem.getEffectiveMagCapacity(held, spec);
        boolean auto = NightfallWeaponItem.isAutoMode(held, spec);
        float heat = NightfallWeaponItem.getHeat(held);
        boolean jammed = NightfallWeaponItem.isJammed(held);
        int condPct = Math.max(0, Math.round((held.getMaxDamage() - held.getDamageValue()) * 100.0F / Math.max(1, held.getMaxDamage())));

        if (ammo != lastAmmo || cap != lastCap) {
            lastAmmo = ammo;
            lastCap = cap;
            SB.setLength(0);
            SB.append(ammo).append(" / ").append(cap);
            lastAmmoStr = SB.toString();
        }
        if (cachedReserve != lastReserve) {
            lastReserve = cachedReserve;
            SB.setLength(0);
            SB.append('+').append(cachedReserve);
            lastReserveStr = SB.toString();
        }
        if (condPct != lastCondPct) {
            lastCondPct = condPct;
            SB.setLength(0);
            SB.append(condPct).append('%');
            lastCondStr = SB.toString();
        }

        // Bottom-right NIGHTFALL tactical panel (compact & crisp, high contrast badges)
        int panelW = 148;
        int panelH = 48;
        int x = width - panelW - 6;
        int y = height - panelH - 6;

        AbstractGui.fill(ms, x, y, x + panelW, y + panelH, 0xD80A1016);
        AbstractGui.fill(ms, x, y, x + panelW, y + 1, 0xFF2B4154);
        AbstractGui.fill(ms, x, y + panelH - 1, x + panelW, y + panelH, 0xFF2B4154);
        AbstractGui.fill(ms, x, y, x + 2, y + panelH, jammed ? 0xFFFF3030 : (NightfallClientState.reloading ? 0xFFFFBE3B : 0xFF39A8D8));

        // Row 1: Weapon name + crisp dark-slate fire mode badge
        font.drawShadow(ms, I18n.get(WEAPON_KEYS[spec.ordinal()]), x + 6, y + 4, 0xFFE6F3FF);
        String modeLabel = auto ? "AUTO" : "SEMI";
        int mw = font.width(modeLabel);
        int badgeX = x + panelW - mw - 9;
        AbstractGui.fill(ms, badgeX, y + 3, x + panelW - 4, y + 13, 0xEE0F1E2B);
        AbstractGui.fill(ms, badgeX, y + 3, badgeX + 1, y + 13, auto ? 0xFFFFC845 : 0xFF39C8F5);
        font.drawShadow(ms, modeLabel, badgeX + 3, y + 4, auto ? 0xFFFFD666 : 0xFF7CE8FF);

        // Row 2: Large ammo / cap + reserve + condition %
        font.drawShadow(ms, lastAmmoStr, x + 6, y + 14, ammo == 0 ? 0xFFFF4A4A : 0xFFFFFFFF);
        int aw = font.width(lastAmmoStr);
        font.drawShadow(ms, lastReserveStr, x + 10 + aw, y + 14, 0xFF91A9C2);
        font.drawShadow(ms, lastCondStr, x + panelW - font.width(lastCondStr) - 5, y + 14, condPct < 25 ? 0xFFFF6666 : 0xFF9FB3C8);

        // Row 3: Ammo type name + installed attachment badges
        font.drawShadow(ms, I18n.get(AMMO_KEYS[at.ordinal()]), x + 6, y + 24, 0xFF7EC8E3);
        int bx = x + panelW - 5;
        bx = drawAttBadge(ms, font, bx, y + 24, "COR", NightfallWeaponItem.getAttachment(held, NightfallAttachment.Slot.CORE) != null);
        bx = drawAttBadge(ms, font, bx, y + 24, "MAG", NightfallWeaponItem.getAttachment(held, NightfallAttachment.Slot.MAGAZINE) != null);
        bx = drawAttBadge(ms, font, bx, y + 24, "BRL", NightfallWeaponItem.getAttachment(held, NightfallAttachment.Slot.BARREL) != null);
        drawAttBadge(ms, font, bx, y + 24, "OPT", optic != null);

        // Row 4: Heat bar + reload progress / jam warning
        int barX = x + 6, barY = y + 35, barW = panelW - 12;
        AbstractGui.fill(ms, barX, barY, barX + barW, barY + 3, 0xFF1F2832);
        int heatW = Math.min(barW, Math.round(heat * barW / 100.0F));
        int heatColor = (heat >= 80.0F) ? 0xFFFF3838 : (heat >= 50.0F ? 0xFFFF9F1C : 0xFF3CC4E8);
        AbstractGui.fill(ms, barX, barY, barX + heatW, barY + 3, heatColor);

        if (NightfallClientState.reloading) {
            float prog = NightfallClientState.getReloadProgress(partialTicks);
            AbstractGui.fill(ms, barX, barY + 5, barX + barW, barY + 9, 0xFF232C36);
            AbstractGui.fill(ms, barX, barY + 5, barX + Math.round(prog * barW), barY + 9, 0xFFFFBE3B);
            font.drawShadow(ms, I18n.get("hud.theunseen.reloading"), barX, barY + 4, 0xFFFFE599);
            // Compact center reload bar right under crosshair
            int cw = 46, cx = width / 2 - cw / 2, cy = height / 2 + 16;
            AbstractGui.fill(ms, cx, cy, cx + cw, cy + 3, 0x990C1117);
            AbstractGui.fill(ms, cx, cy, cx + Math.round(prog * cw), cy + 3, 0xFFFFBE3B);
        } else if (jammed) {
            font.drawShadow(ms, I18n.get("hud.theunseen.jam_hint"), barX, barY + 4, 0xFFFF4A4A);
        } else {
            // Durability thin line
            AbstractGui.fill(ms, barX, barY + 6, barX + barW, barY + 8, 0xFF1B232B);
            AbstractGui.fill(ms, barX, barY + 6, barX + Math.round(condPct * barW / 100.0F), barY + 8, condPct < 25 ? 0xFFFF5555 : 0xFF56D4A0);
        }
    }

    private static int drawAttBadge(MatrixStack ms, FontRenderer font, int rightX, int y, String tag, boolean active) {
        if (!active) {
            return rightX;
        }
        int w = font.width(tag);
        int left = rightX - w - 3;
        AbstractGui.fill(ms, left, y - 1, rightX, y + 8, 0x6639A8D8);
        font.drawShadow(ms, tag, left + 1, y, 0xFFEAF7FF);
        return left - 2;
    }

    private static void renderCrosshair(MatrixStack ms, int width, int height, float ads) {
        String style = ModConfig.getNightfallCrosshairStyle();
        int cx = width / 2, cy = height / 2;
        int col = (ads > 0.35F) ? 0xEE7CEEFF : 0xD8E8F4FA;

        if ("DOT".equals(style)) {
            AbstractGui.fill(ms, cx - 1, cy - 1, cx + 1, cy + 1, col);
            return;
        }
        if ("MINIMAL".equals(style)) {
            AbstractGui.fill(ms, cx - 5, cy, cx - 2, cy + 1, col);
            AbstractGui.fill(ms, cx + 3, cy, cx + 6, cy + 1, col);
            return;
        }
        int gap = "DYNAMIC".equals(style)
                ? Math.max(2, Math.round(6.0F - ads * 3.5F + NightfallClientState.spreadBloom * 7.0F))
                : 3;
        int len = "TACTICAL".equals(style) ? 6 : 5;
        AbstractGui.fill(ms, cx - gap - len, cy, cx - gap, cy + 1, col);
        AbstractGui.fill(ms, cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col);
        AbstractGui.fill(ms, cx, cy - gap - len, cx + 1, cy - gap, col);
        AbstractGui.fill(ms, cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col);
        if ("TACTICAL".equals(style) || ads > 0.35F) {
            AbstractGui.fill(ms, cx, cy, cx + 1, cy + 1, 0xFFFF4A4A);
        }
    }

    private static void renderScopeOverlay(MatrixStack ms, int width, int height) {
        int cx = width / 2, cy = height / 2;
        int r = Math.min(width, height) / 2 - 12;
        int black = 0xEA040608;
        AbstractGui.fill(ms, 0, 0, width, cy - r, black);
        AbstractGui.fill(ms, 0, cy + r, width, height, black);
        AbstractGui.fill(ms, 0, cy - r, cx - r, cy + r, black);
        AbstractGui.fill(ms, cx + r, cy - r, width, cy + r, black);
        // Thin reticle hairlines + mil-dots
        AbstractGui.fill(ms, cx - r, cy, cx + r, cy + 1, 0xCC7CEEFF);
        AbstractGui.fill(ms, cx, cy - r, cx + 1, cy + r, 0xCC7CEEFF);
        AbstractGui.fill(ms, cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF3648);
    }
}
