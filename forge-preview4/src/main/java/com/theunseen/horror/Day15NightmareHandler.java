package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Day15NightmareHandler {

    private static int windowTitleMode = 1;
    private static int titleSwitchCooldown = 20 * 18;
    private static int coordMessageCooldown = 20 * 45;
    private static int torchBreakCooldown = 20 * 35;
    private static int hallucinationCooldown = 20 * 28;
    private static int hunterCooldown = 20 * 70;
    private static int iSeeYouNightmareCooldown = 20 * 95;
    private static int paranoiaNightmareCooldown = 20 * 120;

    private Day15NightmareHandler() {
    }

    public static int getCurrentWindowTitleMode() {
        return windowTitleMode;
    }

    public static void resetTimers() {
        windowTitleMode = 0;
        titleSwitchCooldown = 20 * 18;
        coordMessageCooldown = 20 * 45;
        torchBreakCooldown = 20 * 35;
        hallucinationCooldown = 20 * 28;
        hunterCooldown = 20 * 70;
        iSeeYouNightmareCooldown = 20 * 95;
        paranoiaNightmareCooldown = 20 * 120;
    }

    public static void tick(MinecraftServer server, ServerWorld overworld, HorrorWorldData data, int effectiveDay) {
        if (overworld.getDifficulty() == Difficulty.PEACEFUL || data.isCurseCleared() || data.isParkourActive()) {
            return;
        }
        int nightmareStart = ModConfig.getNightmareDayInterval();
        boolean inNightmareWindow = effectiveDay >= nightmareStart && effectiveDay < ModConfig.getFinalParkourDay();
        if (!inNightmareWindow && !data.isPendingNightmare()) {
            return;
        }

        List<ServerPlayerEntity> players = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        if (players.isEmpty()) {
            if (!data.isDay15Announced() && !data.isPendingNightmare()) {
                data.setPendingNightmare(true);
            }
            return;
        }

        // Проверяем, есть ли хотя бы один живой игрок в Обычном мире (Overworld)
        boolean anyPlayerInOverworld = false;
        for (ServerPlayerEntity p : players) {
            if (p.isAlive() && !p.isSpectator() && p.getLevel() == overworld) {
                anyPlayerInOverworld = true;
                break;
            }
        }

        // Отложенный триггер 15-й ночи: если все в Незере/Энде — ждём возврата в Overworld и первой ночи
        if (!data.isDay15Announced()) {
            if (!anyPlayerInOverworld) {
                if (!data.isPendingNightmare()) {
                    data.setPendingNightmare(true);
                }
                return;
            }
            if (data.isPendingNightmare()) {
                long tod = overworld.getDayTime() % 24000L;
                boolean isNight = tod >= 12500L && tod <= 23500L;
                if (!isNight) {
                    return;
                }
                data.setPendingNightmare(false);
            }
            data.setDay15Announced(true);
            windowTitleMode = 1;
            for (ServerPlayerEntity player : players) {
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.day15_start")
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
                player.getLevel().playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.0F, 0.52F
                );
            }
            HorrorEventHandler.syncAllPlayers(server);
        }

        // 1. Удерживаем вечную грозовую ночь, сохраняя при этом ход дней (15 -> 16 -> ... -> 20)
        long dayTime = Math.max(0L, overworld.getDayTime());
        long dayIndex = dayTime / 24000L;
        long timeOfDay = Math.floorMod(dayTime, 24000L);
        if (timeOfDay < 13500L) {
            overworld.setDayTime(dayIndex * 24000L + 13500L);
        }
        if (!overworld.isThundering() || !overworld.isRaining()) {
            overworld.setWeatherParameters(0, 6000, true, true);
        }

        // 2. Каждый тик принудительно снимаем ночное зрение со всех игроков
        for (ServerPlayerEntity player : players) {
            if (player.hasEffect(Effects.NIGHT_VISION)) {
                player.removeEffect(Effects.NIGHT_VISION);
            }
        }

        Random random = overworld.random;

        // 3. Периодическая смена заголовка окна (I SEE YOU / DON'T CLOSE THE GAME / I SEE YOU, <user>)
        if (--titleSwitchCooldown <= 0) {
            windowTitleMode = 1 + random.nextInt(3);
            HorrorEventHandler.syncAllPlayers(server);
            titleSwitchCooldown = 20 * (16 + random.nextInt(18));
        }

        // 4. Пугающие сообщения в чат с реальными координатами игрока
        if (--coordMessageCooldown <= 0) {
            for (ServerPlayerEntity player : players) {
                if (HorrorEventHandler.isValidHorrorTarget(player) && !HorrorEventHandler.hasRespawnGrace(player)) {
                    sendNightmareChatMessage(player, random);
                }
            }
            coordMessageCooldown = ModConfig.scaleCooldownTicks(20 * (40 + random.nextInt(35)));
        }

        // 5. Массовое выбивание факелов вокруг игроков
        if (--torchBreakCooldown <= 0) {
            for (ServerPlayerEntity player : players) {
                if (HorrorEventHandler.isValidHorrorTarget(player) && !HorrorEventHandler.hasRespawnGrace(player)) {
                    shatterTorchesAround(player, 12);
                }
            }
            torchBreakCooldown = ModConfig.scaleCooldownTicks(20 * (35 + random.nextInt(30)));
        }

        // 6. Спавн теней-галлюцинаций, бегущих на игрока и растворяющихся в 1 блоке
        if (--hallucinationCooldown <= 0 && ModGameRules.canUnseenSpawn(overworld)) {
            for (ServerPlayerEntity player : players) {
                if (HorrorEventHandler.isValidHorrorTarget(player) && !HorrorEventHandler.hasRespawnGrace(player)) {
                    spawnHallucination(player);
                }
            }
            hallucinationCooldown = ModConfig.scaleCooldownTicks(20 * (25 + random.nextInt(25)));
        }

        // 7. Спавн агрессивного UnseenEntity с контекстным выбором сцены (дом / шахта / открытая ночь)
        if (--hunterCooldown <= 0 && ModGameRules.canUnseenSpawn(overworld)) {
            for (ServerPlayerEntity player : players) {
                if (HorrorEventHandler.isValidHorrorTarget(player)
                        && !HorrorEventHandler.hasRespawnGrace(player)
                        && !ISeeYouTracker.isActiveFor(player.getUUID())) {
                    EnvironmentAnalyzer.ContextSnapshot snap = EnvironmentAnalyzer.analyze(player);
                    if (snap.zone == EnvironmentAnalyzer.ZoneType.ENCLOSED_HOUSE && random.nextFloat() < 0.45F) {
                        if (!com.theunseen.horror.sequence.CabinSiegeSequence.start(player, false)) {
                            spawnDay15Hunter(player);
                        }
                    } else if (snap.zone == EnvironmentAnalyzer.ZoneType.DEEP_MINE && random.nextFloat() < 0.45F) {
                        com.theunseen.horror.sequence.SubterraneanEchoSystem.triggerTestEcho(player);
                        spawnDay15Hunter(player);
                    } else {
                        spawnDay15Hunter(player);
                    }
                }
            }
            hunterCooldown = ModConfig.scaleCooldownTicks(20 * (65 + random.nextInt(45)));
        }

        // 8. Повышенная частота трекера I SEE YOU на 15–19 днях
        if (--iSeeYouNightmareCooldown <= 0 && ModGameRules.canUnseenSpawn(overworld)) {
            ServerPlayerEntity victim = players.get(random.nextInt(players.size()));
            if (HorrorEventHandler.isValidHorrorTarget(victim)
                    && !HorrorEventHandler.hasRespawnGrace(victim)
                    && ISeeYouTracker.canStartAutomatically(victim.getUUID())) {
                ISeeYouTracker.start(victim, ISeeYouTracker.FinaleMode.RANDOM, false);
            }
            iSeeYouNightmareCooldown = ModConfig.scaleCooldownTicks(20 * (85 + random.nextInt(60)));
        }

        // 9. Редкий психологический газлайтинг базы
        if (--paranoiaNightmareCooldown <= 0) {
            ServerPlayerEntity victim = players.get(random.nextInt(players.size()));
            if (HorrorEventHandler.isValidHorrorTarget(victim) && !HorrorEventHandler.hasRespawnGrace(victim)) {
                WorldParanoiaDirector.triggerParanoiaEvent(victim, false);
            }
            paranoiaNightmareCooldown = ModConfig.scaleCooldownTicks(20 * (180 + random.nextInt(120)));
        }
    }

    private static void sendNightmareChatMessage(ServerPlayerEntity player, Random random) {
        int roll = random.nextInt(3);
        String msg;
        if (roll == 0) {
            BlockPos p = player.blockPosition();
            msg = "§4§lI SEE YOU AT X: " + p.getX() + " Y: " + p.getY() + " Z: " + p.getZ();
        } else if (roll == 1) {
            msg = "§4IT IS IN YOUR HOUSE";
        } else {
            msg = "§4DON'T TURN AROUND";
        }

        player.sendMessage(new StringTextComponent(msg), Util.NIL_UUID);
        HorrorEventHandler.playPrivateSound(
                player, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                player.getX(), player.getY(), player.getZ(), 1.4F, 0.58F
        );

        // Лёгкая тряска камеры на 0.5 сек
        if (player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(player.getLevel());
        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        int day = (overworld != null)
                ? HorrorEventHandler.getEffectiveProgressionDay(overworld)
                : 1;
        ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                day,
                ISeeYouTracker.isActiveFor(player.getUUID()),
                ISeeYouTracker.getCurrentDistance(player.getUUID()),
                ISeeYouTracker.isBehindYouPhase(player.getUUID()),
                true,
                data.isParkourActive(),
                0,
                10,
                windowTitleMode,
                true,
                data.isCurseCleared(),
                ""
        ), false);
    }

    private static void shatterTorchesAround(ServerPlayerEntity player, int radius) {
        ServerWorld world = player.getLevel();
        if (!HorrorEventHandler.canModifyWorldBlocks(world, null)) {
            return;
        }
        BlockPos center = player.blockPosition();
        int broken = 0;
        int radiusSq = radius * radius;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radiusSq) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!HorrorEventHandler.isSafeBreakableBlock(world, pos, null)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(pos);
                    if (state.is(ModTags.STALKER_BREAKABLE_LIGHTS)) {
                        world.destroyBlock(pos, true);
                        broken++;
                        if (broken >= 6) {
                            return;
                        }
                    }
                }
            }
        }
    }

    public static boolean spawnHallucination(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        if (HorrorEventHandler.countAliveUnseenForPlayer(world, player.getUUID(), 80.0D) >= 1) {
            return false;
        }
        Vector3d look = player.getLookAngle();
        double baseAngle = Math.atan2(look.z, look.x);
        double offsetAngle = baseAngle + (player.getRandom().nextDouble() - 0.5D) * Math.toRadians(110.0D);
        double dist = 10.0D + player.getRandom().nextDouble() * 6.0D;

        int sx = MathHelper.floor(player.getX() + Math.cos(offsetAngle) * dist);
        int sz = MathHelper.floor(player.getZ() + Math.sin(offsetAngle) * dist);
        BlockPos spawnPos = HorrorEventHandler.findSafeGroundPos(world, sx, MathHelper.floor(player.getY()), sz, 5);
        if (spawnPos == null) {
            return false;
        }

        UnseenEntity shadow = ModEntities.UNSEEN.get().create(world);
        if (shadow == null) {
            return false;
        }

        shadow.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
        shadow.setMode(UnseenEntity.MODE_HALLUCINATION);
        shadow.setTargetPlayer(player);
        return world.addFreshEntity(shadow);
    }

    private static void spawnDay15Hunter(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        if (HorrorEventHandler.countAliveUnseenForPlayer(world, player.getUUID(), 80.0D) >= 1
                || HorrorEventHandler.countActiveHorrorsNear(world, player.blockPosition(), 64.0D) >= ModConfig.getMaxHorrorsPerPlayer()) {
            return;
        }

        double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
        double dist = 16.0D + player.getRandom().nextDouble() * 10.0D;
        int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
        int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
        BlockPos spawnPos = HorrorEventHandler.findSafeGroundPos(world, sx, MathHelper.floor(player.getY()), sz, 8);
        if (spawnPos == null) {
            return;
        }

        UnseenEntity hunter = ModEntities.UNSEEN.get().create(world);
        if (hunter == null) {
            return;
        }

        hunter.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
        hunter.setMode(UnseenEntity.MODE_AGGRESSIVE_DAY15);
        hunter.setTargetPlayer(player);
        world.addFreshEntity(hunter);
    }
}
