package com.theunseen.client.nightfall;

import com.theunseen.network.packet.NightfallEffectCuePacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Pure client-side transient state for Project NIGHTFALL 2.0 weapons, animations,
 * reload progress sync, hitmarkers, camera recoil, and thermal visor.
 * Always reset on disconnect / world unload.
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallClientState {

    public static int animType = 0;
    public static int animTicks = 0;
    public static int animMaxTicks = 1;

    // Independent recoil spring & camera kick
    public static float recoilKick = 0.0F;
    public static float prevRecoilKick = 0.0F;
    public static float recoilVel = 0.0F;
    public static float cameraRecoilRemaining = 0.0F;
    public static float cameraRecoilRoll = 0.0F;

    // Smooth ADS & inertia sway
    public static float adsProgress = 0.0F;
    public static float prevAdsProgress = 0.0F;
    public static float swayYaw = 0.0F;
    public static float swayPitch = 0.0F;
    public static float lastYaw = 0.0F;
    public static float lastPitch = 0.0F;

    // Shoot flash, dynamic light pulse & hitmarker
    public static int muzzleFlashTicks = 0;
    public static int muzzleLightPulseTicks = 0;
    public static int hitmarkerTicks = 0;
    public static boolean hitmarkerWeak = false;
    public static float bobPhase = 0.0F;
    public static float sprintBlend = 0.0F;
    public static float prevSprintBlend = 0.0F;

    // Server-synced reload progress (never diverges from server!)
    public static boolean reloading = false;
    public static int reloadTicksLeft = 0;
    public static int reloadTotalTicks = 1;

    // Equip/swap & fire gating
    public static boolean thermalActive = false;
    public static int clientFireCooldown = 0;
    public static String lastHeldWeaponId = "";
    public static boolean wasSprinting = false;
    public static float spreadBloom = 0.0F;

    private NightfallClientState() {
    }

    public static void triggerCue(int type, float kick, int durationTicks) {
        switch (type) {
            case NightfallEffectCuePacket.ANIM_HITMARKER:
                hitmarkerTicks = Math.max(4, durationTicks);
                hitmarkerWeak = false;
                return;
            case NightfallEffectCuePacket.ANIM_HITMARKER_WEAK:
                hitmarkerTicks = Math.max(5, durationTicks);
                hitmarkerWeak = true;
                return;
            case NightfallEffectCuePacket.ANIM_RELOAD:
            case NightfallEffectCuePacket.ANIM_EMPTY_RELOAD:
                reloading = true;
                reloadTotalTicks = Math.max(1, durationTicks);
                reloadTicksLeft = reloadTotalTicks;
                break;
            case NightfallEffectCuePacket.ANIM_RELOAD_CANCEL:
                reloading = false;
                reloadTicksLeft = 0;
                animType = 0;
                animTicks = 0;
                return;
            case NightfallEffectCuePacket.ANIM_RELOAD_DONE:
                reloading = false;
                reloadTicksLeft = 0;
                break;
            case NightfallEffectCuePacket.ANIM_FIRE:
                if (kick > 0.0F) {
                    recoilKick = Math.min(5.0F, recoilKick + kick);
                    cameraRecoilRemaining = Math.min(8.0F, cameraRecoilRemaining + kick * 0.72F);
                    spreadBloom = Math.min(1.0F, spreadBloom + 0.35F);
                    muzzleFlashTicks = 2;
                    muzzleLightPulseTicks = 2;
                }
                break;
            default:
                break;
        }
        animType = type;
        animMaxTicks = Math.max(1, durationTicks);
        animTicks = animMaxTicks;
    }

    public static float getReloadProgress(float partialTicks) {
        if (!reloading || reloadTotalTicks <= 0) {
            return 0.0F;
        }
        float left = Math.max(0.0F, reloadTicksLeft - partialTicks);
        return Math.max(0.0F, Math.min(1.0F, 1.0F - left / (float) reloadTotalTicks));
    }

    public static void reset() {
        animType = 0;
        animTicks = 0;
        animMaxTicks = 1;
        recoilKick = 0.0F;
        prevRecoilKick = 0.0F;
        recoilVel = 0.0F;
        cameraRecoilRemaining = 0.0F;
        cameraRecoilRoll = 0.0F;
        adsProgress = 0.0F;
        prevAdsProgress = 0.0F;
        swayYaw = 0.0F;
        swayPitch = 0.0F;
        muzzleFlashTicks = 0;
        muzzleLightPulseTicks = 0;
        hitmarkerTicks = 0;
        hitmarkerWeak = false;
        bobPhase = 0.0F;
        sprintBlend = 0.0F;
        prevSprintBlend = 0.0F;
        reloading = false;
        reloadTicksLeft = 0;
        reloadTotalTicks = 1;
        thermalActive = false;
        clientFireCooldown = 0;
        lastHeldWeaponId = "";
        wasSprinting = false;
        spreadBloom = 0.0F;
    }
}
