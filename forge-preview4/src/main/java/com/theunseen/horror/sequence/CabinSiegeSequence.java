package com.theunseen.horror.sequence;

import com.theunseen.config.ModConfig;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.EnvironmentAnalyzer;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorPacingEngine;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Полноценная ночная осада закрытого дома игрока (5 фаз, 180 тиков / 9 сек):
 * 1) PERIMETER_PROWL (1..54): 6 тяжёлых кружащихся шагов снаружи по периметру стен;
 * 2) WINDOW_STARE (55..106): замирание силуэта Unseen строго за стеклянным окном с проверкой взгляда через RayTraceContext.BlockMode.VISUAL;
 * 3) DOOR_ASSAULT (107..142): 3 мощных удара в дверь с клубами SHADOW_SMOKE и встряской камеры;
 * 4) HANDLE_FRENZY (143..164): серия бешеных дёрганий дверной ручки (безопасная работа с DoorBlock под защитой MobGriefingEvent);
 * 5) DEAD_SILENCE_BLACKOUT (165..180): внезапная мёртвая тишина и погасший свет на крыльце.
 */
public final class CabinSiegeSequence {

    public static final int TOTAL_TICKS = 180;

    public enum Phase {
        PERIMETER_PROWL,
        WINDOW_STARE,
        DOOR_ASSAULT,
        HANDLE_FRENZY,
        DEAD_SILENCE_BLACKOUT
    }

    private static final class ActiveSiege {
        final UUID playerId;
        final RegistryKey<World> dim;
        final BlockPos anchorPos;
        @Nullable
        final BlockPos windowPos;
        @Nullable
        final BlockPos doorPos;
        final float orbitRadius;
        @Nullable
        UUID stalkerId;
        boolean windowSpotted = false;
        boolean originalDoorOpen = false;
        boolean doorStateTouched = false;
        Phase phase = Phase.PERIMETER_PROWL;
        int tick = 0;

        ActiveSiege(UUID playerId, RegistryKey<World> dim, BlockPos anchorPos,
                    @Nullable BlockPos windowPos, @Nullable BlockPos doorPos, float orbitRadius) {
            this.playerId = playerId;
            this.dim = dim;
            this.anchorPos = anchorPos.immutable();
            this.windowPos = (windowPos != null) ? windowPos.immutable() : null;
            this.doorPos = (doorPos != null) ? doorPos.immutable() : null;
            this.orbitRadius = MathHelper.clamp(orbitRadius, 4.5F, 9.5F);
        }
    }

    private static final Map<UUID, ActiveSiege> ACTIVE = new ConcurrentHashMap<UUID, ActiveSiege>();

    private CabinSiegeSequence() {
    }

    public static boolean isActiveFor(@Nullable UUID playerId) {
        return playerId != null && ACTIVE.containsKey(playerId);
    }

