package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.init.ModBlocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player Sanity system (0..100) for The Unseen 1.1.0.
 * Stored strictly by UUID in runtime map and persisted in player NBT across death/respawn/relog.
 * Updated every 20 ticks (zero per-tick overhead).
 */
public final class SanityManager {

    private static final String NBT_SANITY = "TheUnseenSanity";
    private static final Map<UUID, Float> SANITY_CACHE = new ConcurrentHashMap<UUID, Float>();

    private SanityManager() {
    }

    public static float getSanity(@Nullable ServerPlayerEntity player) {
        if (player == null) {
            return 100.0F;
        }
        return SANITY_CACHE.computeIfAbsent(player.getUUID(), id -> loadSanity(player));
    }

    public static float getSanityById(@Nullable UUID playerId) {
        if (playerId == null) {
            return 100.0F;
        }
        Float val = SANITY_CACHE.get(playerId);
        return (val != null && Float.isFinite(val)) ? MathHelper.clamp(val, 0.0F, 100.0F) : 100.0F;
    }

    public static void setSanity(@Nullable ServerPlayerEntity player, float value) {
        if (player == null) {
            return;
        }
        float clamped = Float.isFinite(value) ? MathHelper.clamp(value, 0.0F, 100.0F) : 100.0F;
        SANITY_CACHE.put(player.getUUID(), clamped);
        player.getPersistentData().putFloat(NBT_SANITY, clamped);
    }

    public static void adjustSanity(@Nullable ServerPlayerEntity player, float delta) {
        if (player == null || !Float.isFinite(delta)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        float current = getSanity(player);
        setSanity(player, current + delta);
    }

    public static void tickPlayer20(ServerPlayerEntity player, ServerWorld world, int effectiveDay) {
        if (player == null || world == null || !player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            adjustSanity(player, 1.5F);
            return;
        }

        HorrorWorldData data = HorrorWorldData.get(world);
        if (data.isCurseCleared()) {
            adjustSanity(player, 2.0F);
            return;
        }

        float delta = 0.0F;
        BlockPos pos = player.blockPosition();
        int blockLight = world.getBrightness(LightType.BLOCK, pos);
        int effLight = HorrorEventHandler.getEffectiveLightLevel(world, player);
        boolean inNightmare = NightmareRealmManager.isInNightmareRealm(player);
        boolean isNight = world.isNight();

        // Drain factors
        if (inNightmare || data.isParkourActive()) {
            delta -= 1.15F;
        } else {
            if (effLight <= 4) {
                delta -= (world.canSeeSky(pos) ? 0.35F : 0.65F);
            } else if (isNight && effLight <= 7) {
                delta -= 0.25F;
            }
            if (effectiveDay >= 10 && isNight) {
                delta -= 0.22F;
            }
            if (effectiveDay >= 15) {
                delta -= 0.30F;
            }
            if (data.getAnomalousWeatherType() != 0) {
                delta -= 0.32F;
            }
            if (ISeeYouTracker.isActiveFor(player.getUUID())) {
                delta -= 1.40F;
            }
        }

        // Nearby horrors drain sanity (throttled every 20 ticks, bounded AABB)
        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(18.0D);
        int nearbyHorrors = world.getEntitiesOfClass(
                net.minecraft.entity.monster.MonsterEntity.class,
                box,
                e -> e.isAlive() && HorrorEventHandler.isHorrorEntity(e)
        ).size();
        if (nearbyHorrors > 0) {
            delta -= Math.min(2.2F, nearbyHorrors * 0.55F);
        }

        // Recovery factors: bright daylight or safe light near Ward Totem / Campfire
        if (!inNightmare && !data.isParkourActive()) {
            if (!isNight && world.canSeeSky(pos) && effLight >= 12) {
                delta += 0.90F;
            } else if (blockLight >= 11) {
                delta += 0.25F;
            }
            // Use the same clock as the server tick dispatcher.
            if (world.getServer().overworld().getGameTime() % 40 == 0 && isNearWardTotem(world, pos)) {
                delta += 1.25F;
            }
        }

        if (Math.abs(delta) > 0.001F) {
            float intensity = (float) MathHelper.clamp(ModConfig.getHorrorIntensity(), 0.2D, 1.5D);
            float scaledDelta = (delta < 0.0F) ? (delta * intensity) : delta;
            if (scaledDelta < 0.0F && com.theunseen.nightfall.armor.NightfallArmorTickHandler.getFullSetTier(player) == 3) {
                scaledDelta *= 0.40F;
            }
            adjustSanity(player, scaledDelta);
        }
    }

    private static boolean isNearWardTotem(ServerWorld world, BlockPos center) {
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = -6; dy <= 6; dy++) {
                    if (dx * dx + dy * dy + dz * dz > 36) continue;
                    m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (world.isLoaded(m) && world.getBlockState(m).is(ModBlocks.WARD_TOTEM.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static float loadSanity(ServerPlayerEntity player) {
        CompoundNBT root = player.getPersistentData();
        if (root.contains(NBT_SANITY)) {
            float raw = root.getFloat(NBT_SANITY);
            return Float.isFinite(raw) ? MathHelper.clamp(raw, 0.0F, 100.0F) : 100.0F;
        }
        return 100.0F;
    }

    public static void copyPersistentData(@Nullable ServerPlayerEntity oldPlayer, @Nullable ServerPlayerEntity newPlayer) {
        if (oldPlayer == null || newPlayer == null) {
            return;
        }
        float val = getSanity(oldPlayer);
        // Respawning grants slight mercy (never leave at 0)
        float restored = Math.max(35.0F, val);
        setSanity(newPlayer, restored);
    }

    public static void saveAndClearPlayer(@Nullable ServerPlayerEntity player) {
        if (player != null) {
            Float val = SANITY_CACHE.remove(player.getUUID());
            if (val != null && Float.isFinite(val)) {
                player.getPersistentData().putFloat(NBT_SANITY, MathHelper.clamp(val, 0.0F, 100.0F));
            }
        }
    }

    public static void clearPlayer(@Nullable UUID playerId) {
        if (playerId != null) {
            SANITY_CACHE.remove(playerId);
        }
    }

    public static void clearAll() {
        SANITY_CACHE.clear();
    }
}
