package com.theunseen.config;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

public final class ModConfig {

    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.BooleanValue FAST_MODE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WINDOW_TITLE_HIJACK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FULL_SCREEN_SCREAMER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_JUMPSCARE_OVERLAYS;
    public static final ForgeConfigSpec.BooleanValue BLOCK_PAUSE_DURING_SCREAMER;
    public static final ForgeConfigSpec.DoubleValue JUMPSCARE_VOLUME;
    public static final ForgeConfigSpec.DoubleValue AMBIENT_VOLUME;
    public static final ForgeConfigSpec.DoubleValue HORROR_INTENSITY;
    public static final ForgeConfigSpec.IntValue MAX_HORRORS_PER_PLAYER;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ALLOWED_DIMENSIONS;
    public static final ForgeConfigSpec.BooleanValue DISABLE_POST_SHADERS;
    public static final ForgeConfigSpec.BooleanValue ALLOW_WORLD_INTERACTIONS;
    public static final ForgeConfigSpec.IntValue NIGHTMARE_DAY_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DAILY_FRENZIED_MONSTERS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CINEMATIC_SEQUENCES;
    public static final ForgeConfigSpec.BooleanValue PHOTOSENSITIVITY_SAFE_MODE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CUSTOM_MENUS;
    public static final ForgeConfigSpec.BooleanValue DISABLE_MENU_FLICKER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VOICECHAT_INTEGRATION;
    public static final ForgeConfigSpec.BooleanValue DISABLE_CAMERA_SHAKE;
    public static final ForgeConfigSpec.BooleanValue DISABLE_VISUAL_DISTORTIONS;
    public static final ForgeConfigSpec.ConfigValue<String> HORROR_DIFFICULTY_PRESET;
    public static final ForgeConfigSpec.ConfigValue<String> DEFAULT_MENU_ENVIRONMENT;
    public static final ForgeConfigSpec.DoubleValue EVENT_FREQUENCY_MULTIPLIER;

    // Project Nightfall config
    public static final ForgeConfigSpec.BooleanValue ENABLE_GRENADE_BLOCK_DAMAGE;
    public static final ForgeConfigSpec.IntValue MAX_ACTIVE_NIGHTFALL_PROJECTILES;
    public static final ForgeConfigSpec.DoubleValue WEAPON_RECOIL_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_NIGHTFALL_VFX;
    public static final ForgeConfigSpec.ConfigValue<String> NIGHTFALL_VFX_LEVEL;
    public static final ForgeConfigSpec.ConfigValue<String> NIGHTFALL_CROSSHAIR_STYLE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("The Unseen: 20 Days - General Horror Configuration")
                .push("general");

        FAST_MODE = builder
                .comment("Fast pacing mode: Day 15 nightmare starts on Day 3, Day 20 parkour starts on Day 5, and early events are compressed proportionally.")
                .define("fastMode", false);

        ENABLE_WINDOW_TITLE_HIJACK = builder
                .comment("Allow the mod to temporarily change the Minecraft window title during the Day 15+ nightmare.")
                .define("enableWindowTitleHijack", true);

        ENABLE_FULL_SCREEN_SCREAMER = builder
                .comment("Allow the 2D full-screen screamer overlay flash during ambushes and parkour falls.")
                .define("enableFullScreenScreamer", true);

        ENABLE_JUMPSCARE_OVERLAYS = builder
                .comment("Streamer Mode toggle: disable sudden jumpscare overlay flashes while keeping gameplay intact.")
                .define("enableJumpscareOverlays", true);

        BLOCK_PAUSE_DURING_SCREAMER = builder
                .comment("Prevent opening the Pause Menu (ESC) during the brief full-screen screamer flash (disable for Streamer Mode).")
                .define("blockPauseDuringScreamer", true);

        JUMPSCARE_VOLUME = builder
                .comment("Volume multiplier for jumpscare sounds (0.0 = muted, 1.0 = default, 2.0 = amplified).")
                .defineInRange("jumpscareVolume", 1.0D, 0.0D, 2.0D);