    public static boolean start(ServerPlayerEntity player, boolean forced) {
        if (player == null || player.getLevel() == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        UUID id = player.getUUID();
        if (ACTIVE.containsKey(id)) {
            return false;
        }
        if (!forced) {
            if (!ModConfig.isCinematicSequencesEnabled()) {
                return false;
            }
            if (!HorrorPacingEngine.canTriggerScene(id, HorrorPacingEngine.SceneType.CABIN_SIEGE)) {
                return false;
            }
        }

        ServerWorld world = player.getLevel();
        EnvironmentAnalyzer.ContextSnapshot ctx = EnvironmentAnalyzer.analyzeFresh(player);
        BlockPos anchor = player.blockPosition().immutable();
        float orbit = (ctx.nearestWallDist > 0.0F) ? Math.max(5.5F, ctx.nearestWallDist + 2.5F) : 6.5F;

        ActiveSiege seq = new ActiveSiege(id, world.dimension(), anchor, ctx.nearestWindowPos, ctx.nearestDoorPos, orbit);
        if (seq.doorPos != null && world.isLoaded(seq.doorPos)) {
            BlockState ds = world.getBlockState(seq.doorPos);
            if (ds.hasProperty(DoorBlock.OPEN)) {
                seq.originalDoorOpen = Boolean.TRUE.equals(ds.getValue(DoorBlock.OPEN));
            }
        }

        ACTIVE.put(id, seq);
        HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.CABIN_SIEGE, 18.0F, 20 * 55);
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (server == null || ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, ActiveSiege>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            ActiveSiege seq = it.next().getValue();
            ServerPlayerEntity player = server.getPlayerList().getPlayer(seq.playerId);
            ServerWorld world = server.getLevel(seq.dim);
            if (player == null || world == null || !player.isAlive()
                    || world.getDifficulty() == Difficulty.PEACEFUL
                    || !player.getLevel().dimension().equals(seq.dim)) {
                restoreDoorSafely(world, seq);
                cleanupEntity(world, seq.stalkerId);
                it.remove();
                continue;
            }

            seq.tick++;
            seq.phase = resolvePhase(seq.tick);

            switch (seq.phase) {
                case PERIMETER_PROWL:
                    tickPerimeterProwl(world, player, seq);
                    break;
                case WINDOW_STARE:
                    tickWindowStare(world, player, seq);
                    break;
                case DOOR_ASSAULT:
                    tickDoorAssault(world, player, seq);
                    break;
                case HANDLE_FRENZY:
                    tickHandleFrenzy(world, player, seq);
                    break;
                case DEAD_SILENCE_BLACKOUT:
                    tickDeadSilence(world, player, seq);
                    break;
            }

            if (seq.tick >= TOTAL_TICKS) {
                restoreDoorSafely(world, seq);
                cleanupEntity(world, seq.stalkerId);
                it.remove();
            }
        }
    }

    private static Phase resolvePhase(int tick) {
        if (tick <= 54) {
            return Phase.PERIMETER_PROWL;
        }
        if (tick <= 106) {
            return Phase.WINDOW_STARE;
        }
        if (tick <= 142) {
            return Phase.DOOR_ASSAULT;
        }
        if (tick <= 164) {
            return Phase.HANDLE_FRENZY;
        }
        return Phase.DEAD_SILENCE_BLACKOUT;
    }

    private static void tickPerimeterProwl(ServerWorld world, ServerPlayerEntity player, ActiveSiege seq) {
        if (seq.tick % 9 == 1) {
            float progress = seq.tick / 54.0F;
            double angle = progress * Math.PI * 1.85D;
            double r = seq.orbitRadius;
            double rx = seq.anchorPos.getX() + 0.5D + Math.cos(angle) * r;
            double rz = seq.anchorPos.getZ() + 0.5D + Math.sin(angle) * r;
            HorrorEventHandler.playPrivateSound(
                    player,
                    ModSounds.FOOTSTEP_ANOMALY.get(),
                    SoundCategory.HOSTILE,
                    rx, seq.anchorPos.getY() + 0.2D, rz,
                    1.35F + progress * 0.35F,
                    0.76F + world.random.nextFloat() * 0.14F
            );
        }
    }

    private static void tickWindowStare(ServerWorld world, ServerPlayerEntity player, ActiveSiege seq) {
        if (seq.tick == 56 && seq.stalkerId == null) {
            BlockPos spawn = findWindowExteriorPos(world, player, seq.anchorPos, seq.windowPos);
            if (spawn != null) {
                UnseenEntity watcher = ModEntities.UNSEEN.get().create(world);
                if (watcher != null) {
                    watcher.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, 0.0F, 0.0F);
                    if (world.noCollision(watcher)) {
                        watcher.setMode(UnseenEntity.MODE_STALKING);
                        watcher.setTargetPlayer(player);
                        watcher.setPassiveObserveOnly(true);
                        watcher.setCustomMaxLifeTicks(TOTAL_TICKS - 40);
                        if (world.addFreshEntity(watcher)) {
                            seq.stalkerId = watcher.getUUID();
                        }
                    }
                }
            }
        }

