package com.theunseen.client.nightfall.model;

import com.theunseen.TheUnseenMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;

/**
 * Auto-generated pixel-exact UV-packed articulated 3D models for all 9 NIGHTFALL weapons (0 UV overlaps).
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallWeaponModels {

    private static final Map<String, AbstractNightfallWeaponModel> MODELS = new HashMap<String, AbstractNightfallWeaponModel>();
    private static boolean initialized = false;

    private NightfallWeaponModels() {}

    public static AbstractNightfallWeaponModel get(String weaponId) {
        if (!initialized) { init(); }
        AbstractNightfallWeaponModel m = MODELS.get(weaponId);
        return (m != null) ? m : MODELS.get("nf9_guardian");
    }

    public static synchronized void init() {
        if (initialized) { return; }
        initialized = true;
        MODELS.put("nf9_guardian", build_nf9_guardian());
        MODELS.put("nf12_reaper", build_nf12_reaper());
        MODELS.put("nf74_hunter", build_nf74_hunter());
        MODELS.put("nf416_spectre", build_nf416_spectre());
        MODELS.put("nf90_phantom", build_nf90_phantom());
        MODELS.put("nf308_sentinel", build_nf308_sentinel());
        MODELS.put("nf249_cerberus", build_nf249_cerberus());
        MODELS.put("nfx01_oblivion", build_nfx01_oblivion());
        MODELS.put("nfx02_voidbreaker", build_nfx02_voidbreaker());
    }

    private static AbstractNightfallWeaponModel build_nf9_guardian() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf9_guardian", 128, 128,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf9_guardian.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf9_guardian_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.PISTOL,
                0F, 1.55F, -6.1F,  0.95F, 1.5F, -1.2F,
                0.0F, -2.75F, 0.0F,
                0.0F, -2.4F, 1.6F,  -1.3F, -1.8F, -0.5F,
                1.35F, 0.0F, 0.06F,  0.82F, 0.06F, -0.1F,
                1.15F, 0.28F, -0.16F, -0.42F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 24, 1, -0.82F, -0.30F, -4.60F, 1.64F, 1.05F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 10, 13, -0.78F, -0.65F, -4.40F, 1.56F, 0.40F, 3.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 83, 1, -0.74F, -4.40F, 0.50F, 1.48F, 4.15F, 2.35F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 68, 13, -0.84F, -4.75F, 0.45F, 1.68F, 0.40F, 2.55F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 112, 13, -0.35F, -1.75F, -1.50F, 0.70F, 0.35F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 118, 20, -0.35F, -1.40F, -1.60F, 0.70F, 1.15F, 0.35F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 8, 25, -0.18F, -1.25F, -0.35F, 0.36F, 0.95F, 0.42F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 1, 1, -0.86F, 0.75F, -5.20F, 1.72F, 1.55F, 8.20F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 45, 1, -0.65F, 2.15F, -5.00F, 1.30F, 0.32F, 7.70F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 13, 25, -0.22F, 2.47F, -4.80F, 0.44F, 0.45F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 18, 25, -0.14F, 2.65F, -4.76F, 0.28F, 0.22F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 1, 25, -0.62F, 2.47F, 2.10F, 1.24F, 0.48F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 23, 25, -0.50F, 2.62F, 2.45F, 0.22F, 0.20F, 0.22F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 28, 25, 0.28F, 2.62F, 2.45F, 0.22F, 0.20F, 0.22F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 69, 20, -0.42F, 1.15F, -5.85F, 0.84F, 0.84F, 1.10F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 1, 13, -0.56F, -4.30F, 0.72F, 1.12F, 3.80F, 1.85F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 79, 13, -0.68F, -4.65F, 0.62F, 1.36F, 0.45F, 2.05F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 109, 1, -0.55F, 2.47F, -2.80F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 66, 1, -0.68F, 2.92F, -3.40F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 1, 20, -0.88F, 2.72F, -4.50F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 76, 20, -0.78F, 2.82F, 1.60F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 83, 20, -0.66F, 2.94F, -4.62F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 90, 13, -0.70F, 2.47F, -2.00F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 46, 20, -0.78F, 2.92F, -1.90F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 53, 20, 0.56F, 2.92F, -1.90F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 60, 20, -0.78F, 4.02F, -1.90F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 33, 25, -0.14F, 3.39F, -1.40F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 94, 1, -0.72F, 0.83F, -10.65F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 90, 20, -0.78F, 0.77F, -10.05F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 97, 20, -0.78F, 0.77F, -7.05F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 10, 20, 0.85F, 1.00F, -4.85F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 38, 25, 0.92F, 1.07F, -5.00F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 19, 20, -1.65F, 1.10F, -4.75F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 43, 25, -1.45F, 1.33F, -4.90F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 23, 13, -0.52F, -6.40F, 0.70F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 101, 13, -0.58F, -6.75F, 0.63F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 32, 13, -1.18F, 0.20F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 41, 13, 0.76F, 0.20F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 104, 20, -1.24F, 0.50F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 111, 20, 1.10F, 0.50F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 50, 13, -1.22F, 0.10F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 59, 13, 0.74F, 0.10F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 28, 20, -1.30F, 0.45F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 37, 20, 1.14F, 0.45F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf12_reaper() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf12_reaper", 128, 128,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf12_reaper.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf12_reaper_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.SHOTGUN,
                0F, 1.55F, -17.1F,  1.2F, 1.2F, 0.2F,
                0.0F, -2.85F, 0.4F,
                0.0F, -2.5F, 4.7F,  -0.3F, -1.3F, -9.8F,
                0.76F, 0.06F, 0.06F,  0.78F, 0.06F, -0.14F,
                0.92F, 0.3F, -0.16F, -0.34F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 30, 1, -1.10F, -0.50F, -4.20F, 2.20F, 2.70F, 9.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 84, 1, -1.18F, 0.10F, -3.80F, 2.36F, 1.40F, 8.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -0.68F, 0.90F, -15.60F, 1.36F, 1.36F, 11.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 23, 35, -0.82F, 0.76F, -16.80F, 1.64F, 1.64F, 1.35F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 57, 1, -0.56F, -0.55F, -14.80F, 1.12F, 1.12F, 10.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 86, 35, -0.80F, -0.60F, -14.20F, 1.60F, 2.90F, 0.65F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 105, 40, -0.22F, 2.26F, -15.60F, 0.44F, 0.65F, 0.55F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 22, 16, -0.60F, 2.20F, -3.80F, 1.20F, 0.25F, 8.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 56, 40, -0.68F, 2.45F, -3.63F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 63, 40, -0.68F, 2.45F, -2.49F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 70, 40, -0.68F, 2.45F, -1.34F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 77, 40, -0.68F, 2.45F, -0.20F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 84, 40, -0.68F, 2.45F, 0.94F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 91, 40, -0.68F, 2.45F, 2.09F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 98, 40, -0.68F, 2.45F, 3.23F, 1.36F, 0.20F, 0.51F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 79, 16, -0.78F, -4.60F, 3.60F, 1.56F, 4.20F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 32, 35, -0.36F, -1.75F, 1.00F, 0.72F, 0.35F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 110, 40, -0.18F, -1.25F, 2.20F, 0.36F, 0.95F, 0.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 16, -0.78F, -0.20F, 5.00F, 1.56F, 2.20F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 65, 28, -0.88F, -1.50F, 10.80F, 1.76F, 3.60F, 1.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 35, 28, -0.70F, 1.90F, 6.20F, 1.40F, 0.50F, 4.50F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 43, 16, -1.28F, -1.15F, -12.60F, 2.56F, 2.25F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 1, 28, -1.34F, -0.85F, -12.10F, 2.68F, 0.40F, 4.20F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 18, 28, -1.34F, 0.35F, -12.10F, 2.68F, 0.40F, 4.20F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 105, 16, -1.36F, 0.30F, -1.50F, 0.28F, 1.45F, 4.80F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 36, 40, -1.50F, 0.45F, -1.20F, 0.22F, 1.15F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 41, 40, -1.50F, 0.45F, -0.05F, 0.22F, 1.15F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 46, 40, -1.50F, 0.45F, 1.10F, 0.22F, 1.15F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 51, 40, -1.50F, 0.45F, 2.25F, 0.22F, 1.15F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 50, 28, -0.55F, 2.65F, -1.00F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 62, 16, -0.68F, 3.10F, -1.60F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 41, 35, -0.88F, 2.90F, -2.70F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 116, 35, -0.78F, 3.00F, 3.40F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 1, 40, -0.66F, 3.12F, -2.82F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 1, 35, -0.70F, 2.65F, -0.20F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 93, 35, -0.78F, 3.10F, -0.10F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 100, 35, 0.56F, 3.10F, -0.10F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 107, 35, -0.78F, 4.20F, -0.10F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 115, 40, -0.14F, 3.57F, 0.40F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 90, 16, -0.72F, 0.83F, -21.60F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 8, 40, -0.78F, 0.77F, -21.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 15, 40, -0.78F, 0.77F, -18.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 50, 35, 0.85F, 1.00F, -15.80F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 120, 40, 0.92F, 1.07F, -15.95F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 59, 35, -1.65F, 1.10F, -15.70F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 1, 44, -1.45F, 1.33F, -15.85F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 74, 28, -0.52F, -2.80F, -7.45F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 12, 35, -0.58F, -3.15F, -7.52F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 83, 28, -1.18F, 0.40F, -2.00F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 92, 28, 0.76F, 0.40F, -2.00F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 22, 40, -1.24F, 0.70F, -1.65F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 29, 40, 1.10F, 0.70F, -1.65F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 101, 28, -1.22F, 0.30F, -2.20F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 110, 28, 0.74F, 0.30F, -2.20F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 68, 35, -1.30F, 0.65F, -1.80F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 77, 35, 1.14F, 0.65F, -1.80F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf74_hunter() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf74_hunter", 128, 128,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf74_hunter.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf74_hunter_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.ASSAULT_AK,
                0F, 1.3F, -18.5F,  1.1F, 1.6F, -1.8F,
                0.0F, -3.55F, 0.2F,
                0.0F, -2.3F, 3.9F,  -0.3F, -0.5F, -8.2F,
                0.72F, 0.08F, 0.04F,  0.78F, 0.05F, -0.14F,
                0.9F, 0.3F, -0.18F, -0.34F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -0.96F, -0.30F, -4.80F, 1.92F, 2.60F, 9.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 49, 1, -0.84F, 2.25F, -4.50F, 1.68F, 0.65F, 9.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 93, 1, -0.55F, 2.90F, -4.20F, 1.10F, 0.25F, 8.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 109, 30, -0.63F, 3.15F, -4.05F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 116, 30, -0.63F, 3.15F, -3.05F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 35, -0.63F, 3.15F, -2.05F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 8, 35, -0.63F, 3.15F, -1.05F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 15, 35, -0.63F, 3.15F, -0.05F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 22, 35, -0.63F, 3.15F, 0.95F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 29, 35, -0.63F, 3.15F, 1.95F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 36, 35, -0.63F, 3.15F, 2.95F, 1.26F, 0.20F, 0.45F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 72, 1, -1.04F, -0.10F, -11.40F, 2.08F, 2.25F, 6.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 15, -0.92F, 2.15F, -11.20F, 1.84F, 0.65F, 6.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 48, 15, -0.44F, 0.85F, -16.80F, 0.88F, 0.88F, 5.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 79, 24, -0.36F, 1.95F, -13.80F, 0.72F, 0.72F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 37, 30, -0.58F, 0.70F, -14.10F, 1.16F, 2.20F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 43, 35, -0.20F, 2.85F, -14.00F, 0.40F, 0.95F, 0.55F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 88, 24, -0.62F, 0.68F, -18.20F, 1.24F, 1.24F, 1.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 26, 1, -0.82F, 0.00F, 4.80F, 1.64F, 2.00F, 8.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 115, 15, -0.88F, -1.35F, 11.40F, 1.76F, 3.55F, 1.70F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 37, 15, -0.68F, -4.40F, 2.80F, 1.36F, 4.15F, 2.10F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 97, 24, -0.32F, -1.65F, 0.40F, 0.64F, 0.32F, 2.50F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 48, 35, -0.16F, -1.15F, 1.60F, 0.32F, 0.90F, 0.38F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 106, 24, 0.92F, 1.35F, -3.40F, 0.65F, 0.55F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 53, 35, 1.35F, 1.40F, -1.50F, 0.72F, 0.42F, 0.55F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 93, 15, -0.62F, -2.50F, -3.20F, 1.24F, 2.35F, 2.10F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 104, 15, -0.60F, -4.40F, -3.90F, 1.20F, 2.10F, 2.10F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 1, 24, -0.64F, -5.80F, -4.60F, 1.28F, 1.55F, 2.15F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 78, 15, -0.55F, 3.32F, -1.60F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 20, 15, -0.68F, 3.77F, -2.20F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 115, 24, -0.88F, 3.57F, -3.30F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 67, 30, -0.78F, 3.67F, 2.80F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 74, 30, -0.66F, 3.79F, -3.42F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 57, 24, -0.70F, 3.32F, -0.80F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 44, 30, -0.78F, 3.77F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 51, 30, 0.56F, 3.77F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 58, 30, -0.78F, 4.87F, -0.70F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 58, 35, -0.14F, 4.24F, -0.20F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 63, 15, -0.72F, 0.58F, -23.00F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 81, 30, -0.78F, 0.52F, -22.40F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 88, 30, -0.78F, 0.52F, -19.40F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 1, 30, 0.85F, 0.75F, -17.20F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 63, 35, 0.92F, 0.82F, -17.35F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 10, 30, -1.65F, 0.85F, -17.10F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 68, 35, -1.45F, 1.08F, -17.25F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 12, 24, -0.52F, -7.80F, -4.45F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 68, 24, -0.58F, -8.15F, -4.52F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 21, 24, -1.18F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 30, 24, 0.76F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 95, 30, -1.24F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 102, 30, 1.10F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 39, 24, -1.22F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 48, 24, 0.74F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 19, 30, -1.30F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 28, 30, 1.14F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf416_spectre() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf416_spectre", 128, 128,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf416_spectre.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf416_spectre_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.ASSAULT_M4,
                0F, 1.3F, -20.1F,  1.1F, 1.5F, -1.6F,
                0.0F, -3.12F, 0.2F,
                0.0F, -2.3F, 3.8F,  -0.35F, -1.5F, -8.6F,
                0.7F, 0.08F, 0.04F,  0.78F, 0.05F, -0.14F,
                0.9F, 0.3F, -0.17F, -0.34F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 42, 1, -0.92F, -0.35F, -4.60F, 1.84F, 2.65F, 9.60F);
        // Spectre: rear aperture, hood, witness marks and side louvres.
        for (int i=-1;i<=1;i+=2) {
            float edge = i < 0 ? -0.67F : 0.41F;
            AbstractNightfallWeaponModel.addBox(m.bodyGroup, 2,62,edge,2.48F,3.55F,.26F,.91F,.72F);
            AbstractNightfallWeaponModel.addBox(m.bodyGroup, 9,62,edge,3.18F,4.24F,.26F,.17F,.06F);
            AbstractNightfallWeaponModel.addBox(m.bodyGroup, 15,62,i<0?-1.18F:.97F,.37F,-3.9F,.21F,1.28F,5.3F);
            for(int j=0;j<6;j++) AbstractNightfallWeaponModel.addBox(m.bodyGroup,34,62,i<0?-1.24F:1.14F,.54F,-12.1F+j*1.21F,.1F,1.14F,.29F);
        }
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 40,62,-1.25F,1.72F,4.45F,2.5F,.53F,.69F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 90, 1, -0.98F, 0.85F, -4.20F, 1.96F, 1.55F, 8.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 67, 1, -0.96F, 0.00F, -13.00F, 1.92F, 2.25F, 8.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 21, -1.16F, 0.55F, -12.40F, 0.24F, 0.90F, 7.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 20, 21, 0.92F, 0.55F, -12.40F, 0.24F, 0.90F, 7.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -0.57F, 2.38F, -12.80F, 1.15F, 0.25F, 17.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 36, 44, -0.65F, 2.63F, -12.56F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 43, 44, -0.65F, 2.63F, -10.98F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 50, 44, -0.65F, 2.63F, -9.40F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 57, 44, -0.65F, 2.63F, -7.82F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 64, 44, -0.65F, 2.63F, -6.24F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 71, 44, -0.65F, 2.63F, -4.65F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 78, 44, -0.65F, 2.63F, -3.07F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 85, 44, -0.65F, 2.63F, -1.49F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 92, 44, -0.65F, 2.63F, 0.09F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 99, 44, -0.65F, 2.63F, 1.67F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 106, 44, -0.65F, 2.63F, 3.26F, 1.31F, 0.20F, 0.71F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 110, 21, -0.40F, 0.90F, -18.40F, 0.80F, 0.80F, 5.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 12, 39, -0.56F, 0.74F, -19.80F, 1.12F, 1.12F, 1.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 113, 44, -0.22F, 2.65F, -12.80F, 0.44F, 0.82F, 0.55F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 39, 21, -0.52F, 0.85F, 5.00F, 1.04F, 1.04F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 73, 21, -0.78F, -0.60F, 7.80F, 1.56F, 2.75F, 4.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 31, 31, -0.84F, -1.25F, 11.40F, 1.68F, 3.60F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 88, 21, -0.66F, -4.35F, 2.80F, 1.32F, 4.05F, 2.05F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 21, 39, -0.32F, -1.60F, 0.40F, 0.64F, 0.30F, 2.50F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 118, 44, -0.16F, -1.15F, 1.60F, 0.32F, 0.90F, 0.36F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 40, 31, -0.52F, -2.60F, -9.20F, 1.04F, 2.60F, 1.25F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 98, 39, -0.72F, 1.95F, 4.20F, 1.44F, 0.48F, 1.10F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 30, 39, 0.96F, 1.25F, -2.80F, 0.22F, 0.68F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 99, 21, -0.58F, -4.95F, -3.50F, 1.16F, 4.65F, 2.35F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 94, 31, -0.62F, -4.65F, -3.55F, 1.24F, 0.45F, 2.45F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 105, 31, -0.64F, -3.10F, -3.45F, 1.28F, 0.40F, 2.25F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 16, 31, -0.55F, 2.82F, -1.80F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 56, 21, -0.68F, 3.27F, -2.40F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 39, 39, -0.88F, 3.07F, -3.50F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 116, 39, -0.78F, 3.17F, 2.60F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 1, 44, -0.66F, 3.29F, -3.62F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 116, 31, -0.70F, 2.82F, -1.00F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 84, 39, -0.78F, 3.27F, -0.90F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 91, 39, 0.56F, 3.27F, -0.90F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 107, 39, -0.78F, 4.37F, -0.90F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 1, 48, -0.14F, 3.74F, -0.40F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 1, 31, -0.72F, 0.58F, -24.60F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 8, 44, -0.78F, 0.52F, -24.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 15, 44, -0.78F, 0.52F, -21.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 48, 39, 0.85F, 0.75F, -18.80F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 6, 48, 0.92F, 0.82F, -18.95F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 57, 39, -1.65F, 0.85F, -18.70F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 11, 48, -1.45F, 1.08F, -18.85F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 49, 31, -0.52F, -7.15F, -3.30F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 1, 39, -0.58F, -7.50F, -3.37F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 58, 31, -1.18F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 67, 31, 0.76F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 22, 44, -1.24F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 29, 44, 1.10F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 76, 31, -1.22F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 85, 31, 0.74F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 66, 39, -1.30F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 75, 39, 1.14F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf90_phantom() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf90_phantom", 128, 128,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf90_phantom.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf90_phantom_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.SMG_TOP,
                0F, 1.24F, -9.5F,  0.0F, -0.7F, 3.2F,
                0.0F, -3.4F, 0.6F,
                0.0F, -1.9F, 1.4F,  -0.35F, -1.9F, -3.6F,
                0.95F, 0.0F, 0.04F,  0.82F, 0.06F, -0.1F,
                1.02F, 0.28F, -0.16F, -0.4F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -1.12F, -0.60F, -5.80F, 2.24F, 2.80F, 12.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 34, 1, -1.20F, 0.20F, -5.20F, 2.40F, 1.40F, 11.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 18, -1.04F, -2.50F, 4.40F, 2.08F, 4.60F, 3.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 82, 18, -0.86F, -3.80F, -4.40F, 1.72F, 3.30F, 2.10F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 33, 18, -0.78F, -2.10F, -2.60F, 1.56F, 0.55F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 99, 34, -0.18F, -1.45F, -1.60F, 0.36F, 0.85F, 0.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 50, 28, -0.44F, 0.80F, -8.40F, 0.88F, 0.88F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 34, -0.58F, 0.68F, -9.20F, 1.16F, 1.16F, 0.90F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 50, 18, -0.62F, 2.75F, -5.40F, 1.25F, 0.25F, 6.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 64, 34, -0.70F, 3.00F, -5.22F, 1.41F, 0.20F, 0.54F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 71, 34, -0.70F, 3.00F, -4.02F, 1.41F, 0.20F, 0.54F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 78, 34, -0.70F, 3.00F, -2.82F, 1.41F, 0.20F, 0.54F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 85, 34, -0.70F, 3.00F, -1.62F, 1.41F, 0.20F, 0.54F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 92, 34, -0.70F, 3.00F, -0.42F, 1.41F, 0.20F, 0.54F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 8, 34, -1.46F, 0.95F, -4.40F, 0.38F, 0.62F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 15, 34, 1.08F, 0.95F, -4.40F, 0.38F, 0.62F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 65, 1, -1.02F, 2.20F, -4.60F, 2.04F, 0.85F, 9.20F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 92, 1, -0.76F, 2.42F, -3.90F, 1.52F, 0.65F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 93, 18, -0.55F, 3.18F, -4.20F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 16, 18, -0.68F, 3.63F, -4.80F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 59, 28, -0.88F, 3.43F, -5.90F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 22, 34, -0.78F, 3.53F, 0.20F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 29, 34, -0.66F, 3.65F, -6.02F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 28, 28, -0.70F, 3.18F, -3.40F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 104, 28, -0.78F, 3.63F, -3.30F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 111, 28, 0.56F, 3.63F, -3.30F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 118, 28, -0.78F, 4.73F, -3.30F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 104, 34, -0.14F, 4.10F, -2.80F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 67, 18, -0.72F, 0.52F, -14.00F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 36, 34, -0.78F, 0.46F, -13.40F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 43, 34, -0.78F, 0.46F, -10.40F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 68, 28, 0.85F, 0.69F, -8.20F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 109, 34, 0.92F, 0.76F, -8.35F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 77, 28, -1.65F, 0.79F, -8.10F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 114, 34, -1.45F, 1.02F, -8.25F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 108, 18, -0.52F, -1.00F, -0.95F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 39, 28, -0.58F, -1.35F, -1.02F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 117, 18, -1.18F, 0.20F, -1.20F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 1, 28, 0.76F, 0.20F, -1.20F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 50, 34, -1.24F, 0.50F, -0.85F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 57, 34, 1.10F, 0.50F, -0.85F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 10, 28, -1.22F, 0.10F, -1.40F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 19, 28, 0.74F, 0.10F, -1.40F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 86, 28, -1.30F, 0.45F, -1.00F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 95, 28, 1.14F, 0.45F, -1.00F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf308_sentinel() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf308_sentinel", 256, 256,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf308_sentinel.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf308_sentinel_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.SNIPER_BOLT,
                0F, 1.18F, -28.7F,  1.2F, 1.35F, -0.6F,
                0.0F, -3.48F, 0.8F,
                0.0F, -2.4F, 4.7F,  -0.35F, -0.6F, -10.8F,
                0.5F, 0.14F, 0.04F,  0.74F, 0.05F, -0.18F,
                0.82F, 0.3F, -0.19F, -0.32F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -0.96F, -0.35F, -5.20F, 1.92F, 2.55F, 11.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 84, 1, -1.04F, 0.25F, -4.60F, 2.08F, 1.45F, 9.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 111, 1, -0.60F, 2.20F, -5.00F, 1.20F, 0.25F, 10.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 98, 26, -0.68F, 2.45F, -4.84F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 105, 26, -0.68F, 2.45F, -3.80F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 112, 26, -0.68F, 2.45F, -2.76F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 119, 26, -0.68F, 2.45F, -1.72F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 126, 26, -0.68F, 2.45F, -0.68F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 133, 26, -0.68F, 2.45F, 0.36F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 140, 26, -0.68F, 2.45F, 1.40F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 147, 26, -0.68F, 2.45F, 2.44F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 154, 26, -0.68F, 2.45F, 3.48F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 161, 26, -0.68F, 2.45F, 4.52F, 1.36F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 30, 1, -0.98F, 0.10F, -15.60F, 1.96F, 1.95F, 10.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 57, 1, -0.46F, 0.72F, -26.20F, 0.92F, 0.92F, 11.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 96, 17, -0.76F, 0.44F, -28.40F, 1.52F, 1.48F, 2.35F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 42, 26, -0.62F, 0.56F, -28.50F, 1.24F, 1.24F, 0.18F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 24, 26, -0.95F, -0.65F, -14.80F, 1.90F, 0.85F, 1.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 207, 1, -1.25F, -1.25F, -14.40F, 0.52F, 0.90F, 6.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 224, 1, 0.73F, -1.25F, -14.40F, 0.52F, 0.90F, 6.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 138, 1, -0.82F, 0.40F, 6.00F, 1.64F, 1.45F, 9.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 29, 17, -0.76F, 1.85F, 8.20F, 1.52F, 0.95F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 61, 17, -0.90F, -1.65F, 14.00F, 1.80F, 4.15F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 186, 1, -0.58F, -1.30F, 6.40F, 1.16F, 0.65F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 18, 17, -0.68F, -4.45F, 3.60F, 1.36F, 4.15F, 2.10F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 196, 17, -0.34F, -1.65F, 1.00F, 0.68F, 0.32F, 2.70F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 175, 26, -0.16F, -1.18F, 2.20F, 0.32F, 0.92F, 0.38F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 163, 1, -0.64F, 2.65F, -4.20F, 1.28F, 1.28F, 8.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 107, 17, -0.92F, 2.38F, -6.40F, 1.84F, 1.84F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 205, 17, -0.82F, 2.48F, 4.00F, 1.64F, 1.64F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 49, 26, -0.76F, 2.54F, -6.55F, 1.52F, 1.52F, 0.18F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 168, 26, 0.92F, 0.95F, 1.40F, 1.15F, 0.42F, 0.48F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 180, 26, 1.92F, 0.55F, 1.25F, 0.56F, 0.72F, 0.72F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 85, 17, -0.64F, -2.85F, -3.40F, 1.28F, 2.55F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 163, 17, -0.68F, -2.60F, -3.45F, 1.36F, 0.42F, 2.90F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 70, 17, -0.55F, 2.65F, -1.20F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 1, 17, -0.68F, 3.10F, -1.80F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 214, 17, -0.88F, 2.90F, -2.90F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 56, 26, -0.78F, 3.00F, 3.20F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 63, 26, -0.66F, 3.12F, -3.02F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 174, 17, -0.70F, 2.65F, -0.40F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 10, 26, -0.78F, 3.10F, -0.30F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 17, 26, 0.56F, 3.10F, -0.30F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 33, 26, -0.78F, 4.20F, -0.30F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 185, 26, -0.14F, 3.57F, 0.20F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 46, 17, -0.72F, 0.46F, -33.20F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 70, 26, -0.78F, 0.40F, -32.60F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 77, 26, -0.78F, 0.40F, -29.60F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 223, 17, 0.85F, 0.63F, -27.40F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 190, 26, 0.92F, 0.70F, -27.55F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 232, 17, -1.65F, 0.73F, -27.30F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 195, 26, -1.45F, 0.96F, -27.45F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 118, 17, -0.52F, -5.05F, -2.95F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 185, 17, -0.58F, -5.40F, -3.02F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 127, 17, -1.18F, 0.40F, -3.00F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 136, 17, 0.76F, 0.40F, -3.00F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 84, 26, -1.24F, 0.70F, -2.65F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 91, 26, 1.10F, 0.70F, -2.65F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 145, 17, -1.22F, 0.30F, -3.20F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 154, 17, 0.74F, 0.30F, -3.20F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 241, 17, -1.30F, 0.65F, -2.80F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 1, 26, 1.14F, 0.65F, -2.80F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nf249_cerberus() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nf249_cerberus", 256, 256,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf249_cerberus.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nf249_cerberus_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.LMG_BELT,
                0F, 1.16F, -22.9F,  1.5F, 1.2F, -1.4F,
                0.0F, -3.55F, 0.4F,
                0.0F, -2.4F, 4.3F,  -0.6F, -1.2F, -9.2F,
                0.56F, 0.1F, 0.04F,  0.76F, 0.05F, -0.15F,
                0.86F, 0.31F, -0.2F, -0.32F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -1.35F, -0.60F, -5.20F, 2.70F, 3.00F, 10.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 30, 1, -1.42F, -0.20F, -13.60F, 2.84F, 2.45F, 8.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 27, 24, -1.48F, 0.40F, -12.60F, 2.96F, 0.90F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 36, 24, -1.48F, 0.40F, -10.60F, 2.96F, 0.90F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 45, 24, -1.48F, 0.40F, -8.60F, 2.96F, 0.90F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 54, 24, -1.48F, 0.40F, -6.60F, 2.96F, 0.90F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 130, 1, -0.62F, 0.55F, -20.80F, 1.24F, 1.24F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 124, 16, -0.84F, 0.34F, -22.60F, 1.68F, 1.68F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 22, 24, -0.35F, 2.25F, -14.20F, 0.70F, 1.10F, 0.65F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 192, 16, -1.15F, -0.90F, -12.80F, 2.30F, 0.85F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 170, 1, -1.45F, -1.60F, -12.20F, 0.56F, 0.95F, 6.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 187, 1, 0.89F, -1.60F, -12.20F, 0.56F, 0.95F, 6.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 55, 1, -1.02F, -0.20F, 5.40F, 2.04F, 2.35F, 8.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 14, 16, -1.08F, -1.65F, 12.20F, 2.16F, 4.15F, 1.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 221, 1, -0.78F, -4.65F, 3.20F, 1.56F, 4.10F, 2.30F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 119, 24, -0.18F, -1.25F, 1.90F, 0.36F, 0.95F, 0.42F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 16, -0.38F, 2.75F, -9.80F, 0.76F, 1.30F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 80, 1, -1.25F, 2.40F, -4.80F, 2.50F, 0.65F, 9.80F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 107, 1, -0.62F, 3.05F, -4.20F, 1.25F, 0.25F, 8.40F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 63, 24, -0.70F, 3.30F, -4.04F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 70, 24, -0.70F, 3.30F, -2.99F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 77, 24, -0.70F, 3.30F, -1.94F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 84, 24, -0.70F, 3.30F, -0.89F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 91, 24, -0.70F, 3.30F, 0.16F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 98, 24, -0.70F, 3.30F, 1.21F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 105, 24, -0.70F, 3.30F, 2.26F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.feedCover, 112, 24, -0.70F, 3.30F, 3.31F, 1.41F, 0.20F, 0.47F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 223, 16, 1.32F, 0.95F, -2.40F, 0.90F, 0.56F, 1.10F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 151, 1, -1.85F, -4.40F, -4.00F, 3.70F, 3.85F, 4.20F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 40, 16, -1.92F, -3.50F, -3.50F, 3.84F, 0.65F, 3.20F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 203, 16, -1.12F, -0.55F, -2.80F, 2.24F, 0.70F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 25, 16, -0.55F, 3.45F, -1.40F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 204, 1, -0.68F, 3.90F, -2.00F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 133, 16, -0.88F, 3.70F, -3.10F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 230, 16, -0.78F, 3.80F, 3.00F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 237, 16, -0.66F, 3.92F, -3.22F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 102, 16, -0.70F, 3.45F, -0.60F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 178, 16, -0.78F, 3.90F, -0.50F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 185, 16, 0.56F, 3.90F, -0.50F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 214, 16, -0.78F, 5.00F, -0.50F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 124, 24, -0.14F, 4.37F, 0.00F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 232, 1, -0.72F, 0.44F, -27.40F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 244, 16, -0.78F, 0.38F, -26.80F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 1, 24, -0.78F, 0.38F, -23.80F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 142, 16, 0.85F, 0.61F, -21.60F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 129, 24, 0.92F, 0.68F, -21.75F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 151, 16, -1.65F, 0.71F, -21.50F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 134, 24, -1.45F, 0.94F, -21.65F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 57, 16, -0.52F, -6.40F, -2.85F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 113, 16, -0.58F, -6.75F, -2.92F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 66, 16, -1.18F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 75, 16, 0.76F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 8, 24, -1.24F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 15, 24, 1.10F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 84, 16, -1.22F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 93, 16, 0.74F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 160, 16, -1.30F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 169, 16, 1.14F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nfx01_oblivion() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nfx01_oblivion", 256, 256,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nfx01_oblivion.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nfx01_oblivion_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.ENERGY_PULSE,
                0F, 0.85F, -21.2F,  1.3F, 1.2F, -2.2F,
                0.0F, -3.1F, 0.4F,
                0.0F, -2.3F, 4.4F,  -0.35F, -0.7F, -9.0F,
                0.6F, 0.1F, 0.04F,  0.76F, 0.05F, -0.15F,
                0.88F, 0.3F, -0.18F, -0.34F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 141, 1, -1.15F, -0.45F, -5.20F, 2.30F, 2.90F, 11.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 203, 1, -1.24F, 0.25F, -4.60F, 2.48F, 1.65F, 9.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 230, 1, -0.65F, 2.45F, -4.80F, 1.30F, 0.25F, 10.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 102, 32, -0.73F, 2.70F, -4.63F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 109, 32, -0.73F, 2.70F, -3.52F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 116, 32, -0.73F, 2.70F, -2.41F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 123, 32, -0.73F, 2.70F, -1.30F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 130, 32, -0.73F, 2.70F, -0.19F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 137, 32, -0.73F, 2.70F, 0.92F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 144, 32, -0.73F, 2.70F, 2.03F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 151, 32, -0.73F, 2.70F, 3.14F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 158, 32, -0.73F, 2.70F, 4.26F, 1.46F, 0.20F, 0.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -1.12F, 0.95F, -20.80F, 0.72F, 1.15F, 15.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 36, 1, 0.40F, 0.95F, -20.80F, 0.72F, 1.15F, 15.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 71, 1, -1.12F, -0.55F, -20.20F, 0.72F, 0.85F, 15.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 106, 1, 0.40F, -0.55F, -20.20F, 0.72F, 0.85F, 15.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 197, 20, -1.32F, -0.68F, -7.20F, 2.64F, 2.95F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 206, 20, -1.32F, -0.68F, -11.20F, 2.64F, 2.95F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 215, 20, -1.32F, -0.68F, -15.20F, 2.64F, 2.95F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 224, 20, -1.32F, -0.68F, -19.20F, 2.64F, 2.95F, 0.75F);
        AbstractNightfallWeaponModel.addBox(m.energyCore, 172, 1, -0.36F, 0.45F, -18.80F, 0.72F, 0.85F, 14.00F);
        AbstractNightfallWeaponModel.addBox(m.energyCore, 108, 20, -0.52F, 0.30F, -14.00F, 1.04F, 1.15F, 3.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 20, -0.92F, -0.10F, 6.00F, 1.84F, 2.25F, 7.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 121, 20, -1.00F, -1.35F, 12.20F, 2.00F, 3.85F, 1.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 39, 20, -0.72F, -4.50F, 3.40F, 1.44F, 4.15F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 165, 32, -0.18F, -1.15F, 2.00F, 0.36F, 0.90F, 0.40F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 76, 20, -1.38F, 1.20F, -3.40F, 2.76F, 0.72F, 4.20F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 65, 20, -0.78F, -3.45F, -3.80F, 1.56F, 3.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 233, 20, -0.84F, -2.90F, -3.40F, 1.68F, 1.90F, 1.80F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 93, 20, -0.55F, 2.88F, -1.60F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 22, 20, -0.68F, 3.33F, -2.20F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 242, 20, -0.88F, 3.13F, -3.30F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 60, 32, -0.78F, 3.23F, 2.80F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 67, 32, -0.66F, 3.35F, -3.42F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 175, 20, -0.70F, 2.88F, -0.80F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 37, 32, -0.78F, 3.33F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 44, 32, 0.56F, 3.33F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 51, 32, -0.78F, 4.43F, -0.70F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 170, 32, -0.14F, 3.80F, -0.20F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 50, 20, -0.72F, 0.13F, -25.60F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 74, 32, -0.78F, 0.07F, -25.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 81, 32, -0.78F, 0.07F, -22.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 1, 32, 0.85F, 0.30F, -19.80F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 175, 32, 0.92F, 0.37F, -19.95F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 10, 32, -1.65F, 0.40F, -19.70F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 180, 32, -1.45F, 0.63F, -19.85F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 130, 20, -0.52F, -5.65F, -3.45F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 186, 20, -0.58F, -6.00F, -3.52F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 139, 20, -1.18F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 148, 20, 0.76F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 88, 32, -1.24F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 95, 32, 1.10F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 157, 20, -1.22F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 166, 20, 0.74F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 19, 32, -1.30F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 28, 32, 1.14F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

    private static AbstractNightfallWeaponModel build_nfx02_voidbreaker() {
        AbstractNightfallWeaponModel m = new AbstractNightfallWeaponModel(
                "nfx02_voidbreaker", 256, 256,
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nfx02_voidbreaker.png"),
                new ResourceLocation(TheUnseenMod.MOD_ID, "textures/weapon/nfx02_voidbreaker_emissive.png"),
                AbstractNightfallWeaponModel.AnimArchetype.VOID_RIFLE,
                0F, 0.78F, -23.2F,  1.5F, 1.2F, -2.0F,
                0.0F, -3.22F, 0.4F,
                0.0F, -2.4F, 4.7F,  -0.35F, -0.8F, -9.8F,
                0.55F, 0.12F, 0.04F,  0.75F, 0.05F, -0.16F,
                0.86F, 0.31F, -0.19F, -0.33F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 155, 1, -1.25F, -0.55F, -5.60F, 2.50F, 3.10F, 12.00F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 186, 1, -1.36F, 0.15F, -5.00F, 2.72F, 1.85F, 10.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 215, 1, -0.68F, 2.55F, -5.00F, 1.35F, 0.25F, 10.40F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 177, 35, -0.76F, 2.80F, -4.83F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 184, 35, -0.76F, 2.80F, -3.67F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 191, 35, -0.76F, 2.80F, -2.52F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 198, 35, -0.76F, 2.80F, -1.36F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 205, 35, -0.76F, 2.80F, -0.20F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 212, 35, -0.76F, 2.80F, 0.95F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 219, 35, -0.76F, 2.80F, 2.11F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 226, 35, -0.76F, 2.80F, 3.26F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 233, 35, -0.76F, 2.80F, 4.42F, 1.51F, 0.20F, 0.52F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 1, -1.45F, 1.00F, -22.80F, 0.82F, 1.15F, 17.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 40, 1, 0.63F, 1.00F, -22.80F, 0.82F, 1.15F, 17.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 79, 1, -0.52F, -1.10F, -21.80F, 1.04F, 0.82F, 16.50F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 205, 22, -1.62F, -1.20F, -7.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 210, 22, 1.20F, -1.20F, -7.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 133, 35, -1.62F, 2.15F, -7.60F, 3.24F, 0.42F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 215, 22, -1.62F, -1.20F, -12.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 220, 22, 1.20F, -1.20F, -12.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 144, 35, -1.62F, 2.15F, -12.60F, 3.24F, 0.42F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 225, 22, -1.62F, -1.20F, -17.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 230, 22, 1.20F, -1.20F, -17.60F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 155, 35, -1.62F, 2.15F, -17.60F, 3.24F, 0.42F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 235, 22, -1.62F, -1.20F, -21.40F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 240, 22, 1.20F, -1.20F, -21.40F, 0.42F, 3.65F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 166, 35, -1.62F, 2.15F, -21.40F, 3.24F, 0.42F, 0.85F);
        AbstractNightfallWeaponModel.addBox(m.energyCore, 118, 1, -0.55F, 0.20F, -20.50F, 1.10F, 1.10F, 15.20F);
        AbstractNightfallWeaponModel.addBox(m.energyCore, 54, 22, -0.78F, -0.05F, -14.80F, 1.56F, 1.60F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.energyCore, 140, 22, -0.68F, 0.05F, -9.80F, 1.36F, 1.40F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 1, 22, -1.04F, -0.20F, 6.40F, 2.08F, 2.45F, 8.20F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 84, 22, -1.12F, -1.65F, 13.00F, 2.24F, 4.25F, 1.80F);
        AbstractNightfallWeaponModel.addBox(m.bodyGroup, 43, 22, -0.76F, -4.60F, 3.60F, 1.52F, 4.15F, 2.30F);
        AbstractNightfallWeaponModel.addBox(m.trigger, 240, 35, -0.18F, -1.20F, 2.20F, 0.36F, 0.95F, 0.40F);
        AbstractNightfallWeaponModel.addBox(m.boltOrSlide, 106, 22, -1.52F, 1.10F, -3.60F, 3.04F, 0.82F, 4.80F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 95, 22, -0.88F, -3.75F, -4.00F, 1.76F, 3.35F, 2.85F);
        AbstractNightfallWeaponModel.addBox(m.magazine, 151, 22, -0.94F, -3.15F, -3.50F, 1.88F, 2.15F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 125, 22, -0.55F, 2.98F, -1.60F, 1.10F, 0.55F, 4.40F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 26, 22, -0.68F, 3.43F, -2.20F, 1.36F, 1.36F, 5.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 23, 35, -0.88F, 3.23F, -3.30F, 1.76F, 1.76F, 1.20F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 91, 35, -0.78F, 3.33F, 2.80F, 1.56F, 1.56F, 1.00F);
        AbstractNightfallWeaponModel.addBox(m.opticScope, 98, 35, -0.66F, 3.45F, -3.42F, 1.32F, 1.32F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 1, 35, -0.70F, 2.98F, -0.80F, 1.40F, 0.45F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 68, 35, -0.78F, 3.43F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 75, 35, 0.56F, 3.43F, -0.70F, 0.22F, 1.25F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 82, 35, -0.78F, 4.53F, -0.70F, 1.56F, 0.22F, 1.40F);
        AbstractNightfallWeaponModel.addBox(m.opticReflex, 245, 35, -0.14F, 3.90F, -0.20F, 0.28F, 0.28F, 0.15F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 69, 22, -0.72F, 0.06F, -27.60F, 1.44F, 1.44F, 4.90F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 105, 35, -0.78F, 0.00F, -27.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelSuppressor, 112, 35, -0.78F, 0.00F, -24.00F, 1.56F, 1.56F, 0.60F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 32, 35, 0.85F, 0.23F, -21.80F, 0.85F, 0.85F, 2.80F);
        AbstractNightfallWeaponModel.addBox(m.barrelFlashlight, 250, 35, 0.92F, 0.30F, -21.95F, 0.71F, 0.71F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 41, 35, -1.65F, 0.33F, -21.70F, 0.82F, 0.72F, 2.40F);
        AbstractNightfallWeaponModel.addBox(m.barrelLaser, 1, 40, -1.45F, 0.56F, -21.85F, 0.28F, 0.28F, 0.20F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 160, 22, -0.52F, -5.95F, -3.50F, 1.04F, 2.40F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.extMag, 12, 35, -0.58F, -6.30F, -3.57F, 1.16F, 0.40F, 2.04F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 169, 22, -1.18F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 178, 22, 0.76F, 0.50F, -2.50F, 0.42F, 1.10F, 2.60F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 119, 35, -1.24F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreEnergy, 126, 35, 1.10F, 0.80F, -2.15F, 0.14F, 0.50F, 1.90F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 187, 22, -1.22F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 196, 22, 0.74F, 0.40F, -2.70F, 0.48F, 1.30F, 3.00F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 50, 35, -1.30F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        AbstractNightfallWeaponModel.addBox(m.coreAntiP, 59, 35, 1.14F, 0.75F, -2.30F, 0.16F, 0.60F, 2.20F);
        return m;
    }

}
