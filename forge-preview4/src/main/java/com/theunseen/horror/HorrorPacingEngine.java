package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Контекстный 6-фазный ИИ-режиссёр хоррор-пейсинга:
 * CALM -> HERALD -> OBSERVE -> ESCALATION -> CLIMAX -> RECOVERY.
 * - Хранит ТОЛЬКО UUID игроков (без утечек ссылок на Entity/Level).
 * - Управляет бюджетом интенсивности (0..100), глобальным cooldown событий и индивидуальными cooldown сцен.
 * - Запоминает последние 5 сцен по UUID с сохранением в постоянный NBT игрока (включая возрождение).
 */
public final class HorrorPacingEngine {

    private static final int HISTORY_LIMIT = 5;
    private static final String NBT_TENSION_KEY = "TheUnseenPacingTension";
    private static final String NBT_BREATHER_KEY = "TheUnseenPacingBreather";
    private static final String NBT_BUDGET_KEY = "TheUnseenPacingBudget";
    private static final String NBT_GLOBAL_CD_KEY = "TheUnseenPacingGlobalCd";
    private static final String NBT_HISTORY_KEY = "TheUnseenRecentScenes";

    public enum PacingPhase {
        CALM,
        FOREBODING,
        OBSERVATION,
        PARANORMAL,
        PURSUIT,
        CLIMAX,
        RECOVERY
    }

    public enum SceneType {
        STALKER_DISTANT,
        FOOTSTEPS_BEHIND,
        WORLD_ANOMALY,
        MOB_FREEZE,
        FAKE_ADVANCEMENT,
        DISAPPEARING_NOTE,
        HALLUCINATION,
        FORCED_TURN,
        PARANOIA_GASLIGHT,
        BEDSIDE_NIGHTMARE,
        CABIN_SIEGE,
        SUBTERRANEAN_ECHO,
        CONTAINER_STALKER,
        I_SEE_YOU,
        WATCHER_WINDOW,
        CRAWLER_AMBUSH,
        MIMIC_LURE,
        ANOMALOUS_WEATHER,
        SILENCE_DROP
    }

    private static final class PacingState {
        float tension = 0.0F;
        float intensityBudget = 60.0F;
        int breatherTicks = 0;
        int globalEventCooldownTicks = 0;
        int homeDwellTicks = 0;
        int encounterCount = 0;
        int silenceWindowTicks = 0;
        PacingPhase phase = PacingPhase.CALM;
        EnvironmentAnalyzer.ContextSnapshot lastContext = new EnvironmentAnalyzer.ContextSnapshot(
                EnvironmentAnalyzer.ZoneType.OPEN_PLAINS, 15, 15, false, false, true, false,
                0.0F, -1, 0.0F, -1.0F, 0, 0, false, 0, 0.0F,
                null, null, null
        );
        final Deque<SceneType> recentScenes = new ArrayDeque<SceneType>(HISTORY_LIMIT);
        final Map<SceneType, Integer> sceneCooldowns = new EnumMap<SceneType, Integer>(SceneType.class);

        void updatePhase() {
            if (breatherTicks > 0) {
                phase = PacingPhase.RECOVERY;
            } else if (tension >= 85.0F) {
                phase = PacingPhase.CLIMAX;
            } else if (tension >= 68.0F) {
                phase = PacingPhase.PURSUIT;
            } else if (tension >= 50.0F) {
                phase = PacingPhase.PARANORMAL;
            } else if (tension >= 32.0F) {
                phase = PacingPhase.OBSERVATION;
            } else if (tension >= 15.0F) {
                phase = PacingPhase.FOREBODING;
            } else {
                phase = PacingPhase.CALM;
            }
        }

        void saveTo(ServerPlayerEntity player) {
            CompoundNBT root = player.getPersistentData();
            root.putFloat(NBT_TENSION_KEY, Float.isFinite(tension) ? MathHelper.clamp(tension, 0.0F, 100.0F) : 0.0F);
            root.putFloat(NBT_BUDGET_KEY, Float.isFinite(intensityBudget) ? MathHelper.clamp(intensityBudget, 0.0F, 100.0F) : 60.0F);
            root.putInt(NBT_BREATHER_KEY, Math.max(0, Math.min(20 * 300, breatherTicks)));
            root.putInt(NBT_GLOBAL_CD_KEY, Math.max(0, Math.min(20 * 120, globalEventCooldownTicks)));
            ListNBT list = new ListNBT();
            for (SceneType st : recentScenes) {
                list.add(StringNBT.valueOf(st.name()));
            }
            root.put(NBT_HISTORY_KEY, list);
        }

