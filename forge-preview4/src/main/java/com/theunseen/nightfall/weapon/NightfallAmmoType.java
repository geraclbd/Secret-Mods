package com.theunseen.nightfall.weapon;

import net.minecraft.util.text.TextFormatting;

/**
 * Eight fictional ammunition categories for Project Nightfall.
 * Zero real-world chemistry or recipes — purely game-balanced Minecraft combat types.
 */
public enum NightfallAmmoType {
    STANDARD("standard", "ammo_standard", 1.0F, TextFormatting.GRAY),
    ARMOR_PIERCING("armor_piercing", "ammo_armor_piercing", 1.15F, TextFormatting.GOLD),
    ULTRAVIOLET("ultraviolet", "ammo_ultraviolet", 0.95F, TextFormatting.AQUA),
    SILVER("silver", "ammo_silver", 1.05F, TextFormatting.WHITE),
    ENERGY("energy", "ammo_energy", 1.10F, TextFormatting.BLUE),
    EMP("emp", "ammo_emp", 0.85F, TextFormatting.YELLOW),
    ANTI_PARANORMAL("anti_paranormal", "ammo_anti_paranormal", 1.25F, TextFormatting.LIGHT_PURPLE),
    VOID_ENERGY("void_energy", "ammo_void_energy", 1.35F, TextFormatting.DARK_PURPLE);

    public final String id;
    public final String itemId;
    public final float baseDamageMultiplier;
    public final TextFormatting color;

    NightfallAmmoType(String id, String itemId, float baseDamageMultiplier, TextFormatting color) {
        this.id = id;
        this.itemId = itemId;
        this.baseDamageMultiplier = baseDamageMultiplier;
        this.color = color;
    }

    public static NightfallAmmoType fromId(String id) {
        if (id != null) {
            for (NightfallAmmoType t : values()) {
                if (t.id.equals(id)) {
                    return t;
                }
            }
        }
        return STANDARD;
    }

    public static NightfallAmmoType fromOrdinal(int ord) {
        NightfallAmmoType[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : STANDARD;
    }
}
