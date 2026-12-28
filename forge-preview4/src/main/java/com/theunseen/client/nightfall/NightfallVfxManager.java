package com.theunseen.client.nightfall;

import com.theunseen.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Lightweight client shooting VFX: muzzle smoke wisps & directional brass/energy eject sparks.
 * Strictly obeys ModConfig.getNightfallVfxLevel() (FULL / REDUCED / MINIMAL).
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallVfxManager {

    private NightfallVfxManager() {
    }

    public static void spawnShotEffects(boolean suppressed, boolean energyWeapon) {
        if (!ModConfig.isNightfallVfxEnabled()) {
            return;
        }
        int lvl = ModConfig.getNightfallVfxLevelIndex();
        if (lvl >= 2) {
            return; // MINIMAL: skip smoke/spark particles
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        Vector3d look = mc.player.getLookAngle();
        Vector3d right = look.cross(new Vector3d(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() > 0.001D) {
            right = right.normalize();
        }
        double mx = mc.player.getX() + look.x * 0.95D + right.x * 0.20D;
        double my = mc.player.getEyeY() - 0.14D + look.y * 0.95D;
        double mz = mc.player.getZ() + look.z * 0.95D + right.z * 0.20D;

        if (!suppressed) {
            mc.level.addParticle(energyWeapon ? ParticleTypes.END_ROD : ParticleTypes.SMOKE,
                    mx, my, mz, look.x * 0.08D, 0.025D, look.z * 0.08D);
            if (lvl == 0) {
                mc.level.addParticle(ParticleTypes.SMOKE,
                        mx, my, mz, look.x * 0.04D + (mc.level.random.nextDouble() - 0.5D) * 0.03D,
                        0.04D, look.z * 0.04D + (mc.level.random.nextDouble() - 0.5D) * 0.03D);
            }
        }
        // Brass/energy ejection cue to the right
        if (lvl == 0 && !energyWeapon) {
            double ex = mc.player.getX() + look.x * 0.45D + right.x * 0.34D;
            double ey = mc.player.getEyeY() - 0.18D;
            double ez = mc.player.getZ() + look.z * 0.45D + right.z * 0.34D;
            mc.level.addParticle(ParticleTypes.CRIT, ex, ey, ez, right.x * 0.16D, 0.12D, right.z * 0.16D);
        }
    }
}
