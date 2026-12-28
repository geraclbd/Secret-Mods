package com.theunseen.nightfall.weapon;

import javax.annotation.Nullable;

/**
 * Eight weapon modification modules across four attachment slots (Optic, Barrel, Magazine, Core).
 */
public enum NightfallAttachment {
    SCOPE("scope", "attach_scope", Slot.OPTIC, -0.35F, 0.0F, 0.0F, 0.0F, 0),
    REFLEX("reflex", "attach_reflex", Slot.OPTIC, -0.20F, 0.0F, 0.0F, 0.0F, 0),
    SUPPRESSOR("suppressor", "attach_suppressor", Slot.BARREL, -0.08F, -0.55F, -0.08F, 0.0F, 0),
    FLASHLIGHT("flashlight", "attach_flashlight", Slot.BARREL, 0.0F, 0.0F, 0.0F, 0.0F, 0),
    LASER("laser", "attach_laser", Slot.BARREL, -0.28F, 0.0F, 0.0F, 0.0F, 0),
    EXTENDED_MAG("extended_mag", "attach_extended_mag", Slot.MAGAZINE, 0.0F, 0.0F, 0.0F, 0.0F, 50), // +50% capacity
    ENERGY_MODULE("energy_module", "attach_energy_module", Slot.CORE, 0.0F, 0.0F, 0.18F, -0.18F, 0),
    ANTI_PARANORMAL_AMP("anti_paranormal_amp", "attach_anti_paranormal_amp", Slot.CORE, 0.0F, 0.0F, 0.25F, 0.10F, 0);

    public enum Slot {
        OPTIC("AttachOptic"),
        BARREL("AttachBarrel"),
        MAGAZINE("AttachMag"),
        CORE("AttachCore");

        public final String nbtKey;

        Slot(String nbtKey) {
            this.nbtKey = nbtKey;
        }
    }

    public final String id;
    public final String itemId;
    public final Slot slot;
    public final float spreadDelta;
    public final float noiseDelta;
    public final float damageBonus;
    public final float heatDelta;
    public final int magBonusPct;

    NightfallAttachment(String id, String itemId, Slot slot,
                        float spreadDelta, float noiseDelta, float damageBonus,
                        float heatDelta, int magBonusPct) {
        this.id = id;
        this.itemId = itemId;
        this.slot = slot;
        this.spreadDelta = spreadDelta;
        this.noiseDelta = noiseDelta;
        this.damageBonus = damageBonus;
        this.heatDelta = heatDelta;
        this.magBonusPct = magBonusPct;
    }

    @Nullable
    public static NightfallAttachment fromId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (NightfallAttachment a : values()) {
            if (a.id.equals(id)) {
                return a;
            }
        }
        return null;
    }
}
