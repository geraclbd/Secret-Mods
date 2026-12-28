package com.theunseen.horror.sequence;

import com.theunseen.config.ModConfig;
import com.theunseen.horror.EnvironmentAnalyzer;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorPacingEngine;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.PickaxeItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Direction;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Глубокая система подземной акустической паранойи (Y < 35):
 * 1) Кольцевой буфер последних 16 реальных BlockState под ногами бегущего/идущего игрока.
 *    При резкой остановке воспроизводит 3 запаздывающих шага за спиной СТРОГО со звуком
 *    того материала блока, по которому шёл игрок!
 * 2) После остановки копки руды/камня киркой находит ближайшую глухую каменную стену
 *    толщиной >= 2 блоков и воспроизводит за ней 3 приглушённых удара кирки + 1 тихий треск скола.
 */
public final class SubterraneanEchoSystem {

    private static final int STEP_BUFFER_LIMIT = 16;
    private static final int MINE_Y_THRESHOLD = 35;
    private static final int MAX_SCHEDULED_ECHOES = 256;

    private static final class StepSample {
        final SoundEvent stepSound;
        final float volume;
        final float pitch;

        StepSample(SoundEvent stepSound, float volume, float pitch) {
            this.stepSound = stepSound;
            this.volume = volume;
            this.pitch = pitch;
        }
    }

    private static final class MineTrackState {
        double lastX;
        double lastZ;
        boolean initialized = false;
        int walkStreakTicks = 0;
        int sampleTickCounter = 0;
        int stepEchoCooldown = 0;
        int mineEchoCooldown = 0;
        int ticksSinceLastMine = 9999;
        int minedBlocksBurst = 0;
        SoundEvent lastMinedHitSound = SoundEvents.STONE_HIT;
        SoundEvent lastMinedBreakSound = SoundEvents.STONE_BREAK;
        final Deque<StepSample> recentSteps = new ArrayDeque<StepSample>(STEP_BUFFER_LIMIT);

        void pushStep(SoundEvent sound, float volume, float pitch) {
            recentSteps.addLast(new StepSample(sound, volume, pitch));
            while (recentSteps.size() > STEP_BUFFER_LIMIT) {
                recentSteps.removeFirst();
            }
        }

        List<StepSample> snapshotLastSteps(int count, SoundEvent fallback) {
            List<StepSample> all = new ArrayList<StepSample>(recentSteps);
            List<StepSample> out = new ArrayList<StepSample>(count);
            if (all.isEmpty()) {
                for (int i = 0; i < count; i++) {
                    out.add(new StepSample(fallback, 0.72F, 0.90F));
                }
                return out;
            }
            int start = Math.max(0, all.size() - count);
            for (int i = start; i < all.size(); i++) {
                out.add(all.get(i));
            }
            while (out.size() < count) {
                out.add(0, all.get(0));
            }
            return out;
        }
    }

    private static final class ScheduledEcho {
        final UUID playerId;
        final RegistryKey<World> dim;
        final double x;
        final double y;
        final double z;
        final SoundEvent sound;
        final float volume;
        final float pitch;
        int delayTicks;

        ScheduledEcho(UUID playerId, RegistryKey<World> dim, double x, double y, double z,
                      SoundEvent sound, float volume, float pitch, int delayTicks) {
            this.playerId = playerId;
            this.dim = dim;
            this.x = x;
            this.y = y;
            this.z = z;
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
            this.delayTicks = delayTicks;
        }
    }

    private static final Map<UUID, MineTrackState> TRACK_STATES = new ConcurrentHashMap<UUID, MineTrackState>();
    private static final List<ScheduledEcho> SCHEDULED = new ArrayList<ScheduledEcho>();

    private SubterraneanEchoSystem() {
    }