        void loadFrom(ServerPlayerEntity player) {
            CompoundNBT root = player.getPersistentData();
            if (root.contains(NBT_TENSION_KEY)) {
                float raw = root.getFloat(NBT_TENSION_KEY);
                tension = Float.isFinite(raw) ? MathHelper.clamp(raw, 0.0F, 100.0F) : 0.0F;
            }
            if (root.contains(NBT_BUDGET_KEY)) {
                float rawBudget = root.getFloat(NBT_BUDGET_KEY);
                intensityBudget = Float.isFinite(rawBudget) ? MathHelper.clamp(rawBudget, 0.0F, 100.0F) : 60.0F;
            }
            if (root.contains(NBT_BREATHER_KEY)) {
                breatherTicks = Math.max(0, Math.min(20 * 300, root.getInt(NBT_BREATHER_KEY)));
            }
            if (root.contains(NBT_GLOBAL_CD_KEY)) {
                globalEventCooldownTicks = Math.max(0, Math.min(20 * 120, root.getInt(NBT_GLOBAL_CD_KEY)));
            }
            recentScenes.clear();
            if (root.contains(NBT_HISTORY_KEY, Constants.NBT.TAG_LIST)) {
                ListNBT list = root.getList(NBT_HISTORY_KEY, Constants.NBT.TAG_STRING);
                for (int i = 0; i < list.size() && recentScenes.size() < HISTORY_LIMIT; i++) {
                    String name = list.getString(i);
                    try {
                        recentScenes.addLast(SceneType.valueOf(name));
                    } catch (IllegalArgumentException ignored) {
                        // Ignore legacy or removed enum keys safely
                    }
                }
            }
            updatePhase();
        }
    }

    private static final Map<UUID, PacingState> STATES = new ConcurrentHashMap<UUID, PacingState>();

    private HorrorPacingEngine() {
    }

    public static void addGunfireTension(@Nullable UUID playerId, float delta) {
        if (playerId == null || !Float.isFinite(delta) || delta <= 0.0F) {
            return;
        }
        PacingState s = STATES.get(playerId);
        if (s != null) {
            s.tension = MathHelper.clamp(s.tension + Math.min(8.0F, delta), 0.0F, 100.0F);
            s.updatePhase();
        }
    }

    public static float getSceneCost(SceneType scene) {
        if (scene == null) {
            return 15.0F;
        }
        switch (scene) {
            case FOOTSTEPS_BEHIND:
            case FAKE_ADVANCEMENT:
            case DISAPPEARING_NOTE:
            case SUBTERRANEAN_ECHO:
                return 10.0F;
            case WORLD_ANOMALY:
            case MOB_FREEZE:
            case CONTAINER_STALKER:
                return 15.0F;
            case STALKER_DISTANT:
            case HALLUCINATION:
            case PARANOIA_GASLIGHT:
                return 20.0F;
            case FORCED_TURN:
                return 26.0F;
            case BEDSIDE_NIGHTMARE:
                return 34.0F;
            case CABIN_SIEGE:
                return 38.0F;
            case I_SEE_YOU:
                return 42.0F;
            default:
                return 18.0F;
        }
    }

    public static int getSceneCooldownTicks(SceneType scene) {
        if (scene == null) {
            return 20 * 60;
        }
        switch (scene) {
            case BEDSIDE_NIGHTMARE:
            case CABIN_SIEGE:
            case I_SEE_YOU:
                return ModConfig.scaleCooldownTicks(20 * 180);
            case FORCED_TURN:
            case PARANOIA_GASLIGHT:
                return ModConfig.scaleCooldownTicks(20 * 110);
            case STALKER_DISTANT:
            case HALLUCINATION:
                return ModConfig.scaleCooldownTicks(20 * 90);
            default:
                return ModConfig.scaleCooldownTicks(20 * 60);
        }
    }

