package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

public final class ModGameRules {

    public static GameRules.RuleKey<GameRules.BooleanValue> DO_UNSEEN_SPAWNING;
    public static GameRules.RuleKey<GameRules.BooleanValue> DO_UNSEEN_WORLD_CHANGES;
    public static GameRules.RuleKey<GameRules.BooleanValue> UNSEEN_NIGHTMARE_COUNTDOWN;

    private static boolean registered = false;
    @Nullable
    private static Method booleanCreateMethod;

    private ModGameRules() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        GameRules.RuleType<GameRules.BooleanValue> spawnRule = createBooleanRule(true);
        GameRules.RuleType<GameRules.BooleanValue> worldChangeRule = createBooleanRule(true);
        GameRules.RuleType<GameRules.BooleanValue> countdownRule = createBooleanRule(true);

        if (spawnRule != null) {
            DO_UNSEEN_SPAWNING = GameRules.register(
                    "doUnseenSpawning",
                    GameRules.Category.SPAWNING,
                    spawnRule
            );
        }
        if (worldChangeRule != null) {
            DO_UNSEEN_WORLD_CHANGES = GameRules.register(
                    "doUnseenWorldChanges",
                    GameRules.Category.MOBS,
                    worldChangeRule
            );
        }
        if (countdownRule != null) {
            UNSEEN_NIGHTMARE_COUNTDOWN = GameRules.register(
                    "unseenNightmareCountdown",
                    GameRules.Category.MISC,
                    countdownRule
            );
        }
        registered = true;
        TheUnseenMod.LOGGER.info(
                "Registered custom GameRules: doUnseenSpawning={}, doUnseenWorldChanges={}, unseenNightmareCountdown={}",
                DO_UNSEEN_SPAWNING != null,
                DO_UNSEEN_WORLD_CHANGES != null,
                UNSEEN_NIGHTMARE_COUNTDOWN != null
        );
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static GameRules.RuleType<GameRules.BooleanValue> createBooleanRule(boolean defaultValue) {
        try {
            if (booleanCreateMethod == null) {
                booleanCreateMethod = ObfuscationReflectionHelper.findMethod(
                        GameRules.BooleanValue.class,
                        "func_223568_b",
                        boolean.class
                );
                booleanCreateMethod.setAccessible(true);
            }
            return (GameRules.RuleType<GameRules.BooleanValue>) booleanCreateMethod.invoke(null, defaultValue);
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.error("Failed to create BooleanValue GameRule type (default={})", defaultValue, t);
            return null;
        }
    }

    public static boolean canUnseenSpawn(@Nullable World world) {
        if (world == null || DO_UNSEEN_SPAWNING == null) {
            return true;
        }
        return world.getGameRules().getBoolean(DO_UNSEEN_SPAWNING);
    }

    public static boolean canModifyWorld(@Nullable World world) {
        if (world == null || DO_UNSEEN_WORLD_CHANGES == null) {
            return true;
        }
        return world.getGameRules().getBoolean(DO_UNSEEN_WORLD_CHANGES);
    }

    public static boolean isCountdownEnabled(@Nullable World world) {
        if (world == null || UNSEEN_NIGHTMARE_COUNTDOWN == null) {
            return true;
        }
        return world.getGameRules().getBoolean(UNSEEN_NIGHTMARE_COUNTDOWN);
    }
}
