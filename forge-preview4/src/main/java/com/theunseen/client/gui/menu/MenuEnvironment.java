package com.theunseen.client.gui.menu;

import com.theunseen.init.ModSounds;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Locale;
import java.util.Random;

/**
 * Four switchable cinematic horror menu environments for The Unseen: 20 Days.
 */
@OnlyIn(Dist.CLIENT)
public enum MenuEnvironment {
    ASHEN_WOODS(
            "gui.theunseen.menu.env.ashen_woods",
            0xFF0A0D13, 0xFF1A2029,
            0xFFC8D4E2, 0xFF8C9EB2,
            0xFFD9C6B8, 0xFFB02430
    ),
    BLOOD_MOON_RUINS(
            "gui.theunseen.menu.env.blood_moon_ruins",
            0xFF140508, 0xFF3A0D14,
            0xFFCC4A52, 0xFF991E28,
            0xFFE86A42, 0xFFD91E2E
    ),
    EYE_ABYSS(
            "gui.theunseen.menu.env.eye_abyss",
            0xFF08020A, 0xFF200A24,
            0xFFAA3C5E, 0xFF5D1D3B,
            0xFFD93C5A, 0xFFC71F3A
    ),
    NIGHTMARE_SANCTUM(
            "gui.theunseen.menu.env.nightmare_sanctum",
            0xFF08040E, 0xFF1E1028,
            0xFF8B58A8, 0xFF472760,
            0xFF58C7D6, 0xFFA82C4C
    ),
    CURSED_CATHEDRAL(
            "gui.theunseen.menu.env.cursed_cathedral",
            0xFF07050B, 0xFF280B18,
            0xFF9C4D66, 0xFF3E182C,
            0xFFE29AA8, 0xFFB8223C
    );

    private static final MenuEnvironment[] VALUES = values();
    private static final Random ENV_RNG = new Random();

    private final String translationKey;
    public final int skyTopColor;
    public final int skyBottomColor;
    public final int fogColorNear;
    public final int fogColorFar;
    public final int particleColor;
    public final int accentColor;

    MenuEnvironment(String translationKey,
                    int skyTopColor, int skyBottomColor,
                    int fogColorNear, int fogColorFar,
                    int particleColor, int accentColor) {
        this.translationKey = translationKey;
        this.skyTopColor = skyTopColor;
        this.skyBottomColor = skyBottomColor;
        this.fogColorNear = fogColorNear;
        this.fogColorFar = fogColorFar;
        this.particleColor = particleColor;
        this.accentColor = accentColor;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public MenuEnvironment next() {
        return VALUES[(this.ordinal() + 1) % VALUES.length];
    }

    public SoundEvent getAmbientSound() {
        switch (this) {
            case BLOOD_MOON_RUINS:
                return ModSounds.AMBIENT_BLOOD_MOON.get();
            case EYE_ABYSS:
                return ModSounds.AMBIENT_EYE_MOON.get();
            case NIGHTMARE_SANCTUM:
            case CURSED_CATHEDRAL:
                return ModSounds.AMBIENT_NIGHTMARE_REALM.get();
            case ASHEN_WOODS:
            default:
                return ModSounds.AMBIENT_DEEP_PARANOIA.get();
        }
    }

    public static MenuEnvironment fromConfigName(String raw) {
        if (raw == null || raw.trim().isEmpty() || "AUTO".equalsIgnoreCase(raw.trim())) {
            return pickInitialEnvironment();
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (int i = 0; i < VALUES.length; i++) {
            if (VALUES[i].name().equals(normalized)) {
                return VALUES[i];
            }
        }
        return pickInitialEnvironment();
    }

    public static MenuEnvironment pickInitialEnvironment() {
        return VALUES[ENV_RNG.nextInt(VALUES.length)];
    }
}