    private static PacingState getOrCreate(ServerPlayerEntity player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> {
            PacingState s = new PacingState();
            s.loadFrom(player);
            return s;
        });
    }

    public static void copyPersistentData(@Nullable ServerPlayerEntity oldPlayer, @Nullable ServerPlayerEntity newPlayer) {
        if (oldPlayer == null || newPlayer == null) {
            return;
        }
        CompoundNBT oldRoot = oldPlayer.getPersistentData();
        CompoundNBT newRoot = newPlayer.getPersistentData();
        if (oldRoot.contains(NBT_TENSION_KEY)) {
            newRoot.putFloat(NBT_TENSION_KEY, oldRoot.getFloat(NBT_TENSION_KEY));
        }
        if (oldRoot.contains(NBT_BUDGET_KEY)) {
            newRoot.putFloat(NBT_BUDGET_KEY, oldRoot.getFloat(NBT_BUDGET_KEY));
        }
        if (oldRoot.contains(NBT_BREATHER_KEY)) {
            newRoot.putInt(NBT_BREATHER_KEY, oldRoot.getInt(NBT_BREATHER_KEY));
        }
        if (oldRoot.contains(NBT_GLOBAL_CD_KEY)) {
            newRoot.putInt(NBT_GLOBAL_CD_KEY, oldRoot.getInt(NBT_GLOBAL_CD_KEY));
        }
        if (oldRoot.contains(NBT_HISTORY_KEY, Constants.NBT.TAG_LIST)) {
            newRoot.put(NBT_HISTORY_KEY, oldRoot.getList(NBT_HISTORY_KEY, Constants.NBT.TAG_STRING).copy());
        }
        PacingState state = STATES.get(oldPlayer.getUUID());
        if (state != null) {
            state.saveTo(newPlayer);
        }
    }

    public static void clearPlayer(@Nullable UUID playerId) {
        if (playerId != null) {
            STATES.remove(playerId);
        }
    }

    public static void saveAndClearPlayer(@Nullable ServerPlayerEntity player) {
        if (player != null) {
            PacingState s = STATES.remove(player.getUUID());
            if (s != null) {
                s.saveTo(player);
            }
        }
    }

    public static void clearAll() {
        STATES.clear();
    }

    public static float getTension(UUID playerId) {
        PacingState s = STATES.get(playerId);
        return (s != null && Float.isFinite(s.tension)) ? s.tension : 0.0F;
    }

    public static float getIntensityBudget(UUID playerId) {
        PacingState s = STATES.get(playerId);
        return (s != null && Float.isFinite(s.intensityBudget)) ? s.intensityBudget : 60.0F;
    }

    public static int getGlobalEventCooldownTicks(UUID playerId) {
        PacingState s = STATES.get(playerId);
        return (s != null) ? Math.max(0, s.globalEventCooldownTicks) : 0;
    }

    public static PacingPhase getPhase(UUID playerId) {
        PacingState s = STATES.get(playerId);
        return (s != null) ? s.phase : PacingPhase.CALM;
    }

    public static boolean isInBreather(UUID playerId) {
        PacingState s = STATES.get(playerId);
        return s != null && s.breatherTicks > 0;
    }

    public static EnvironmentAnalyzer.ContextSnapshot getLastContext(ServerPlayerEntity player) {
        return getOrCreate(player).lastContext;
    }

    public static boolean canTriggerScene(UUID playerId, SceneType scene) {
        PacingState s = STATES.get(playerId);
        if (s == null) {
            return true;
        }
        if (s.globalEventCooldownTicks > 0) {
            return false;
        }
        if (s.recentScenes.peekLast() == scene) {
            return false;
        }
        Integer sceneCd = s.sceneCooldowns.get(scene);
        if (sceneCd != null && sceneCd > 0) {
            return false;
        }
        return s.intensityBudget >= getSceneCost(scene);
    }

    public static float getRepeatWeight(UUID playerId, SceneType scene) {
        PacingState s = STATES.get(playerId);
        if (s == null) {
            return 1.0F;
        }
        if (s.recentScenes.peekLast() == scene) {
            return 0.0F;
        }
        Integer sceneCd = s.sceneCooldowns.get(scene);
        if (sceneCd != null && sceneCd > 0) {
            return 0.0F;
        }
        return s.recentScenes.contains(scene) ? 0.25F : 1.0F;
    }

    public static void recordScene(ServerPlayerEntity player, SceneType scene, float tensionDelta, int breatherTicks) {
        if (player == null || scene == null) {
            return;
        }
        PacingState s = getOrCreate(player);
        s.recentScenes.addLast(scene);
        while (s.recentScenes.size() > HISTORY_LIMIT) {
            s.recentScenes.removeFirst();
        }
        if (Float.isFinite(tensionDelta)) {
            s.tension = MathHelper.clamp(s.tension + tensionDelta, 0.0F, 100.0F);
        }
        s.intensityBudget = MathHelper.clamp(s.intensityBudget - getSceneCost(scene), 0.0F, 100.0F);
        s.globalEventCooldownTicks = Math.max(s.globalEventCooldownTicks, 20 * 14);
        s.sceneCooldowns.put(scene, getSceneCooldownTicks(scene));
        if (breatherTicks > 0) {
            s.breatherTicks = Math.max(s.breatherTicks, breatherTicks);
        }
        s.updatePhase();
        s.saveTo(player);
    }

    /**
     * Взвешенный подбор следующей контекстной сцены под окружение игрока с запретом повтора подряд.
     */
    @Nullable
    public static SceneType selectContextualScene(ServerPlayerEntity player,
                                                  EnvironmentAnalyzer.ContextSnapshot ctx,
                                                  int effectiveDay,
                                                  Random random) {
        if (player == null || ctx == null || random == null) {
            return null;
        }
        UUID id = player.getUUID();
        PacingState s = getOrCreate(player);
        if (s.globalEventCooldownTicks > 0) {
            return null;
        }
        List<SceneType> pool = new ArrayList<SceneType>();
        List<Float> weights = new ArrayList<Float>();

        addWeighted(pool, weights, s, id, SceneType.STALKER_DISTANT,
                (ctx.zone == EnvironmentAnalyzer.ZoneType.NIGHT_FOREST || ctx.zone == EnvironmentAnalyzer.ZoneType.OPEN_PLAINS) ? 1.4F : 0.6F);
        addWeighted(pool, weights, s, id, SceneType.SUBTERRANEAN_ECHO,
                (ctx.zone == EnvironmentAnalyzer.ZoneType.DEEP_MINE) ? 2.2F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.CABIN_SIEGE,
                (effectiveDay >= 8 && ctx.isClosedCabin() && ctx.isNight && (ctx.windowCount > 0 || ctx.doorCount > 0)) ? 2.0F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.PARANOIA_GASLIGHT,
                (effectiveDay >= 5 && (ctx.doorCount > 0 || ctx.hasBedNearby)) ? 1.2F : 0.4F);
        addWeighted(pool, weights, s, id, SceneType.FOOTSTEPS_BEHIND, 1.1F);
        addWeighted(pool, weights, s, id, SceneType.FAKE_ADVANCEMENT, (effectiveDay >= 5) ? 0.9F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.HALLUCINATION, (effectiveDay >= 5 && ctx.effectiveLight < 9) ? 1.0F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.WATCHER_WINDOW,
                (effectiveDay >= 8 && (ctx.windowCount > 0 || ctx.zone == EnvironmentAnalyzer.ZoneType.NIGHT_FOREST)) ? 1.5F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.CRAWLER_AMBUSH,
                (effectiveDay >= 4 && ctx.zone == EnvironmentAnalyzer.ZoneType.DEEP_MINE) ? 1.8F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.MIMIC_LURE,
                (effectiveDay >= 11 && ctx.isAlone && ctx.isNight) ? 1.4F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.ANOMALOUS_WEATHER,
                (effectiveDay >= 12 && ctx.isNight && !ctx.isClosedCabin()) ? 0.7F : 0.0F);
        addWeighted(pool, weights, s, id, SceneType.SILENCE_DROP,
                (s.tension >= 45.0F && s.silenceWindowTicks <= 0) ? 0.85F : 0.0F);

        float total = 0.0F;
        for (float w : weights) {
            total += w;
        }
        if (total <= 0.001F) {
            return null;
        }
        float pick = random.nextFloat() * total;
        float acc = 0.0F;
        for (int i = 0; i < pool.size(); i++) {
            acc += weights.get(i);
            if (pick <= acc) {
                return pool.get(i);
            }
        }
        return pool.get(pool.size() - 1);
    }

    private static void addWeighted(List<SceneType> pool, List<Float> weights, PacingState state,
                                    UUID id, SceneType type, float baseWeight) {
        if (baseWeight <= 0.0F || state.intensityBudget < getSceneCost(type)) {
            return;
        }
        float w = baseWeight * getRepeatWeight(id, type);
        if (w > 0.0F) {
            pool.add(type);
            weights.add(w);
        }
    }

    public static void tickTension(ServerPlayerEntity player, EnvironmentAnalyzer.ContextSnapshot ctx, int effectiveDay) {
        if (player == null || ctx == null) {
            return;
        }
        PacingState s = getOrCreate(player);
        s.lastContext = ctx;

        if (s.breatherTicks > 0) {
            s.breatherTicks = Math.max(0, s.breatherTicks - 20);
        }
        if (s.globalEventCooldownTicks > 0) {
            s.globalEventCooldownTicks = Math.max(0, s.globalEventCooldownTicks - 20);
        }
        if (s.silenceWindowTicks > 0) {
            s.silenceWindowTicks = Math.max(0, s.silenceWindowTicks - 20);
        }
        if (ctx.isClosedCabin()) {
            s.homeDwellTicks = Math.min(20 * 600, s.homeDwellTicks + 20);
        } else {
            s.homeDwellTicks = Math.max(0, s.homeDwellTicks - 10);
        }
        if (!s.sceneCooldowns.isEmpty()) {
            Iterator<Map.Entry<SceneType, Integer>> it = s.sceneCooldowns.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<SceneType, Integer> entry = it.next();
                int next = entry.getValue() - 20;
                if (next <= 0) {
                    it.remove();
                } else {
                    entry.setValue(next);
                }
            }
        }

        // Регенерация бюджета интенсивности (быстрее вне фазы восстановления)
        float budgetRegen = (s.breatherTicks > 0) ? 0.6F : 1.6F;
        if (ModConfig.isFastMode()) {
            budgetRegen *= 1.5F;
        }
        s.intensityBudget = MathHelper.clamp(s.intensityBudget + budgetRegen, 0.0F, 100.0F);

        float delta = 0.0F;
        if (ctx.effectiveLight < 7) {
            delta += 1.0F;
        } else if (!ctx.isNight && ctx.effectiveLight >= 12 && ctx.zone == EnvironmentAnalyzer.ZoneType.OPEN_PLAINS) {
            delta -= 1.3F;
        }

        if (ctx.isNight) {
            delta += 0.65F;
        }
        if (ctx.isAlone) {
            delta += 0.50F;
        }
        switch (ctx.zone) {
            case DEEP_MINE:
                delta += 0.9F + ctx.stoneDensityRatio * 0.45F;
                break;
            case NIGHT_FOREST:
                delta += 0.85F;
                break;
            case ENCLOSED_HOUSE:
                delta += ctx.isNight ? (0.45F + ctx.enclosureRatio * 0.35F) : -0.4F;
                break;
            case OPEN_PLAINS:
                delta += ctx.isNight ? 0.25F : -0.55F;
                break;
        }

        if (effectiveDay >= 15) {
            delta += 0.95F;
        } else if (effectiveDay >= 10) {
            delta += 0.60F;
        } else if (effectiveDay >= 5) {
            delta += 0.25F;
        }
        // Low sanity amplifies perceived tension
        float sanity = SanityManager.getSanity(player);
        if (sanity < 45.0F) {
            delta += (45.0F - sanity) * 0.025F;
        }
        if (s.homeDwellTicks > 20 * 180 && ctx.isNight) {
            delta += 0.35F;
        }

        // Стелс на Shift замедляет накопление напряжения на 40%
        if (delta > 0.0F) {
            delta *= ctx.stealthMultiplier;
            if (ModConfig.isFastMode()) {
                delta *= 1.4F;
            }
        }

        s.tension = MathHelper.clamp(s.tension + delta, 0.0F, 100.0F);
        s.updatePhase();
        if (player.tickCount % 100 == 0) {
            s.saveTo(player);
        }
    }

    public static String formatStatus(ServerPlayerEntity player) {
        PacingState s = getOrCreate(player);
        EnvironmentAnalyzer.ContextSnapshot ctx = EnvironmentAnalyzer.analyze(player);
        s.lastContext = ctx;
        s.updatePhase();
        StringBuilder hist = new StringBuilder();
        for (SceneType st : s.recentScenes) {
            if (hist.length() > 0) {
                hist.append(" -> ");
            }
            hist.append(st.name());
        }
        if (hist.length() == 0) {
            hist.append("(none)");
        }
        return String.format(
                "Zone: %s | Encl: %.0f%% | Roof: %.0f%% | Win:%d Door:%d Bed:%s | MineDepth:%d | Light:%d/%d (hand:%s) | Stealth:%s(x%.2f) | Phase:%s | Tension:%.1f/100 | Budget:%.0f/100 | GlobalCD:%dt | Breather:%dt | Last5: %s",
                ctx.zone.name(),
                ctx.enclosureRatio * 100.0F,
                ctx.roofCoverage * 100.0F,
                ctx.windowCount,
                ctx.doorCount,
                ctx.hasBedNearby ? "Y" : "N",
                ctx.mineDepth,
                ctx.ambientLight,
                ctx.effectiveLight,
                ctx.holdingLight ? "Y" : "N",
                ctx.isCrouching ? "CROUCH" : "NORMAL",
                ctx.stealthMultiplier,
                s.phase.name(),
                s.tension,
                s.intensityBudget,
                s.globalEventCooldownTicks,
                s.breatherTicks,
                hist.toString()
        );
    }
}
