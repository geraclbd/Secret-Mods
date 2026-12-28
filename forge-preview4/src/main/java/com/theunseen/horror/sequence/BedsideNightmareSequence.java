package com.theunseen.horror.sequence;

import com.theunseen.config.ModConfig;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.EnvironmentAnalyzer;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorPacingEngine;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.ForcedLookPacket;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Многофазный сонный паралич у кровати (6 фаз, 145 тиков / ~7.25 сек):
 * 1) EYELID_CLOSING (1..26): смыкание век и приглушение музыки/звуков внешнего мира;
 * 2) PARALYSIS_STALKER_SPAWN (27..48): спавн Unseen у изголовья с жёсткой проверкой коллизий;
 * 3) FORCED_GAZE_WHISPER (49..92): плавная нелинейная (cubic ease-in-out) интерполяция камеры прямо в глаза под whisper.ogg;
 * 4) CREEPING_APPROACH (93..118): 3 бесшумных шага монстра ближе к кровати под учащающееся сердцебиение;
 * 5) LUNGE_BLACKOUT (119..133): финальный выпад, задувание свечей/костров/факелов (LIT->false), взрыв SHADOW_SMOKE и выброс с кровати;
 * 6) WAKEUP_RECOVERY (134..145): снятие оцепенения и затухающее эхо сердцебиения.
 */
public final class BedsideNightmareSequence {

    public static final int TOTAL_TICKS = 145;
    private static final int LIGHT_SNUFF_RADIUS = 9;
    private static final int MAX_LIGHTS_TO_EXTINGUISH = 12;

    public enum Phase {
        EYELID_CLOSING,
        PARALYSIS_STALKER_SPAWN,
        FORCED_GAZE_WHISPER,
        CREEPING_APPROACH,
        LUNGE_BLACKOUT,
        WAKEUP_RECOVERY
    }

    private static final class ActiveBedside {
        final UUID playerId;
        final RegistryKey<World> dim;
        final BlockPos bedPos;
        @Nullable
        UUID stalkerId;
        Vector3d initialLookTarget;
        Vector3d spawnAnchor;
        Phase phase = Phase.EYELID_CLOSING;
        int tick = 0;

        ActiveBedside(UUID playerId, RegistryKey<World> dim, BlockPos bedPos, Vector3d initialLookTarget) {
            this.playerId = playerId;
            this.dim = dim;
            this.bedPos = bedPos.immutable();
            this.initialLookTarget = initialLookTarget;
            this.spawnAnchor = Vector3d.atCenterOf(bedPos);
        }
    }

    private static final Map<UUID, ActiveBedside> ACTIVE = new ConcurrentHashMap<UUID, ActiveBedside>();

    private BedsideNightmareSequence() {
    }

    public static boolean isActiveFor(@Nullable UUID playerId) {
        return playerId != null && ACTIVE.containsKey(playerId);
    }

    public static boolean start(ServerPlayerEntity player, @Nullable BlockPos bedPos, boolean forced) {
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
            if (!HorrorPacingEngine.canTriggerScene(id, HorrorPacingEngine.SceneType.BEDSIDE_NIGHTMARE)) {
                return false;
            }
        }

        ServerWorld world = player.getLevel();
        EnvironmentAnalyzer.ContextSnapshot ctx = EnvironmentAnalyzer.analyzeFresh(player);
        BlockPos anchor = (bedPos != null)
                ? bedPos.immutable()
                : ((ctx.nearestBedPos != null) ? ctx.nearestBedPos.immutable() : player.blockPosition().immutable());

        Vector3d forward = HorrorEventHandler.getHorizontalForward(player);
        Vector3d initLook = player.getEyePosition(1.0F).add(forward.scale(3.0D));
        ActiveBedside seq = new ActiveBedside(id, world.dimension(), anchor, initLook);
        ACTIVE.put(id, seq);

        HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.BEDSIDE_NIGHTMARE, 20.0F, 20 * 40);

        player.sendMessage(
                new TranslationTextComponent("message.theunseen.cannot_sleep")
                        .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                Util.NIL_UUID
        );
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 132, 4, false, false));
        player.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 132, 0, false, false));

        // auxMode=1 включает приглушение звуков внешнего мира и музыки на клиенте
        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_EYELID_DAMP, 134, 0.95F, 1));
        HorrorEventHandler.playPrivateSound(
                player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                player.getX(), player.getY(), player.getZ(), 1.15F, 0.78F
        );
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (server == null || ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, ActiveBedside>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            ActiveBedside seq = it.next().getValue();
            ServerPlayerEntity player = server.getPlayerList().getPlayer(seq.playerId);
            ServerWorld world = server.getLevel(seq.dim);
            if (player == null || world == null || !player.isAlive()
                    || world.getDifficulty() == Difficulty.PEACEFUL
                    || !player.getLevel().dimension().equals(seq.dim)) {
                resetPlayerSleepAndEffects(player);
                cleanupEntity(world, seq.stalkerId);
                it.remove();
                continue;
            }

            seq.tick++;
            seq.phase = resolvePhase(seq.tick);

            switch (seq.phase) {
                case EYELID_CLOSING:
                    tickEyelidClosing(world, player, seq);
                    break;
                case PARALYSIS_STALKER_SPAWN:
                    tickStalkerSpawn(world, player, seq);
                    break;
                case FORCED_GAZE_WHISPER:
                    tickForcedGazeWhisper(world, player, seq);
                    break;
                case CREEPING_APPROACH:
                    tickCreepingApproach(world, player, seq);
                    break;
                case LUNGE_BLACKOUT:
                    tickLungeBlackout(world, player, seq);
                    break;
                case WAKEUP_RECOVERY:
                    tickWakeupRecovery(world, player, seq);
                    break;
            }

            if (seq.tick >= TOTAL_TICKS) {
                resetPlayerSleepAndEffects(player);
                cleanupEntity(world, seq.stalkerId);
                it.remove();
            }
        }
    }

    private static Phase resolvePhase(int tick) {
        if (tick <= 26) {
            return Phase.EYELID_CLOSING;
        }
        if (tick <= 48) {
            return Phase.PARALYSIS_STALKER_SPAWN;
        }
        if (tick <= 92) {
            return Phase.FORCED_GAZE_WHISPER;
        }
        if (tick <= 118) {
            return Phase.CREEPING_APPROACH;
        }
        if (tick <= 133) {
            return Phase.LUNGE_BLACKOUT;
        }
        return Phase.WAKEUP_RECOVERY;
    }

    private static void tickEyelidClosing(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        if (seq.tick == 18) {
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.30F, 0.84F
            );
            world.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    seq.bedPos.getX() + 0.5D, seq.bedPos.getY() + 0.3D, seq.bedPos.getZ() + 0.5D,
                    4, 0.8D, 0.2D, 0.8D, 0.01D
            );
        }
    }

    private static void tickStalkerSpawn(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        if (seq.tick == 28 && seq.stalkerId == null) {
            UnseenEntity watcher = spawnValidatedAtBedside(world, player, seq.bedPos);
            if (watcher != null) {
                seq.stalkerId = watcher.getUUID();
                seq.spawnAnchor = watcher.position();
                Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
                seq.initialLookTarget = player.getEyePosition(1.0F).add(fwd.scale(3.0D));
                world.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        watcher.getX(), watcher.getY() + 1.0D, watcher.getZ(),
                        14, 0.35D, 0.85D, 0.35D, 0.015D
                );
            }
        }
        if (seq.tick == 42) {
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.45F, 0.90F
            );
        }
    }

    private static void tickForcedGazeWhisper(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        UnseenEntity stalker = getStalker(world, seq.stalkerId);
        if (stalker == null) {
            return;
        }
        // Плавная нелинейная (cubic ease-in-out) интерполяция точки взгляда прямо в наклонённые глаза монстра
        if (seq.tick % 4 == 0) {
            float rawT = MathHelper.clamp((seq.tick - 49.0F) / 36.0F, 0.0F, 1.0F);
            float eased = easeInOutCubic(rawT);
            Vector3d targetEyes = new Vector3d(stalker.getX(), stalker.getEyeY(), stalker.getZ());
            double lx = MathHelper.lerp(eased, seq.initialLookTarget.x, targetEyes.x);
            double ly = MathHelper.lerp(eased, seq.initialLookTarget.y, targetEyes.y);
            double lz = MathHelper.lerp(eased, seq.initialLookTarget.z, targetEyes.z);
            ModNetworking.sendToPlayer(player, new ForcedLookPacket(lx, ly, lz, 6));
        }

        if (seq.tick == 56) {
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                    stalker.getX(), stalker.getEyeY(), stalker.getZ(), 2.0F, 0.54F
            );
        }
        if (seq.tick == 74) {
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.65F, 0.98F
            );
            ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 8, 0.25F, 0));
        }
    }

    private static void tickCreepingApproach(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        UnseenEntity stalker = getStalker(world, seq.stalkerId);
        if (stalker == null) {
            return;
        }
        if (seq.tick == 96 || seq.tick == 104 || seq.tick == 112) {
            Vector3d delta = player.position().subtract(stalker.position());
            double horiz = Math.hypot(delta.x, delta.z);
            if (horiz > 1.35D) {
                double step = Math.min(0.75D, horiz - 1.25D);
                double nx = stalker.getX() + (delta.x / horiz) * step;
                double nz = stalker.getZ() + (delta.z / horiz) * step;
                stalker.moveTo(nx, stalker.getY(), nz, stalker.yRot, 0.0F);
                world.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        nx, stalker.getY() + 1.1D, nz, 8, 0.3D, 0.7D, 0.3D, 0.02D
                );
            }
            float pitch = (seq.tick == 96) ? 1.04F : ((seq.tick == 104) ? 1.12F : 1.22F);
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.85F, pitch
            );
            ModNetworking.sendToPlayer(player, new ForcedLookPacket(stalker.getX(), stalker.getEyeY(), stalker.getZ(), 6));
            ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 6, 0.34F, 0));
        }
    }

    private static void tickLungeBlackout(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        if (seq.tick == 120) {
            Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
            double fx = player.getX() + fwd.x * 1.1D;
            double fz = player.getZ() + fwd.z * 1.1D;
            UnseenEntity stalker = getStalker(world, seq.stalkerId);
            if (stalker != null) {
                stalker.moveTo(fx, player.getY(), fz, player.yRot + 180.0F, 0.0F);
            }

            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.UNSEEN_ATTACK.get(), SoundCategory.HOSTILE, fx, player.getEyeY(), fz, 2.0F, 0.68F
            );
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.5F, 0.88F
            );
            ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 22, 0.94F, 0));

            // Задуваем все свечи/костры (LIT -> false) и ближайшие факелы в комнате
            extinguishRoomLightSources(world, seq.bedPos, LIGHT_SNUFF_RADIUS);

            // Взрыв дыма и кровавой мглы
            world.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    fx, player.getY() + 1.15D, fz, 32, 0.65D, 0.95D, 0.65D, 0.06D
            );
            world.sendParticles(
                    ModParticles.BLOOD_MIST.get(),
                    player.getX(), player.getY() + 1.1D, player.getZ(), 18, 0.85D, 0.65D, 0.85D, 0.03D
            );

            // Выброс игрока с кровати с лёгким толчком
            if (player.isSleeping()) {
                player.stopSleeping();
            }
            if (player.getPose() == Pose.SLEEPING) {
                player.setPose(Pose.STANDING);
            }
            player.push(-fwd.x * 0.42D, 0.16D, -fwd.z * 0.42D);
            player.hurtMarked = true;

            cleanupEntity(world, seq.stalkerId);
            seq.stalkerId = null;
        }
    }

    private static void tickWakeupRecovery(ServerWorld world, ServerPlayerEntity player, ActiveBedside seq) {
        if (seq.tick == 135) {
            HorrorEventHandler.playPrivateSound(
                    player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.4F, 0.92F
            );
        }
    }

    private static float easeInOutCubic(float x) {
        if (x < 0.5F) {
            return 4.0F * x * x * x;
        }
        float inv = -2.0F * x + 2.0F;
        return 1.0F - (inv * inv * inv) / 2.0F;
    }

    @Nullable
    private static UnseenEntity spawnValidatedAtBedside(ServerWorld world, ServerPlayerEntity player, BlockPos bedPos) {
        Vector3d fwd = HorrorEventHandler.getHorizontalForward(player);
        double[] angles = new double[]{0.0D, 0.45D, -0.45D, 0.95D, -0.95D, Math.PI};
        double baseAngle = Math.atan2(fwd.z, fwd.x);

        for (double dist = 2.9D; dist >= 1.9D; dist -= 0.45D) {
            for (double aOff : angles) {
                double a = baseAngle + aOff;
                int x = MathHelper.floor(bedPos.getX() + 0.5D + Math.cos(a) * dist);
                int z = MathHelper.floor(bedPos.getZ() + 0.5D + Math.sin(a) * dist);
                BlockPos ground = HorrorEventHandler.findSafeGroundPos(world, x, bedPos.getY(), z, 2);
                if (ground == null) {
                    continue;
                }
                UnseenEntity watcher = ModEntities.UNSEEN.get().create(world);
                if (watcher == null) {
                    return null;
                }
                watcher.moveTo(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, 0.0F, 0.0F);
                if (!world.noCollision(watcher)) {
                    continue;
                }
                watcher.setMode(UnseenEntity.MODE_STALKING);
                watcher.setTargetPlayer(player);
                watcher.setPassiveObserveOnly(true);
                watcher.setCustomMaxLifeTicks(TOTAL_TICKS + 20);
                if (world.addFreshEntity(watcher)) {
                    return watcher;
                }
            }
        }
        return null;
    }

    private static void extinguishRoomLightSources(ServerWorld world, BlockPos center, int radius) {
        if (!HorrorEventHandler.canModifyWorldBlocks(world, null) || !ForgeEventFactory.getMobGriefingEvent(world, null)) {
            return;
        }
        int snuffed = 0;
        List<BlockPos> torches = new ArrayList<BlockPos>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!world.isLoaded(p) || !HorrorEventHandler.canModifyWorldBlocksAt(world, p, null)) {
                        continue;
                    }
                    BlockState st = world.getBlockState(p);
                    if (HorrorEventHandler.isSilentlyExtinguishableLitBlock(st)) {
                        if (HorrorEventHandler.trySilentlySnuffLitBlock(world, p, null)) {
                            snuffed++;
                            if (snuffed >= MAX_LIGHTS_TO_EXTINGUISH) {
                                return;
                            }
                        }
                    } else if (st.is(ModTags.STALKER_BREAKABLE_LIGHTS)
                            && !st.hasProperty(BlockStateProperties.LIT)
                            && world.getBlockEntity(p) == null) {
                        torches.add(p);
                    }
                }
            }
        }
        for (BlockPos tp : torches) {
            if (snuffed >= MAX_LIGHTS_TO_EXTINGUISH) {
                break;
            }
            if (HorrorEventHandler.isSafeBreakableBlock(world, tp, null)) {
                world.destroyBlock(tp, true);
                world.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        tp.getX() + 0.5D, tp.getY() + 0.5D, tp.getZ() + 0.5D,
                        5, 0.16D, 0.16D, 0.16D, 0.015D
                );
                snuffed++;
            }
        }
    }

    @Nullable
    private static UnseenEntity getStalker(ServerWorld world, @Nullable UUID id) {
        if (id == null) {
            return null;
        }
        Entity e = world.getEntity(id);
        return (e instanceof UnseenEntity && e.isAlive()) ? (UnseenEntity) e : null;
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

    private static void resetPlayerSleepAndEffects(@Nullable ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        if (player.isSleeping()) {
            player.stopSleeping();
        }
        if (player.getPose() == Pose.SLEEPING) {
            player.setPose(Pose.STANDING);
        }
        player.removeEffect(ModEffects.DREAD_PARALYSIS.get());
        player.removeEffect(Effects.MOVEMENT_SLOWDOWN);
        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_EYELID_DAMP, 0, 0.0F, 0));
    }

    public static void clearPlayer(UUID playerId, @Nullable MinecraftServer server) {
        ActiveBedside seq = ACTIVE.remove(playerId);
        if (seq != null && server != null) {
            resetPlayerSleepAndEffects(server.getPlayerList().getPlayer(playerId));
            cleanupEntity(server.getLevel(seq.dim), seq.stalkerId);
        }
    }

    public static void clearAll(@Nullable MinecraftServer server) {
        if (server != null) {
            for (ActiveBedside seq : ACTIVE.values()) {
                resetPlayerSleepAndEffects(server.getPlayerList().getPlayer(seq.playerId));
                cleanupEntity(server.getLevel(seq.dim), seq.stalkerId);
            }
        }
        ACTIVE.clear();
    }
}