        // Проверка взгляда игрока строго сквозь стекло через RayTraceContext.BlockMode.VISUAL
        if (!seq.windowSpotted && seq.tick % 2 == 0 && seq.stalkerId != null) {
            Entity e = world.getEntity(seq.stalkerId);
            if (e instanceof UnseenEntity && e.isAlive()) {
                Vector3d rawLook = player.getViewVector(1.0F);
                Vector3d toEntity = e.getEyePosition(1.0F).subtract(player.getEyePosition(1.0F));
                double lookLenSq = rawLook.lengthSqr();
                double distSq = toEntity.lengthSqr();
                if (lookLenSq > 1.0E-6D && distSq > 0.25D && distSq < 576.0D) {
                    double dot = rawLook.dot(toEntity) / Math.sqrt(lookLenSq * distSq);
                    if (Double.isFinite(dot) && dot > 0.89D
                            && HorrorEventHandler.hasDualRayLineOfSight(player, e, RayTraceContext.BlockMode.VISUAL)) {
                        seq.windowSpotted = true;
                        HorrorEventHandler.playPrivateSound(
                                player, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                                e.getX(), e.getEyeY(), e.getZ(), 1.75F, 0.58F
                        );
                        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 12, 0.40F, 0));
                    }
                }
            }
        }
    }

    private static void tickDoorAssault(ServerWorld world, ServerPlayerEntity player, ActiveSiege seq) {
        if (seq.tick == 112 || seq.tick == 124 || seq.tick == 136) {
            BlockPos kp = getDoorOrFallback(seq);
            HorrorEventHandler.playPrivateSound(
                    player, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundCategory.HOSTILE,
                    kp.getX() + 0.5D, kp.getY() + 0.5D, kp.getZ() + 0.5D,
                    1.55F, 0.50F + (seq.tick == 136 ? -0.04F : 0.02F)
            );
            world.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    kp.getX() + 0.5D, kp.getY() + 0.6D, kp.getZ() + 0.5D,
                    10, 0.35D, 0.6D, 0.35D, 0.02D
            );
            ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 8, 0.34F, 0));
        }
    }

    private static void tickHandleFrenzy(ServerWorld world, ServerPlayerEntity player, ActiveSiege seq) {
        if (seq.tick == 145 || seq.tick == 148 || seq.tick == 151 || seq.tick == 154 || seq.tick == 157 || seq.tick == 160) {
            BlockPos kp = getDoorOrFallback(seq);
            boolean openPhase = ((seq.tick - 145) / 3) % 2 == 0;
            HorrorEventHandler.playPrivateSound(
                    player,
                    openPhase ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundCategory.HOSTILE,
                    kp.getX() + 0.5D, kp.getY() + 0.5D, kp.getZ() + 0.5D,
                    1.35F, openPhase ? 1.24F : 1.38F
            );
            // Безопасное дёрганье деревянной двери под защитой MobGriefingEvent (без разрушения)
            if (seq.doorPos != null
                    && HorrorEventHandler.canModifyWorldBlocksAt(world, seq.doorPos, null)
                    && ForgeEventFactory.getMobGriefingEvent(world, null)
                    && world.isLoaded(seq.doorPos)) {
                BlockState st = world.getBlockState(seq.doorPos);
                if (st.is(ModTags.STALKER_INTERACTABLE_DOORS)
                        && st.getBlock() instanceof DoorBlock
                        && st.hasProperty(DoorBlock.OPEN)) {
                    world.setBlock(seq.doorPos, st.setValue(DoorBlock.OPEN, openPhase), 3);
                    seq.doorStateTouched = true;
                }
            }
        }
        if (seq.tick == 162) {
            restoreDoorSafely(world, seq);
        }
    }

    private static void tickDeadSilence(ServerWorld world, ServerPlayerEntity player, ActiveSiege seq) {
        if (seq.tick == 166) {
            extinguishPorchLights(world, seq.anchorPos, 5, 12);
            if (seq.stalkerId != null) {
                Entity e = world.getEntity(seq.stalkerId);
                if (e != null && e.isAlive()) {
                    world.sendParticles(
                            ModParticles.SHADOW_SMOKE.get(),
                            e.getX(), e.getY() + 1.2D, e.getZ(), 22, 0.45D, 0.95D, 0.45D, 0.035D
                    );
                    e.remove();
                }
                seq.stalkerId = null;
            }
        }
    }

    private static BlockPos getDoorOrFallback(ActiveSiege seq) {
        return (seq.doorPos != null) ? seq.doorPos : seq.anchorPos.offset(3, 1, 0);
    }

    private static void restoreDoorSafely(@Nullable ServerWorld world, ActiveSiege seq) {
        if (world == null || !seq.doorStateTouched || seq.doorPos == null || !world.isLoaded(seq.doorPos)) {
            return;
        }
        BlockState st = world.getBlockState(seq.doorPos);
        if (st.getBlock() instanceof DoorBlock && st.hasProperty(DoorBlock.OPEN)) {
            world.setBlock(seq.doorPos, st.setValue(DoorBlock.OPEN, seq.originalDoorOpen), 3);
        }
        seq.doorStateTouched = false;
    }

    @Nullable
    private static BlockPos findWindowExteriorPos(ServerWorld world, ServerPlayerEntity player,
                                                  BlockPos anchor, @Nullable BlockPos windowPos) {
        if (windowPos != null) {
            Vector3d away = new Vector3d(
                    windowPos.getX() - anchor.getX(),
                    0.0D,
                    windowPos.getZ() - anchor.getZ()
            );
            if (away.lengthSqr() > 0.1D) {
                away = away.normalize();
                for (double d = 2.0D; d <= 5.5D; d += 1.0D) {
                    int x = MathHelper.floor(windowPos.getX() + 0.5D + away.x * d);
                    int z = MathHelper.floor(windowPos.getZ() + 0.5D + away.z * d);
                    BlockPos p = HorrorEventHandler.findSafeGroundPos(world, x, windowPos.getY(), z, 3);
                    if (p != null) {
                        return p;
                    }
                }
            }
        }
        Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
        int x = MathHelper.floor(player.getX() + fwd.x * 7.5D);
        int z = MathHelper.floor(player.getZ() + fwd.z * 7.5D);
        return HorrorEventHandler.findSafeGroundPos(world, x, anchor.getY(), z, 4);
    }

    private static void extinguishPorchLights(ServerWorld world, BlockPos center, int minDist, int maxDist) {
        if (!HorrorEventHandler.canModifyWorldBlocks(world, null) || !ForgeEventFactory.getMobGriefingEvent(world, null)) {
            return;
        }
        int minSq = minDist * minDist;
        int snuffed = 0;
        for (int dx = -maxDist; dx <= maxDist; dx++) {
            for (int dy = -2; dy <= 4; dy++) {
                for (int dz = -maxDist; dz <= maxDist; dz++) {
                    if (dx * dx + dz * dz < minSq) {
                        continue;
                    }
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!world.isLoaded(p) || !HorrorEventHandler.canModifyWorldBlocksAt(world, p, null)) {
                        continue;
                    }
                    BlockState st = world.getBlockState(p);
                    if (HorrorEventHandler.trySilentlySnuffLitBlock(world, p, null)) {
                        snuffed++;
                    } else if (st.is(ModTags.STALKER_BREAKABLE_LIGHTS)
                            && !st.hasProperty(BlockStateProperties.LIT)
                            && world.getBlockEntity(p) == null
                            && HorrorEventHandler.isSafeBreakableBlock(world, p, null)) {
                        world.destroyBlock(p, true);
                        snuffed++;
                    }
                    if (snuffed >= 8) {
                        return;
                    }
                }
            }
        }
    }

    private static void cleanupEntity(@Nullable ServerWorld world, @Nullable UUID id) {
        if (world == null || id == null) {
            return;
        }
        Entity e = world.getEntity(id);
        if (e != null && e.isAlive()) {
            e.remove();
        }
    }

    public static void clearPlayer(UUID playerId, @Nullable MinecraftServer server) {
        ActiveSiege seq = ACTIVE.remove(playerId);
        if (seq != null && server != null) {
            ServerWorld w = server.getLevel(seq.dim);
            restoreDoorSafely(w, seq);
            cleanupEntity(w, seq.stalkerId);
        }
    }

    public static void clearAll(@Nullable MinecraftServer server) {
        if (server != null) {
            for (ActiveSiege seq : ACTIVE.values()) {
                ServerWorld w = server.getLevel(seq.dim);
                restoreDoorSafely(w, seq);
                cleanupEntity(w, seq.stalkerId);
            }
        }
        ACTIVE.clear();
    }
}
