package com.theunseen.horror;

import com.theunseen.config.HorrorDifficulty;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.FalseAwakeningManager;
import com.theunseen.entity.ErrorEntity;
import com.theunseen.entity.ThousandEyesEntity;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Formal registry of 20 distinct atmospheric paranormal events.
 * Every event has explicit day/environment conditions, per-player cooldowns,
 * clean duration, and non-destructive teardown (zero OS/save/world griefing).
 */
public final class ParanormalEventDirector {

    public enum EventId {
        WALL_FOOTSTEPS(1),
        WINDOW_KNOCK(2),
        TREE_SILHOUETTE(3),
        UNKNOWN_PICKAXE(4),
        CEILING_CREAK(5),
        QUIET_BREATHING(6),
        FALSE_SECOND_PLAYER_STEPS(7),
        VANISHING_SILHOUETTE(8),
        CAVE_WHISPER(9),
        LIGHT_DISTORTION(10),
        ILLUSION_EYES(11),
        ABNORMAL_FOG(12),
        BLOOD_MOON_SURGE(13),
        FALSE_AWAKENING_OMEN(14),
        RADIO_INTERFERENCE(15),
        ABANDONED_CRY(16),
        MOVING_SHADOWS(17),
        UNNATURAL_SILENCE(18),
        HORIZON_TITAN(19),
        REALITY_GEOMETRY_GLITCH(20);

        public final int number;

        EventId(int number) {
            this.number = number;
        }

        public static EventId fromNumber(int n) {
            for (EventId id : values()) {
                if (id.number == n) {
                    return id;
                }
            }
            return null;
        }
    }

    private static final Map<UUID, Long> PLAYER_LAST_EVENT_TICK = new ConcurrentHashMap<UUID, Long>();

    private ParanormalEventDirector() {
    }

    public static void clearPlayer(UUID playerId) {
        if (playerId != null) {
            PLAYER_LAST_EVENT_TICK.remove(playerId);
        }
    }

    public static void clearAll() {
        PLAYER_LAST_EVENT_TICK.clear();
    }

    public static boolean tryFireRandom(ServerPlayerEntity player, ServerWorld world, int effectiveDay) {
        if (player == null || world == null || !HorrorEventHandler.isValidHorrorTarget(player)) {
            return false;
        }
        HorrorDifficulty diff = HorrorDifficulty.current();
        long now = world.getGameTime();
        long cd = Math.round(20 * 75 * diff.eventCooldownMultiplier);
        Long prev = PLAYER_LAST_EVENT_TICK.get(player.getUUID());
        if (prev != null && (now - prev) < cd) {
            return false;
        }
        int pick = 1 + world.random.nextInt(EventId.values().length);
        EventId id = EventId.fromNumber(pick);
        if (id == EventId.HORIZON_TITAN && effectiveDay < 17) {
            id = EventId.TREE_SILHOUETTE;
        } else if (id == EventId.REALITY_GEOMETRY_GLITCH && effectiveDay < 13) {
            id = EventId.LIGHT_DISTORTION;
        }
        boolean fired = fireEvent(player, world, id);
        if (fired) {
            PLAYER_LAST_EVENT_TICK.put(player.getUUID(), now);
        }
        return fired;
    }