        AMBIENT_VOLUME = builder
                .comment("Separate volume multiplier for atmospheric ambient loops (0.0 = muted, 1.0 = default, 2.0 = amplified).")
                .defineInRange("ambientVolume", 1.0D, 0.0D, 2.0D);

        HORROR_INTENSITY = builder
                .comment("Visual horror intensity multiplier for vignette, fog, glitch, and camera shake (0.0 = minimal, 1.0 = default, 1.5 = extreme).")
                .defineInRange("horrorIntensity", 1.0D, 0.0D, 1.5D);

        MAX_HORRORS_PER_PLAYER = builder
                .comment("Maximum active horror entities (Unseen + Frenzied) allowed near each player (1-8).")
                .defineInRange("maxHorrorsPerPlayer", 3, 1, 8);

        ALLOWED_DIMENSIONS = builder
                .comment("List of dimension registry IDs where horror spawns and events may occur (empty list allows all dimensions).")
                .defineList(
                        "allowedDimensions",
                        Arrays.asList("minecraft:overworld", "theunseen:nightmare_realm"),
                        o -> o instanceof String && ResourceLocation.tryParse((String) o) != null
                );

        DISABLE_POST_SHADERS = builder
                .comment("Force shaderless compatibility mode (disables GLSL post-processing shaders and uses clean 2D overlays).")
                .define("disablePostShaders", false);

        ALLOW_WORLD_INTERACTIONS = builder
                .comment("Allow monsters to break doors/glass, extinguish torches, place signs, and corrupt terrain.")
                .define("allowWorldInteractions", true);

        NIGHTMARE_DAY_INTERVAL = builder
                .comment("Day number when the Nightmare phase begins (default: 15).")
                .defineInRange("nightmareDayInterval", 15, 3, 60);

        ENABLE_DAILY_FRENZIED_MONSTERS = builder
                .comment("Spawn terrifying Frenzied monsters every day that rush at light speed if they see or hear you.")
                .define("enableDailyFrenziedMonsters", true);

        ENABLE_CINEMATIC_SEQUENCES = builder
                .comment("Enable multi-phase choreographed horror sequences (Bedside Nightmare, Cabin Siege, Subterranean Echoes, Container Eyes).")
                .define("enableCinematicSequences", true);

        PHOTOSENSITIVITY_SAFE_MODE = builder
                .comment("Reduce rapid screen flashes and intense jitter for photosensitivity and streaming safety.")
                .define("photosensitivitySafeMode", false);

        ENABLE_CUSTOM_MENUS = builder
                .comment("Enable The Unseen cinematic horror main menu, loading screen, pause menu, and death screen.")
                .define("enableCustomMenus", true);

        DISABLE_MENU_FLICKER = builder
                .comment("Disable flickering visual anomalies, twitching, and glitch strips on horror menus and overlays.")
                .define("disableMenuFlicker", false);

        ENABLE_VOICECHAT_INTEGRATION = builder
                .comment("Server opt-in only. Each player must also explicitly consent for the current connection.")
                .define("enableVoicechatIntegrationV2", false);

        DISABLE_CAMERA_SHAKE = builder
                .comment("Disable camera shake and trauma jitter effects during horror events.")
                .define("disableCameraShake", false);

        DISABLE_VISUAL_DISTORTIONS = builder
                .comment("Disable post-processing glitch shader and 2D screen distortion overlays.")
                .define("disableVisualDistortions", false);

        HORROR_DIFFICULTY_PRESET = builder
                .comment("Behavioral horror difficulty: ATMOSPHERIC, NORMAL, NIGHTMARE, or UNSEEN (legacy aliases MILD/STANDARD accepted).")
                .define("horrorDifficultyPreset", "NORMAL");

        DEFAULT_MENU_ENVIRONMENT = builder
                .comment("Default main menu environment: AUTO, ASHEN_WOODS, BLOOD_MOON_RUINS, EYE_ABYSS, NIGHTMARE_SANCTUM, or CURSED_CATHEDRAL.")
                .define("defaultMenuEnvironment", "AUTO");

