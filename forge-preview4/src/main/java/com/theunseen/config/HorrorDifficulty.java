package com.theunseen.config;

import java.util.Locale;

/**
 * Four behavioral horror difficulty modes (changes AI behavior, patience,
 * hearing radius, synergy chance, secret events, and cooldowns — not just HP/damage).
 * Preserves backward compatibility with legacy preset names (MILD -> ATMOSPHERIC, STANDARD -> NORMAL).
 */
public enum HorrorDifficulty {
    ATMOSPHERIC(
            "ATMOSPHERIC",
            "gui.theunseen.config.preset.atmospheric",
            1.65F, // observationPatienceMultiplier (longer watching before acting)
            0.70F, // hearingRadiusMultiplier
            0.55F, // stalkingAggression
            0.50F, // synergyChanceMultiplier
            0.75F, // secretEventChanceMultiplier
            1.35F  // eventCooldownMultiplier (slower pacing)
    ),
    NORMAL(
            "NORMAL",
            "gui.theunseen.config.preset.normal",
            1.00F,
            1.00F,
            1.00F,
            1.00F,
            1.00F,
            1.00F
    ),
    NIGHTMARE(
            "NIGHTMARE",
            "gui.theunseen.config.preset.nightmare",
            0.70F,
            1.35F,
            1.45F,
            1.55F,
            1.25F,
            0.72F
    ),
    UNSEEN(
            "UNSEEN",
            "gui.theunseen.config.preset.unseen",
            0.52F,
            1.60F,
            1.80F,
            2.00F,
            1.85F,
            0.58F
    );

    public final String id;
    public final String langKey;
    public final float observationPatienceMultiplier;
    public final float hearingRadiusMultiplier;
    public final float stalkingAggression;
    public final float synergyChanceMultiplier;
    public final float secretEventChanceMultiplier;
    public final float eventCooldownMultiplier;

    HorrorDifficulty(String id,
                     String langKey,
                     float observationPatienceMultiplier,
                     float hearingRadiusMultiplier,
                     float stalkingAggression,
                     float synergyChanceMultiplier,
                     float secretEventChanceMultiplier,
                     float eventCooldownMultiplier) {
        this.id = id;
        this.langKey = langKey;
        this.observationPatienceMultiplier = observationPatienceMultiplier;
        this.hearingRadiusMultiplier = hearingRadiusMultiplier;
        this.stalkingAggression = stalkingAggression;
        this.synergyChanceMultiplier = synergyChanceMultiplier;
        this.secretEventChanceMultiplier = secretEventChanceMultiplier;
        this.eventCooldownMultiplier = eventCooldownMultiplier;
    }

    public static HorrorDifficulty fromConfig(String raw) {
        if (raw == null || raw.isEmpty()) {
            return NORMAL;
        }
        String norm = raw.trim().toUpperCase(Locale.ROOT);
        if ("ATMOSPHERIC".equals(norm) || "MILD".equals(norm)) {
            return ATMOSPHERIC;
        }
        if ("NIGHTMARE".equals(norm)) {
            return NIGHTMARE;
        }
        if ("UNSEEN".equals(norm)) {
            return UNSEEN;
        }
        return NORMAL;
    }

    public static HorrorDifficulty current() {
        return fromConfig(ModConfig.getHorrorDifficultyPreset());
    }

    public HorrorDifficulty next() {
        HorrorDifficulty[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
