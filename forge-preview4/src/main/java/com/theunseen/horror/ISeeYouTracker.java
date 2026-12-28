package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ISeeYouTracker {

    public enum FinaleMode {
        RANDOM,
        ATTACK,
        FAKE
    }

    private static final double INITIAL_SPAWN_DISTANCE = 65.0D;
    private static final int ANTI_STUCK_TICKS = 60; // 3 секунды без сокращения дистанции
    private static final int MAX_CHASE_TICKS = 20 * 35;

    private static final Map<UUID, ActiveChase> ACTIVE_CHASES = new ConcurrentHashMap<UUID, ActiveChase>();
    private static final Map<UUID, Integer> PLAYER_COOLDOWNS = new ConcurrentHashMap<UUID, Integer>();

    private ISeeYouTracker() {
    }

    public static boolean isActiveFor(UUID playerId) {
        return ACTIVE_CHASES.containsKey(playerId);
    }

    public static boolean hasAnyActive() {
        return !ACTIVE_CHASES.isEmpty();
    }

    public static float getCurrentDistance(UUID playerId) {
        ActiveChase chase = ACTIVE_CHASES.get(playerId);
        return (chase != null) ? chase.lastDistance : 65.0F;
    }

    public static boolean isBehindYouPhase(UUID playerId) {
        ActiveChase chase = ACTIVE_CHASES.get(playerId);
        return chase != null && chase.behindYouPhase;
    }

    public static boolean canStartAutomatically(UUID playerId) {
        if (ACTIVE_CHASES.containsKey(playerId)) {
            return false;
        }
        Integer cd = PLAYER_COOLDOWNS.get(playerId);
        return cd == null || cd <= 0;
    }

    /**
     * Запускает событие «I SEE YOU» с реальной фазирующей сущностью UnseenEntity на дистанции ~65 блоков.
     */
    public static boolean start(ServerPlayerEntity player, FinaleMode mode, boolean ignoreCooldown) {
        if (player == null || !player.isAlive() || player.isSpectator()
                || player.getLevel() == null || player.getLevel().getServer() == null
                || player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        UUID playerId = player.getUUID();
        if (ACTIVE_CHASES.containsKey(playerId)) {
            return false;
        }
        if (!ignoreCooldown) {
            if (!ModGameRules.canUnseenSpawn(player.getLevel())
                    || !HorrorEventHandler.isValidHorrorTarget(player)
                    || HorrorEventHandler.hasRespawnGrace(player)
                    || !canStartAutomatically(playerId)) {
                return false;
            }
        }

        ServerWorld world = player.getLevel();
        HorrorEventHandler.despawnExcessUnseenForPlayer(world, playerId, null);
        Random random = player.getRandom();

        // Спавним UnseenEntity примерно в 65 блоках (с безопасным ограничением по view-distance сервера)
        int viewDist = world.getServer().getPlayerList().getViewDistance();
        double spawnDist = Math.min(INITIAL_SPAWN_DISTANCE, Math.max(32.0D, (viewDist - 1) * 16.0D - 4.0D));
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double spawnX = player.getX() + Math.cos(angle) * spawnDist;
        double spawnZ = player.getZ() + Math.sin(angle) * spawnDist;
        double spawnY = MathHelper.clamp(player.getY() + (random.nextDouble() - 0.5D) * 6.0D, 6.0D, 240.0D);

        UnseenEntity stalker = ModEntities.UNSEEN.get().create(world);
        if (stalker == null) {
            return false;
        }

        stalker.moveTo(spawnX, spawnY, spawnZ, 0.0F, 0.0F);
        stalker.setMode(UnseenEntity.MODE_CHASE_ISEEYOU);
        stalker.setTargetPlayer(player);
        stalker.setCustomMaxLifeTicks(MAX_CHASE_TICKS + 40);

        if (!world.addFreshEntity(stalker)) {
            return false;
        }

        boolean willAttack;
        if (mode == FinaleMode.ATTACK) {
            willAttack = true;
        } else if (mode == FinaleMode.FAKE) {
            willAttack = false;
        } else {
            willAttack = random.nextBoolean(); // 50/50 атака или психологический фейк
        }

        ActiveChase chase = new ActiveChase(
                playerId,
                stalker.getUUID(),
                world.dimension(),
                willAttack,
                (float) spawnDist,
                ignoreCooldown
        );
        ACTIVE_CHASES.put(playerId, chase);
        PLAYER_COOLDOWNS.put(playerId, ModConfig.scaleCooldownTicks(20 * 180)); // Базовый кулдаун ~3 мин

        // Мгновенно глушим музыку, играем резкий удар static_hit и шлём сообщение в чат (только цели!)
        HorrorEventHandler.playPrivateSound(
                player,
                ModSounds.STATIC_HIT.get(),
                SoundCategory.HOSTILE,
                player.getX(),
                player.getY(),
                player.getZ(),
                2.2F,
                0.55F
        );

        player.sendMessage(
                new StringTextComponent("I SEE YOU").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                Util.NIL_UUID
        );

        HorrorEventHandler.grantAdvancement(player, HorrorEventHandler.ADV_FIRST_ENCOUNTER);
        syncChaseState(player, chase, 0, 6);
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }

        // Уменьшаем кулдауны игроков
        Iterator<Map.Entry<UUID, Integer>> cdIt = PLAYER_COOLDOWNS.entrySet().iterator();
        while (cdIt.hasNext()) {
            Map.Entry<UUID, Integer> entry = cdIt.next();
            int next = entry.getValue() - 1;
            if (next <= 0) {
                cdIt.remove();
            } else {
                entry.setValue(next);
            }
        }

        // Тикаем все активные погони I SEE YOU
        Iterator<Map.Entry<UUID, ActiveChase>> chaseIt = ACTIVE_CHASES.entrySet().iterator();
        while (chaseIt.hasNext()) {
            Map.Entry<UUID, ActiveChase> entry = chaseIt.next();
            ActiveChase chase = entry.getValue();
            chase.elapsedTicks++;

            ServerPlayerEntity player = server.getPlayerList().getPlayer(chase.playerId);
            ServerWorld world = server.getLevel(chase.dimension);

            if (player == null || !player.isAlive() || world == null || player.getLevel() != world
                    || world.getDifficulty() == Difficulty.PEACEFUL
                    || (!chase.forcedByCommand && !HorrorEventHandler.isValidHorrorTarget(player))) {
                removeChaseEntity(world, chase.entityId);
                chaseIt.remove();
                if (player != null) {
                    HorrorEventHandler.syncPlayer(player);
                }
                continue;
            }

            if (player.hasEffect(Effects.NIGHT_VISION)) {
                player.removeEffect(Effects.NIGHT_VISION);
            }

            Entity rawEntity = world.getEntity(chase.entityId);
            if (!(rawEntity instanceof UnseenEntity) || !rawEntity.isAlive()
                    || chase.elapsedTicks >= MAX_CHASE_TICKS) {
                if (rawEntity != null && rawEntity.isAlive()) {
                    rawEntity.remove();
                }
                chaseIt.remove();
                HorrorEventHandler.syncPlayer(player);
                continue;
            }

            UnseenEntity unseen = (UnseenEntity) rawEntity;

            // Если уже наступила краткая фаза BEHIND YOU перед ударом
            if (chase.behindYouPhase) {
                chase.behindYouTicks++;
                if (chase.behindYouTicks >= 8) {
                    // Сначала удаляем из коллекции, чтобы реентерабельный stopForPlayer при смерти не вызвал CME
                    chaseIt.remove();
                    executeAttackFinale(player, world, unseen);
                    HorrorEventHandler.syncPlayer(player);
                }
                continue;
            }

            double distance = unseen.distanceTo(player);
            float distFloat = (float) distance;

            // Анти-застревание: если за 3 секунды дистанция не уменьшилась минимум на 1.5 блока — телепорт ближе на 7 блоков
            if (distance < chase.bestDistance - 1.5D) {
                chase.bestDistance = distance;
                chase.stagnantTicks = 0;
            } else {
                chase.stagnantTicks++;
                if (chase.stagnantTicks >= ANTI_STUCK_TICKS && distance > 4.0D) {
                    Vector3d rawDir = player.position().subtract(unseen.position());
                    if (rawDir.lengthSqr() > 1.0E-6D) {
                        Vector3d dir = rawDir.normalize();
                        double jump = Math.min(7.5D, distance - 2.5D);
                        double nx = unseen.getX() + dir.x * jump;
                        double ny = MathHelper.clamp(unseen.getY() + dir.y * jump, 4.0D, 250.0D);
                        double nz = unseen.getZ() + dir.z * jump;
                        if (Double.isFinite(nx) && Double.isFinite(ny) && Double.isFinite(nz)
                                && world.isLoaded(new BlockPos(nx, ny, nz))) {
                            unseen.setPos(nx, ny, nz);
                        }
                    }
                    chase.stagnantTicks = 0;
                    distance = unseen.distanceTo(player);
                    distFloat = (float) distance;
                    chase.bestDistance = distance;
                }
            }

            chase.lastDistance = distFloat;

            // Честная проверка визуальной видимости сквозь оконное стекло (RayTraceContext.BlockMode.VISUAL)
            if (!chase.spottedVisually && distance <= 28.0D && distance > 4.0D
                    && isPlayerLookingAt(player, unseen) && hasVisualLineOfSight(player, unseen)) {
                chase.spottedVisually = true;
                HorrorEventHandler.playPrivateSound(
                        player,
                        ModSounds.WHISPER.get(),
                        SoundCategory.HOSTILE,
                        unseen.getX(),
                        unseen.getEyeY(),
                        unseen.getZ(),
                        1.35F,
                        0.58F
                );
                syncChaseState(player, chase, 0, 6);
            }

            // ActionBar и dirty-синхронизация дистанции только при реальном изменении блока
            int roundedBlocks = Math.max(0, (int) Math.round(distance));
            if (chase.elapsedTicks % 4 == 0 && roundedBlocks != chase.lastSentBlockDist) {
                chase.lastSentBlockDist = roundedBlocks;
                player.displayClientMessage(
                        new StringTextComponent("I SEE YOU — " + roundedBlocks + " blocks away...")
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        true
                );
                syncChaseState(player, chase, 0, 0);
            }

            // Сердцебиение учащается и усиливается по мере приближения
            chase.heartbeatTimer--;
            if (chase.heartbeatTimer <= 0) {
                float closeness = 1.0F - MathHelper.clamp(distFloat / 65.0F, 0.0F, 1.0F);
                float volume = 0.65F + closeness * 1.45F;
                float pitch = 0.72F + closeness * 0.48F;
                HorrorEventHandler.playPrivateSound(
                        player,
                        ModSounds.HEARTBEAT.get(),
                        SoundCategory.HOSTILE,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        volume,
                        pitch
                );
                chase.heartbeatTimer = Math.max(15, (int) (38 - closeness * 23));
            }

            // Проверка развязки
            if (!chase.willAttack && distance <= 4.0D) {
                // 50% Психологический фейк: мгновенная мёртвая тишина и исчезновение
                unseen.remove();
                player.displayClientMessage(new StringTextComponent(""), true);
                chaseIt.remove();
                HorrorEventHandler.syncPlayer(player);
            } else if (chase.willAttack && distance <= 3.0D) {
                // 50% Атака: чистый вход в финал (проверка живого состояния, спешивание, закрытие GUI)
                if (!player.isAlive() || player.isSpectator()) {
                    unseen.remove();
                    chaseIt.remove();
                    continue;
                }
                preparePlayerForFinale(player);

                chase.behindYouPhase = true;
                chase.behindYouTicks = 0;
                chase.lastDistance = 0.0F;

                // Перемещаем сущность прямо за спину игрока и фиксируем на время скримера
                unseen.setChaseFrozen(true);
                Vector3d back = player.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
                if (Double.isFinite(back.x) && Double.isFinite(back.z)) {
                    double lenSq = back.x * back.x + back.z * back.z;
                    if (lenSq > 1.0E-6D) {
                        double invLen = 1.0D / Math.sqrt(lenSq);
                        unseen.setPos(
                                player.getX() + (back.x * invLen) * 1.4D,
                                player.getY(),
                                player.getZ() + (back.z * invLen) * 1.4D
                        );
                    }
                }

                player.addEffect(new EffectInstance(Effects.BLINDNESS, 30, 0, false, true)); // 1.5 сек
                player.displayClientMessage(
                        new StringTextComponent("BEHIND YOU").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        true
                );
                HorrorEventHandler.playPrivateSound(
                        player,
                        ModSounds.SCREAMER.get(),
                        SoundCategory.HOSTILE,
                        player.getX(),
                        player.getY() + 1.0D,
                        player.getZ(),
                        2.5F,
                        0.72F
                );
                // 2D скример на 0.4 сек (8 тиков) + тряска камеры (12 тиков)
                syncChaseState(player, chase, 8, 12);
            }
        }
    }

    private static boolean hasVisualLineOfSight(ServerPlayerEntity player, UnseenEntity unseen) {
        return HorrorEventHandler.hasDualRayLineOfSight(player, unseen, RayTraceContext.BlockMode.VISUAL);
    }

    private static boolean isPlayerLookingAt(ServerPlayerEntity player, UnseenEntity unseen) {
        Vector3d rawLook = player.getViewVector(1.0F);
        Vector3d rawTo = unseen.getEyePosition(1.0F).subtract(player.getEyePosition(1.0F));
        double lookLenSq = rawLook.lengthSqr();
        double toLenSq = rawTo.lengthSqr();
        if (lookLenSq <= 1.0E-6D || toLenSq <= 1.0E-6D) {
            return false;
        }
        double dot = rawLook.dot(rawTo) / Math.sqrt(lookLenSq * toLenSq);
        return Double.isFinite(dot) && dot > 0.90D;
    }

    private static void preparePlayerForFinale(ServerPlayerEntity player) {
        if (player.isSleeping()) {
            player.stopSleeping();
        }
        if (player.getPose() == Pose.SLEEPING) {
            player.setPose(Pose.STANDING);
        }
        if (player.isPassenger()) {
            player.stopRiding();
        }
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        }
    }

    private static void executeAttackFinale(ServerPlayerEntity player, ServerWorld world, UnseenEntity unseen) {
        if (!player.isAlive() || player.isSpectator()) {
            unseen.remove();
            return;
        }
        preparePlayerForFinale(player);
        if (!player.isCreative()) {
            player.hurt(ModDamageSources.nightmareConsume(unseen), 6.0F);
        }
        player.addEffect(new EffectInstance(Effects.CONFUSION, 80, 0, false, true)); // Тошнота 4 сек
        player.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 90, 0, false, true)); // Оцепенение 4.5 сек
        world.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                unseen.getX(), unseen.getY() + 1.4D, unseen.getZ(),
                24, 0.6D, 1.0D, 0.6D, 0.04D
        );
        unseen.remove();
        player.displayClientMessage(new StringTextComponent(""), true);
    }

    private static void syncChaseState(ServerPlayerEntity player, ActiveChase chase,
                                       int screamerTicks, int cameraShakeTicks) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        int day = (overworld != null) ? HorrorEventHandler.getEffectiveProgressionDay(overworld) : 1;
        HorrorWorldData data = HorrorWorldData.get(player.getLevel());

        boolean peaceful = (overworld != null && overworld.getDifficulty() == Difficulty.PEACEFUL)
                || player.getLevel().getDifficulty() == Difficulty.PEACEFUL;
        int nightmareStart = ModConfig.getNightmareDayInterval();
        boolean nightmare = !peaceful && !data.isCurseCleared() && !data.isParkourActive()
                && day >= nightmareStart && day < ModConfig.getFinalParkourDay()
                && (!data.isPendingNightmare() || data.isDay15Announced());
        int titleMode = (!peaceful && (nightmare || data.isParkourActive()))
                ? Math.max(1, Day15NightmareHandler.getCurrentWindowTitleMode())
                : 0;

        ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                day,
                true,
                chase.lastDistance,
                chase.behindYouPhase,
                nightmare,
                data.isParkourActive(),
                screamerTicks,
                cameraShakeTicks,
                titleMode,
                true,
                data.isCurseCleared(),
                ""
        ), false);
    }

    private static void removeChaseEntity(@Nullable ServerWorld world, UUID entityId) {
        if (world != null) {
            Entity e = world.getEntity(entityId);
            if (e != null && e.isAlive()) {
                e.remove();
            }
        }
    }

    public static void removePlayerCooldown(UUID playerId) {
        if (playerId != null) {
            PLAYER_COOLDOWNS.remove(playerId);
        }
    }

    public static void stopForPlayer(UUID playerId, @Nullable MinecraftServer server) {
        ActiveChase chase = ACTIVE_CHASES.remove(playerId);
        if (chase != null && server != null) {
            removeChaseEntity(server.getLevel(chase.dimension), chase.entityId);
        }
    }

    public static void clearAll(@Nullable MinecraftServer server) {
        if (server != null) {
            for (ActiveChase chase : ACTIVE_CHASES.values()) {
                removeChaseEntity(server.getLevel(chase.dimension), chase.entityId);
            }
        }
        ACTIVE_CHASES.clear();
        PLAYER_COOLDOWNS.clear();
    }

    private static final class ActiveChase {
        private final UUID playerId;
        private final UUID entityId;
        private final RegistryKey<World> dimension;
        private final boolean willAttack;
        private final boolean forcedByCommand;

        private float lastDistance;
        private double bestDistance;
        private int stagnantTicks = 0;
        private int elapsedTicks = 0;
        private int heartbeatTimer = 10;
        private int lastSentBlockDist = -1;
        private boolean behindYouPhase = false;
        private int behindYouTicks = 0;
        private boolean spottedVisually = false;

        private ActiveChase(UUID playerId, UUID entityId, RegistryKey<World> dimension,
                            boolean willAttack, float initialDistance, boolean forcedByCommand) {
            this.playerId = playerId;
            this.entityId = entityId;
            this.dimension = dimension;
            this.willAttack = willAttack;
            this.forcedByCommand = forcedByCommand;
            this.lastDistance = initialDistance;
            this.bestDistance = initialDistance;
        }
    }
}