        EVENT_FREQUENCY_MULTIPLIER = builder
                .comment("Multiplier for horror event frequency (higher = more frequent events, 1.0 = default).")
                .defineInRange("eventFrequencyMultiplier", 1.0D, 0.1D, 5.0D);

        ENABLE_GRENADE_BLOCK_DAMAGE = builder
                .comment("Project Nightfall: allow Frag grenades to destroy blocks (default false to protect player bases).")
                .define("enableGrenadeBlockDamage", false);

        MAX_ACTIVE_NIGHTFALL_PROJECTILES = builder
                .comment("Project Nightfall: maximum simultaneous active projectiles server-wide (8-256).")
                .defineInRange("maxActiveNightfallProjectiles", 64, 8, 256);

        WEAPON_RECOIL_MULTIPLIER = builder
                .comment("Project Nightfall: procedural weapon recoil & camera kick multiplier (0.0-2.0).")
                .defineInRange("weaponRecoilMultiplier", 1.0D, 0.0D, 2.0D);

        ENABLE_NIGHTFALL_VFX = builder
                .comment("Project Nightfall: enable muzzle flashes, tracers, and detector visual effects.")
                .define("enableNightfallVfx", true);

        NIGHTFALL_VFX_LEVEL = builder
                .comment("Project Nightfall: shooting VFX level: FULL, REDUCED, or MINIMAL.")
                .define("nightfallVfxLevel", "FULL");

        NIGHTFALL_CROSSHAIR_STYLE = builder
                .comment("Project Nightfall: weapon crosshair style: DYNAMIC, DOT, TACTICAL, or MINIMAL.")
                .define("nightfallCrosshairStyle", "DYNAMIC");