    public static void onPlayerTick(ServerPlayerEntity player, EnvironmentAnalyzer.ContextSnapshot ctx) {
        if (player == null || player.getLevel() == null || !ModConfig.isCinematicSequencesEnabled()) {
            return;
        }
        MineTrackState st = TRACK_STATES.computeIfAbsent(player.getUUID(), id -> new MineTrackState());
        if (st.stepEchoCooldown > 0) {
            st.stepEchoCooldown--;
        }
        if (st.mineEchoCooldown > 0) {
            st.mineEchoCooldown--;
        }
        if (st.ticksSinceLastMine < 9999) {
            st.ticksSinceLastMine++;
        }

        if (!st.initialized) {
            st.lastX = player.getX();
            st.lastZ = player.getZ();
            st.initialized = true;
            return;
        }

        double dx = player.getX() - st.lastX;
        double dz = player.getZ() - st.lastZ;
        st.lastX = player.getX();
        st.lastZ = player.getZ();
        double speedSq = dx * dx + dz * dz;

        if (ctx.zone != EnvironmentAnalyzer.ZoneType.DEEP_MINE) {
            st.walkStreakTicks = 0;
            return;
        }

        ServerWorld world = player.getLevel();
        if (speedSq > 0.0042D) {
            st.walkStreakTicks++;
            st.sampleTickCounter++;
            if (st.sampleTickCounter >= 5) {
                st.sampleTickCounter = 0;
                recordBlockUnderFeet(world, player, st);
            }
        } else if (speedSq < 0.0004D && st.walkStreakTicks >= 18 && st.stepEchoCooldown <= 0) {
            List<StepSample> tail = st.snapshotLastSteps(3, resolveGroundStepSound(world, player));
            scheduleRealMaterialFootsteps(player, tail);
            st.walkStreakTicks = 0;
            st.stepEchoCooldown = ModConfig.scaleCooldownTicks(20 * 46);
            HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.SUBTERRANEAN_ECHO, 7.0F, 20 * 14);
        } else if (speedSq < 0.0004D) {
            st.walkStreakTicks = Math.max(0, st.walkStreakTicks - 1);
        }