    public static boolean fireEvent(ServerPlayerEntity player, ServerWorld world, EventId id) {
        if (player == null || world == null || id == null) {
            return false;
        }
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        double ang = world.random.nextDouble() * Math.PI * 2.0D;
        double sx = x + Math.cos(ang) * 9.0D;
        double sz = z + Math.sin(ang) * 9.0D;

        switch (id) {
            case WALL_FOOTSTEPS:
                HorrorEventHandler.playPrivateSound(player, ModSounds.FOOTSTEP_ANOMALY.get(), SoundCategory.AMBIENT, sx, y, sz, 1.1F, 0.85F);
                return true;
            case WINDOW_KNOCK:
                HorrorEventHandler.playPrivateSound(player, ModSounds.CEILING_CLICK.get(), SoundCategory.AMBIENT, sx, y + 1.4D, sz, 1.25F, 0.72F);
                return true;
            case TREE_SILHOUETTE:
            case MOVING_SHADOWS: {
                int tx = (int) Math.floor(x + Math.cos(ang) * 20.0D);
                int tz = (int) Math.floor(z + Math.sin(ang) * 20.0D);
                if (!world.isLoaded(new BlockPos(tx, 64, tz))) return false;
                int ty = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);
                ModNetworking.sendToPlayer(player, new WorldIllusionPacket(
                        WorldIllusionPacket.ILLUSION_SHADOW_TREES,
                        Collections.singletonList(new WorldIllusionPacket.Entry(new BlockPos(tx, ty, tz), world.random.nextInt(4), 20 * 12))
                ));
                return true;
            }
            case UNKNOWN_PICKAXE:
                HorrorEventHandler.playPrivateSound(player, ModSounds.HOLLOW_PICKAXE.get(), SoundCategory.AMBIENT, sx, y - 0.5D, sz, 1.15F, 0.9F);
                return true;
            case CEILING_CREAK:
                HorrorEventHandler.playPrivateSound(player, ModSounds.CEILING_SCRAPE.get(), SoundCategory.AMBIENT, x + 1.5D, y + 3.2D, z - 1.5D, 1.1F, 0.78F);
                return true;
            case QUIET_BREATHING:
                HorrorEventHandler.playPrivateSound(player, ModSounds.FACELESS_BREATH.get(), SoundCategory.AMBIENT,
                        x - player.getLookAngle().x * 2.5D, y + 1.4D, z - player.getLookAngle().z * 2.5D, 0.95F, 0.86F);
                return true;
            case FALSE_SECOND_PLAYER_STEPS:
                HorrorEventHandler.playPrivateSound(player, ModSounds.FOOTSTEP_ANOMALY.get(), SoundCategory.PLAYERS,
                        x - player.getLookAngle().x * 5.0D, y, z - player.getLookAngle().z * 5.0D, 1.0F, 1.05F);
                return true;
            case VANISHING_SILHOUETTE:
                HorrorEventHandler.spawnStalker(player, false, 24.0D, 34.0D, true);
                return true;
            case CAVE_WHISPER:
                HorrorEventHandler.playPrivateSound(player, ModSounds.WHISPER.get(), SoundCategory.AMBIENT, sx, y + 0.5D, sz, 1.2F, 0.65F);
                return true;
            case LIGHT_DISTORTION:
                ModNetworking.sendToPlayer(player, new WorldIllusionPacket(
                        WorldIllusionPacket.ILLUSION_LIGHT_DIM,
                        Collections.singletonList(new WorldIllusionPacket.Entry(player.blockPosition(), 0, 80))
                ));
                return true;
            case ILLUSION_EYES:
                ThousandEyesEntity.spawnIllusionEyes(player);
                return true;
            case ABNORMAL_FOG:
                AnomalousWeatherManager.trigger(world, AnomalousWeatherManager.WEATHER_ASH, 20 * 45, false);
                return true;
            case BLOOD_MOON_SURGE:
                ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_MOON_OVERRIDE, 20 * 35, 1.0F, 1);
                return true;
            case FALSE_AWAKENING_OMEN:
                return FalseAwakeningManager.startNow(player, player.blockPosition());
            case RADIO_INTERFERENCE:
                HorrorEventHandler.playPrivateSound(player, ModSounds.AMBIENT_RADIO_TOWER.get(), SoundCategory.AMBIENT, x, y + 2.0D, z, 1.1F, 0.9F);
                return true;
            case ABANDONED_CRY:
                HorrorEventHandler.playPrivateSound(player, ModSounds.WEEPING_CRY.get(), SoundCategory.AMBIENT, sx, y + 1.0D, sz, 1.2F, 0.92F);
                return true;
            case UNNATURAL_SILENCE:
                ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 20 * 9, 0.78F, 1);
                return true;
            case HORIZON_TITAN:
                return EntitySynergyDirector.triggerColossusHerald(player, world);
            case REALITY_GEOMETRY_GLITCH:
                ErrorEntity.sendRealityGlitch(player);
                return true;
            default:
                return false;
        }
    }
}
