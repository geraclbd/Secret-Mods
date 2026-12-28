package com.theunseen.nightfall.grenade;

public enum NightfallGrenadeType {
    FRAG("frag", "grenade_frag", 45, 5.5F),
    FLASHBANG("flashbang", "grenade_flashbang", 35, 9.0F),
    SMOKE("smoke", "grenade_smoke", 30, 6.5F),
    UV("uv", "grenade_uv", 38, 7.5F),
    EMP("emp", "grenade_emp", 36, 8.5F),
    STASIS("stasis", "grenade_stasis", 38, 7.0F),
    VOID("void", "grenade_void", 42, 7.5F);

    public final String id;
    public final String itemId;
    public final int fuseTicks;
    public final float radius;

    NightfallGrenadeType(String id, String itemId, int fuseTicks, float radius) {
        this.id = id;
        this.itemId = itemId;
        this.fuseTicks = fuseTicks;
        this.radius = radius;
    }

    public static NightfallGrenadeType fromOrdinal(int ord) {
        NightfallGrenadeType[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : FRAG;
    }
}
