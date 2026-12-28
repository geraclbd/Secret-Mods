package com.theunseen.nightfall.weapon;

import com.theunseen.init.ModSounds;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;

import java.util.EnumSet;
import java.util.Set;

/**
 * Balanced Minecraft combat & audiovisual specifications for all 9 fictional NIGHTFALL weapons.
 */
public enum NightfallWeaponSpec {
    NF9_GUARDIAN(
            "nf9_guardian", 7.0F, 5, 15, 1, 1.8F, 0.9F, 30, false, 0.015F, 5.0F, 22.0F, 360,
            NightfallAmmoType.STANDARD,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.ARMOR_PIERCING, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET),
            ModSounds.GUN_NF9, ModSounds.GUN_RELOAD_PISTOL, false, 0xFFDC78, 0.0F, 0.55F
    ),
    NF12_REAPER(
            "nf12_reaper", 4.5F, 16, 8, 6, 6.2F, 2.6F, 48, false, 0.025F, 14.0F, 38.0F, 420,
            NightfallAmmoType.STANDARD,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET, NightfallAmmoType.EMP),
            ModSounds.GUN_NF12, ModSounds.GUN_RELOAD_SHOTGUN, true, 0xFF9C46, 0.14F, 1.05F
    ),
    NF74_HUNTER(
            "nf74_hunter", 6.5F, 3, 30, 1, 2.4F, 1.2F, 42, true, 0.020F, 4.5F, 32.0F, 540,
            NightfallAmmoType.STANDARD,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.ARMOR_PIERCING, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET),
            ModSounds.GUN_NF74, ModSounds.GUN_RELOAD_RIFLE, false, 0xFFD26A, 0.08F, 0.85F
    ),
    NF416_SPECTRE(
            "nf416_spectre", 7.8F, 3, 30, 1, 1.6F, 1.0F, 38, true, 0.014F, 4.0F, 28.0F, 640,
            NightfallAmmoType.ARMOR_PIERCING,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.ARMOR_PIERCING, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET, NightfallAmmoType.EMP),
            ModSounds.GUN_NF416, ModSounds.GUN_RELOAD_RIFLE, false, 0x7CEEFF, 0.06F, 0.78F
    ),
    NF90_PHANTOM(
            "nf90_phantom", 4.8F, 2, 42, 1, 2.8F, 0.7F, 36, true, 0.018F, 3.2F, 24.0F, 580,
            NightfallAmmoType.STANDARD,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET, NightfallAmmoType.EMP),
            ModSounds.GUN_NF90, ModSounds.GUN_RELOAD_PISTOL, false, 0x9BD0FF, 0.04F, 0.62F
    ),
    NF308_SENTINEL(
            "nf308_sentinel", 18.0F, 24, 6, 1, 0.45F, 3.2F, 52, false, 0.012F, 18.0F, 46.0F, 500,
            NightfallAmmoType.ARMOR_PIERCING,
            EnumSet.of(NightfallAmmoType.ARMOR_PIERCING, NightfallAmmoType.SILVER, NightfallAmmoType.ULTRAVIOLET, NightfallAmmoType.ANTI_PARANORMAL),
            ModSounds.GUN_NF308, ModSounds.GUN_RELOAD_RIFLE, true, 0x6EF5BE, 0.16F, 1.25F
    ),
    NF249_CERBERUS(
            "nf249_cerberus", 6.2F, 2, 80, 1, 3.4F, 1.4F, 72, true, 0.022F, 3.8F, 44.0F, 780,
            NightfallAmmoType.STANDARD,
            EnumSet.of(NightfallAmmoType.STANDARD, NightfallAmmoType.ARMOR_PIERCING, NightfallAmmoType.SILVER),
            ModSounds.GUN_NF249, ModSounds.GUN_RELOAD_HEAVY, false, 0xFFB24A, 0.12F, 1.15F
    ),
    NFX01_OBLIVION(
            "nfx01_oblivion", 14.0F, 8, 16, 1, 0.9F, 1.6F, 48, false, 0.010F, 11.0F, 30.0F, 840,
            NightfallAmmoType.ANTI_PARANORMAL,
            EnumSet.of(NightfallAmmoType.ENERGY, NightfallAmmoType.EMP, NightfallAmmoType.ULTRAVIOLET, NightfallAmmoType.ANTI_PARANORMAL),
            ModSounds.GUN_NFX01, ModSounds.GUN_RELOAD_ENERGY, false, 0x56E0FF, 0.05F, 1.05F
    ),
    NFX02_VOIDBREAKER(
            "nfx02_voidbreaker", 17.5F, 7, 12, 1, 0.55F, 1.9F, 46, true, 0.008F, 13.0F, 34.0F, 1024,
            NightfallAmmoType.VOID_ENERGY,
            EnumSet.of(NightfallAmmoType.ENERGY, NightfallAmmoType.ANTI_PARANORMAL, NightfallAmmoType.VOID_ENERGY),
            ModSounds.GUN_NFX02, ModSounds.GUN_RELOAD_ENERGY, false, 0xC85AFF, 0.07F, 1.20F
    );

    public final String id;
    public final float damage;
    public final int fireIntervalTicks;
    public final int magCapacity;
    public final int pellets;
    public final float spreadDeg;
    public final float recoilDeg;
    public final int reloadTicks;
    public final boolean autoCapable;
    public final float jamChanceBase;
    public final float heatPerShot;
    public final float noiseRadius;
    public final int durability;
    public final NightfallAmmoType defaultAmmo;
    public final Set<NightfallAmmoType> allowedAmmo;
    public final RegistryObject<SoundEvent> fireSound;
    public final RegistryObject<SoundEvent> reloadSound;
    public final boolean boltCycle;
    public final int flashColorRgb;
    public final float recoilRollDeg;
    public final float flashScale;

    NightfallWeaponSpec(String id, float damage, int fireIntervalTicks, int magCapacity, int pellets,
                        float spreadDeg, float recoilDeg, int reloadTicks, boolean autoCapable,
                        float jamChanceBase, float heatPerShot, float noiseRadius, int durability,
                        NightfallAmmoType defaultAmmo, Set<NightfallAmmoType> allowedAmmo,
                        RegistryObject<SoundEvent> fireSound, RegistryObject<SoundEvent> reloadSound,
                        boolean boltCycle, int flashColorRgb, float recoilRollDeg, float flashScale) {
        this.id = id;
        this.damage = damage;
        this.fireIntervalTicks = fireIntervalTicks;
        this.magCapacity = magCapacity;
        this.pellets = pellets;
        this.spreadDeg = spreadDeg;
        this.recoilDeg = recoilDeg;
        this.reloadTicks = reloadTicks;
        this.autoCapable = autoCapable;
        this.jamChanceBase = jamChanceBase;
        this.heatPerShot = heatPerShot;
        this.noiseRadius = noiseRadius;
        this.durability = durability;
        this.defaultAmmo = defaultAmmo;
        this.allowedAmmo = allowedAmmo;
        this.fireSound = fireSound;
        this.reloadSound = reloadSound;
        this.boltCycle = boltCycle;
        this.flashColorRgb = flashColorRgb;
        this.recoilRollDeg = recoilRollDeg;
        this.flashScale = flashScale;
    }

    public static NightfallWeaponSpec fromId(String id) {
        if (id != null) {
            for (NightfallWeaponSpec s : values()) {
                if (s.id.equals(id)) {
                    return s;
                }
            }
        }
        return NF9_GUARDIAN;
    }
}