        // Ответные удары кирки за ближайшей глухой стеной после остановки копки руды/камня
        if (st.ticksSinceLastMine == 26 && st.minedBlocksBurst >= 2 && st.mineEchoCooldown <= 0) {
            scheduleWallPickaxeEchoes(player, st.lastMinedHitSound, st.lastMinedBreakSound);
            st.minedBlocksBurst = 0;
            st.mineEchoCooldown = ModConfig.scaleCooldownTicks(20 * 55);
            HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.SUBTERRANEAN_ECHO, 8.5F, 20 * 18);
        }
    }

    private static void recordBlockUnderFeet(ServerWorld world, ServerPlayerEntity player, MineTrackState st) {
        BlockPos under = player.blockPosition().below();
        if (!world.isLoaded(under)) {
            return;
        }
        BlockState bs = world.getBlockState(under);
        if (bs.isAir(world, under)) {
            return;
        }
        SoundType snd = bs.getSoundType(world, under, player);
        st.pushStep(snd.getStepSound(), snd.getVolume(), snd.getPitch());
    }

    private static SoundEvent resolveGroundStepSound(ServerWorld world, ServerPlayerEntity player) {
        BlockPos under = player.blockPosition().below();
        if (world.isLoaded(under) && !world.getBlockState(under).isAir(world, under)) {
            return world.getBlockState(under).getSoundType(world, under, player).getStepSound();
        }
        return SoundEvents.STONE_STEP;
    }

    public static void onBlockBroken(ServerPlayerEntity player, BlockPos pos, BlockState state) {
        if (player == null || pos == null || state == null || player.getLevel() == null) {
            return;
        }
        if (player.getY() >= MINE_Y_THRESHOLD || player.getLevel().canSeeSky(player.blockPosition())) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof PickaxeItem)) {
            return;
        }
        if (state.getMaterial() != Material.STONE && state.getMaterial() != Material.METAL) {
            return;
        }
        MineTrackState st = TRACK_STATES.computeIfAbsent(player.getUUID(), id -> new MineTrackState());
        SoundType snd = state.getSoundType(player.getLevel(), pos, player);
        st.lastMinedHitSound = snd.getHitSound();
        st.lastMinedBreakSound = snd.getBreakSound();
        st.minedBlocksBurst++;
        st.ticksSinceLastMine = 0;
    }

    public static void triggerTestEcho(ServerPlayerEntity player) {
        if (player == null || player.getLevel() == null) {
            return;
        }
        ServerWorld world = player.getLevel();
        MineTrackState st = TRACK_STATES.computeIfAbsent(player.getUUID(), id -> new MineTrackState());
        List<StepSample> tail = st.snapshotLastSteps(3, resolveGroundStepSound(world, player));
        scheduleRealMaterialFootsteps(player, tail);
        scheduleWallPickaxeEchoes(player, st.lastMinedHitSound, st.lastMinedBreakSound);
    }

    private static void scheduleRealMaterialFootsteps(ServerPlayerEntity player, List<StepSample> samples) {
        ServerWorld world = player.getLevel();
        Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
        double backX = -fwd.x;
        double backZ = -fwd.z;
        synchronized (SCHEDULED) {
            UUID pid = player.getUUID();
            SCHEDULED.removeIf(e -> e.playerId.equals(pid));
            for (int i = 0; i < samples.size(); i++) {
                if (SCHEDULED.size() >= MAX_SCHEDULED_ECHOES) {
                    break;
                }
                StepSample s = samples.get(i);
                double dist = 4.5D - (i * 1.1D);
                float pitch = Math.max(0.55F, Math.min(1.4F, s.pitch * (0.86F + i * 0.045F)));
                float vol = Math.max(0.35F, Math.min(1.1F, s.volume * (0.62F + i * 0.14F)));
                SCHEDULED.add(new ScheduledEcho(
                        pid,
                        world.dimension(),
                        player.getX() + backX * dist,
                        player.getY() + 0.08D,
                        player.getZ() + backZ * dist,
                        s.stepSound,
                        vol,
                        pitch,
                        14 + i * 14
                ));
            }
        }
    }

    private static void scheduleWallPickaxeEchoes(ServerPlayerEntity player,
                                                  SoundEvent hitSound,
                                                  SoundEvent breakSound) {
        ServerWorld world = player.getLevel();
        BlockPos behindWall = findBehindThickSolidWall(world, player);
        double ex = behindWall.getX() + 0.5D;
        double ey = behindWall.getY() + 0.5D;
        double ez = behindWall.getZ() + 0.5D;
        synchronized (SCHEDULED) {
            UUID pid = player.getUUID();
            SCHEDULED.removeIf(e -> e.playerId.equals(pid));
            for (int i = 0; i < 3; i++) {
                if (SCHEDULED.size() >= MAX_SCHEDULED_ECHOES) {
                    break;
                }
                SCHEDULED.add(new ScheduledEcho(
                        pid,
                        world.dimension(),
                        ex, ey, ez,
                        hitSound,
                        0.72F - i * 0.06F,
                        0.72F + world.random.nextFloat() * 0.06F,
                        22 + i * 15
                ));
            }
            if (SCHEDULED.size() < MAX_SCHEDULED_ECHOES) {
                SCHEDULED.add(new ScheduledEcho(
                        pid,
                        world.dimension(),
                        ex, ey, ez,
                        breakSound,
                        0.46F,
                        0.70F,
                        70
                ));
            }
        }
    }

    private static BlockPos findBehindThickSolidWall(ServerWorld world, ServerPlayerEntity player) {
        BlockPos base = player.blockPosition().above();
        BlockPos best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            for (int d = 2; d <= 6; d++) {
                BlockPos p1 = base.relative(dir, d);
                BlockPos p2 = base.relative(dir, d + 1);
                if (!world.isLoaded(p1) || !world.isLoaded(p2)) {
                    break;
                }
                if (world.getBlockState(p1).getMaterial().isSolid()
                        && world.getBlockState(p2).getMaterial().isSolid()) {
                    if (d < bestDist) {
                        bestDist = d;
                        best = base.relative(dir, d + 2);
                    }
                    break;
                }
            }
        }
        if (best != null) {
            return best;
        }
        Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
        return new BlockPos(player.getX() - fwd.x * 5.0D, player.getY() + 1.0D, player.getZ() - fwd.z * 5.0D);
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        List<ScheduledEcho> toPlay = new ArrayList<ScheduledEcho>();
        synchronized (SCHEDULED) {
            Iterator<ScheduledEcho> it = SCHEDULED.iterator();
            while (it.hasNext()) {
                ScheduledEcho echo = it.next();
                echo.delayTicks--;
                if (echo.delayTicks <= 0) {
                    toPlay.add(echo);
                    it.remove();
                }
            }
        }
        for (ScheduledEcho echo : toPlay) {
            ServerPlayerEntity player = server.getPlayerList().getPlayer(echo.playerId);
            if (player != null && player.isAlive() && player.getLevel().dimension().equals(echo.dim)) {
                HorrorEventHandler.playPrivateSound(
                        player, echo.sound, SoundCategory.HOSTILE,
                        echo.x, echo.y, echo.z, echo.volume, echo.pitch
                );
            }
        }
    }

    public static void clearPlayer(@Nullable UUID playerId) {
        if (playerId == null) {
            return;
        }
        TRACK_STATES.remove(playerId);
        synchronized (SCHEDULED) {
            SCHEDULED.removeIf(e -> e.playerId.equals(playerId));
        }
    }

    public static void clearAll() {
        TRACK_STATES.clear();
        synchronized (SCHEDULED) {
            SCHEDULED.clear();
        }
    }
}
