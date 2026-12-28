package com.theunseen.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientHorrorState {

    public static int currentDay = 1;
    public static boolean iSeeYouActive = false;
    public static float distanceToEntity = 65.0F;
    public static boolean isBehindYouPhase = false;
    public static boolean nightmareActive = false;
    public static boolean parkourActive = false;
    public static int screamerTicks = 0;
    public static int cameraShakeTicks = 0;
    public static int windowTitleMode = 0;
    public static boolean muteVanillaMusic = false;
    public static boolean curseCleared = false;

    public static String parkourFlashText = "";
    public static int parkourFlashTicks = 0;
    public static int screamerVariant = 0; // 0=Unseen, 1=Frenzied, 2=HorrorGod
    public static int screamerVariantTicks = 0;
    public static float prevFrostAlpha = 0.0F;
    public static float currentFrostAlpha = 0.0F;
    public static float unseenFrostProximity = 0.0F;

    // Параметры принудительного поворота камеры (ForcedLookPacket)
    public static boolean forcedLookActive = false;
    public static double forcedLookTargetX = 0.0D;
    public static double forcedLookTargetY = 0.0D;
    public static double forcedLookTargetZ = 0.0D;
    public static int forcedLookRemainingTicks = 0;
    public static int forcedLookTotalTicks = 6;

    // Плавное состояние VFX (виньетка, тряска камеры, помехи)
    public static float prevVignetteAlpha = 0.0F;
    public static float currentVignetteAlpha = 0.0F;
    public static boolean vignetteCrimson = true;
    public static float prevShakeIntensity = 0.0F;
    public static float currentShakeIntensity = 0.0F;
    public static float traumaShake = 0.0F;
    public static float prevGlitchIntensity = 0.0F;
    public static float currentGlitchIntensity = 0.0F;
    public static float glitchBurst = 0.0F;
    public static float nearbyHorrorProximity = 0.0F;
    public static boolean nearbyHorrorIn32Blocks = false;
    public static boolean inNightmareRealm = false;
    public static int nearbyBossPhase = 0;

    // Кинематографичные сигналы (веки сонного паралича, GUI-сталкер, принудительная луна)
    public static int eyelidTicks = 0;
    public static int eyelidMaxTicks = 1;
    public static float eyelidIntensity = 0.0F;
    public static boolean eyelidDampAudio = false;
    public static int guiStalkerForceTicks = 0;
    public static int moonOverrideMode = 0;
    public static int moonOverrideTicks = 0;

    // Отслеживание подмены заголовка окна и reducedDebugInfo в Измерении Кошмара
    public static boolean windowTitleHijacked = false;
    public static int appliedTitleMode = 0;
    public static boolean savedDebugInfoCaptured = false;
    public static boolean savedReducedDebugInfo = false;

    // v1.1.0 Sanity, Horror Journal, Endings, NG+, Weather Anomaly & Sound Silence Window
    public static float sanity = 100.0F;
    public static long journalUnlockedMask = 0L;
    public static int endingUnlockedMask = 0;
    public static int ngPlusCycle = 0;
    public static int weatherAnomalyType = 0; // 0=none, 1=ash, 2=crimson_calm
    public static int silenceWindowTicks = 0;
    public static boolean isInPursuitMusicState = false;

    // Advanced Entity Expansion state
    public static long advancedJournalMask = 0L;
    public static int absoluteSilenceTicks = 0;
    public static float absoluteSilenceStrength = 0.0F;
    public static boolean day21Active = false;
    public static int errorDistortionTicks = 0;

    private ClientHorrorState() {
    }

    public static boolean shouldRenderBloodMoon() {
        if (moonOverrideTicks > 0 && moonOverrideMode == 1) {
            return true;
        }
        return !curseCleared && !parkourActive && currentDay >= 10 && currentDay <= 14;
    }

    public static boolean shouldRenderEyeMoon() {
        if (moonOverrideTicks > 0 && moonOverrideMode == 2) {
            return true;
        }
        return !curseCleared && !parkourActive && currentDay >= 15 && currentDay <= 19;
    }

    public static boolean shouldUseCustomSky() {
        return day21Active || (moonOverrideTicks > 0 && moonOverrideMode == 3) || shouldRenderBloodMoon() || shouldRenderEyeMoon();
    }

    public static boolean isInstrumentAnomalyActive() {
        return nearbyHorrorIn32Blocks
                || shouldRenderBloodMoon()
                || shouldRenderEyeMoon()
                || inNightmareRealm
                || iSeeYouActive
                || parkourActive;
    }

    public static void reset() {
        currentDay = 1;
        iSeeYouActive = false;
        distanceToEntity = 65.0F;
        isBehindYouPhase = false;
        nightmareActive = false;
        parkourActive = false;
        screamerTicks = 0;
        cameraShakeTicks = 0;
        windowTitleMode = 0;
        muteVanillaMusic = false;
        curseCleared = false;
        parkourFlashText = "";
        parkourFlashTicks = 0;
        screamerVariant = 0;
        screamerVariantTicks = 0;
        prevFrostAlpha = 0.0F;
        currentFrostAlpha = 0.0F;
        unseenFrostProximity = 0.0F;
        forcedLookActive = false;
        forcedLookRemainingTicks = 0;
        forcedLookTotalTicks = 6;
        prevVignetteAlpha = 0.0F;
        currentVignetteAlpha = 0.0F;
        vignetteCrimson = true;
        prevShakeIntensity = 0.0F;
        currentShakeIntensity = 0.0F;
        traumaShake = 0.0F;
        prevGlitchIntensity = 0.0F;
        currentGlitchIntensity = 0.0F;
        glitchBurst = 0.0F;
        nearbyHorrorProximity = 0.0F;
        nearbyHorrorIn32Blocks = false;
        inNightmareRealm = false;
        nearbyBossPhase = 0;
        eyelidTicks = 0;
        eyelidMaxTicks = 1;
        eyelidIntensity = 0.0F;
        eyelidDampAudio = false;
        guiStalkerForceTicks = 0;
        moonOverrideMode = 0;
        moonOverrideTicks = 0;
        savedDebugInfoCaptured = false;
        savedReducedDebugInfo = false;
        sanity = 100.0F;
        journalUnlockedMask = 0L;
        endingUnlockedMask = 0;
        ngPlusCycle = 0;
        weatherAnomalyType = 0;
        silenceWindowTicks = 0;
        isInPursuitMusicState = false;
        advancedJournalMask = 0L;
        absoluteSilenceTicks = 0;
        absoluteSilenceStrength = 0.0F;
        day21Active = false;
        errorDistortionTicks = 0;
    }
}