        builder.pop();
        COMMON_SPEC = builder.build();
    }

    private ModConfig() {
    }

    public static boolean isFastMode() {
        return COMMON_SPEC.isLoaded() && FAST_MODE.get();
    }

    public static boolean isWindowTitleHijackEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_WINDOW_TITLE_HIJACK.get();
    }

    public static boolean isFullScreenScreamerEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_FULL_SCREEN_SCREAMER.get();
    }

    public static boolean isJumpscareOverlaysEnabled() {
        return isFullScreenScreamerEnabled()
                && (!COMMON_SPEC.isLoaded() || ENABLE_JUMPSCARE_OVERLAYS.get());
    }

    public static boolean isBlockPauseDuringScreamerEnabled() {
        return !COMMON_SPEC.isLoaded() || BLOCK_PAUSE_DURING_SCREAMER.get();
    }

    public static double getJumpscareVolume() {
        if (!COMMON_SPEC.isLoaded()) {
            return 1.0D;
        }
        Double raw = JUMPSCARE_VOLUME.get();
        if (raw == null || !Double.isFinite(raw)) {
            return 1.0D;
        }
        return Math.max(0.0D, Math.min(2.0D, raw));
    }

    public static double getAmbientVolume() {
        if (!COMMON_SPEC.isLoaded()) {
            return 1.0D;
        }
        Double raw = AMBIENT_VOLUME.get();
        if (raw == null || !Double.isFinite(raw)) {
            return 1.0D;
        }
        return Math.max(0.0D, Math.min(2.0D, raw));
    }

    public static double getHorrorIntensity() {
        if (!COMMON_SPEC.isLoaded()) {
            return 1.0D;
        }
        Double raw = HORROR_INTENSITY.get();
        if (raw == null || !Double.isFinite(raw)) {
            return 1.0D;
        }
        return Math.max(0.0D, Math.min(1.5D, raw));
    }

    public static int getMaxHorrorsPerPlayer() {
        if (!COMMON_SPEC.isLoaded()) {
            return 3;
        }
        Integer raw = MAX_HORRORS_PER_PLAYER.get();
        int value = (raw != null) ? raw : 3;
        return Math.max(1, Math.min(8, value));
    }

    public static boolean isDimensionAllowed(@Nullable ResourceLocation dimId) {
        if (dimId == null || !COMMON_SPEC.isLoaded()) {
            return true;
        }
        List<? extends String> list = ALLOWED_DIMENSIONS.get();
        if (list == null || list.isEmpty()) {
            return true;
        }
        String target = dimId.toString();
        for (int i = 0; i < list.size(); i++) {
            String entry = list.get(i);
            if (entry != null && entry.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPostShadersDisabled() {
        return COMMON_SPEC.isLoaded() && DISABLE_POST_SHADERS.get();
    }

    public static boolean isWorldInteractionsAllowed() {
        return !COMMON_SPEC.isLoaded() || ALLOW_WORLD_INTERACTIONS.get();
    }

    public static int getNightmareDayInterval() {
        if (!COMMON_SPEC.isLoaded()) {
            return 15;
        }
        Integer raw = NIGHTMARE_DAY_INTERVAL.get();
        int value = (raw != null) ? raw : 15;
        return Math.max(1, Math.max(3, Math.min(60, value)));
    }

    /**
     * Final parkour/boss day derived consistently from nightmareDayInterval (default: 20).
     */
    public static int getFinalParkourDay() {
        return Math.max(20, getNightmareDayInterval() + 5);
    }

    public static int clampPositiveBound(int bound) {
        return Math.max(1, bound);
    }

    public static void save() {
        if (COMMON_SPEC.isLoaded()) {
            COMMON_SPEC.save();
        }
    }

    public static boolean isDailyFrenziedEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_DAILY_FRENZIED_MONSTERS.get();
    }

    public static boolean isCinematicSequencesEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_CINEMATIC_SEQUENCES.get();
    }

    public static boolean isPhotosensitivitySafeMode() {
        return COMMON_SPEC.isLoaded() && PHOTOSENSITIVITY_SAFE_MODE.get();
    }

    public static boolean isCustomMenusEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_CUSTOM_MENUS.get();
    }

    public static boolean isMenuFlickerDisabled() {
        return COMMON_SPEC.isLoaded() && (DISABLE_MENU_FLICKER.get() || PHOTOSENSITIVITY_SAFE_MODE.get());
    }

    public static boolean isMenuFlickerRawDisabled() {
        return COMMON_SPEC.isLoaded() && DISABLE_MENU_FLICKER.get();
    }

    public static boolean isVoicechatIntegrationEnabled() {
        return COMMON_SPEC.isLoaded() && ENABLE_VOICECHAT_INTEGRATION.get();
    }

    public static boolean isCameraShakeDisabled() {
        return COMMON_SPEC.isLoaded() && (DISABLE_CAMERA_SHAKE.get() || PHOTOSENSITIVITY_SAFE_MODE.get());
    }

    public static boolean isCameraShakeRawDisabled() {
        return COMMON_SPEC.isLoaded() && DISABLE_CAMERA_SHAKE.get();
    }

    public static boolean isVisualDistortionsDisabled() {
        return COMMON_SPEC.isLoaded() && (DISABLE_VISUAL_DISTORTIONS.get() || DISABLE_MENU_FLICKER.get());
    }

    public static boolean isVisualDistortionsRawDisabled() {
        return COMMON_SPEC.isLoaded() && DISABLE_VISUAL_DISTORTIONS.get();
    }

    public static String getHorrorDifficultyPreset() {
        if (!COMMON_SPEC.isLoaded()) {
            return "STANDARD";
        }
        String raw = HORROR_DIFFICULTY_PRESET.get();
        if (raw == null || raw.trim().isEmpty()) {
            return "STANDARD";
        }
        return raw.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public static String getDefaultMenuEnvironment() {
        if (!COMMON_SPEC.isLoaded()) {
            return "AUTO";
        }
        String raw = DEFAULT_MENU_ENVIRONMENT.get();
        if (raw == null || raw.trim().isEmpty()) {
            return "AUTO";
        }
        return raw.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public static void setDefaultMenuEnvironment(String envName) {
        if (!COMMON_SPEC.isLoaded() || envName == null) {
            return;
        }
        String clean = envName.trim().toUpperCase(java.util.Locale.ROOT);
        DEFAULT_MENU_ENVIRONMENT.set(clean);
        save();
    }

    public static double getEventFrequencyMultiplier() {
        if (!COMMON_SPEC.isLoaded()) {
            return 1.0D;
        }
        Double raw = EVENT_FREQUENCY_MULTIPLIER.get();
        if (raw == null || !Double.isFinite(raw)) {
            return 1.0D;
        }
        return Math.max(0.1D, Math.min(5.0D, raw));
    }

    /**
     * Вычисляет эффективный день прогрессии (1..20+) с учётом настройки fastMode.
     * В обычном режиме: day = (worldDayTime / 24000L) + 1.
     * В fastMode: день 1 -> 1, день 2 -> 8, день 3 -> 15 (кошмар), день 4 -> 18, день 5+ -> 20 (паркур).
     */
    public static int getEffectiveDay(long worldDayTime) {
        return com.theunseen.data.CampaignRules.day(worldDayTime, isFastMode());
    }

    /**
     * Переводит желаемый эффективный день (1..20) в реальный номер дня мира (для команды /unseen day).
     */
    public static int toRawWorldDay(int desiredEffectiveDay) {
        return com.theunseen.data.CampaignRules.rawDay(desiredEffectiveDay, isFastMode());
    }

    /**
     * Масштабирует интервал/кулдаун событий с учётом eventFrequencyMultiplier и fastMode.
     */
    public static int scaleCooldownTicks(int baseTicks) {
        int safeBase = Math.max(1, baseTicks);
        double mult = getEventFrequencyMultiplier();
        if (!Double.isFinite(mult) || mult < 0.1D) {
            mult = 1.0D;
        }
        if (isFastMode()) {
            mult *= 1.8D;
        }
        return Math.max(60, (int) Math.round(safeBase / mult));
    }

    public static boolean isGrenadeBlockDamageEnabled() {
        return COMMON_SPEC.isLoaded() && ENABLE_GRENADE_BLOCK_DAMAGE.get();
    }

    public static int getMaxActiveNightfallProjectiles() {
        return COMMON_SPEC.isLoaded() ? Math.max(8, Math.min(256, MAX_ACTIVE_NIGHTFALL_PROJECTILES.get())) : 64;
    }

    public static double getWeaponRecoilMultiplier() {
        if (!COMMON_SPEC.isLoaded()) {
            return 1.0D;
        }
        double v = WEAPON_RECOIL_MULTIPLIER.get();
        return Double.isFinite(v) ? Math.max(0.0D, Math.min(2.0D, v)) : 1.0D;
    }

    public static boolean isNightfallVfxEnabled() {
        return !COMMON_SPEC.isLoaded() || ENABLE_NIGHTFALL_VFX.get();
    }

    public static String getNightfallVfxLevel() {
        if (!COMMON_SPEC.isLoaded()) {
            return "FULL";
        }
        String raw = NIGHTFALL_VFX_LEVEL.get();
        if (raw == null) {
            return "FULL";
        }
        String up = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("REDUCED".equals(up) || "MINIMAL".equals(up)) {
            return up;
        }
        return "FULL";
    }

    public static int getNightfallVfxLevelIndex() {
        String lvl = getNightfallVfxLevel();
        if ("REDUCED".equals(lvl)) {
            return 1;
        }
        if ("MINIMAL".equals(lvl)) {
            return 2;
        }
        return 0;
    }

    public static String getNightfallCrosshairStyle() {
        if (!COMMON_SPEC.isLoaded()) {
            return "DYNAMIC";
        }
        String raw = NIGHTFALL_CROSSHAIR_STYLE.get();
        if (raw == null) {
            return "DYNAMIC";
        }
        String up = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("DOT".equals(up) || "TACTICAL".equals(up) || "MINIMAL".equals(up)) {
            return up;
        }
        return "DYNAMIC";
    }
}
