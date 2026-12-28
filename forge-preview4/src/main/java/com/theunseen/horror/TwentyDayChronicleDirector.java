package com.theunseen.horror;

import com.theunseen.TheUnseenMod;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.CrawlerEntity;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.MimicEntity;
import com.theunseen.entity.WatcherEntity;
import com.theunseen.horror.sequence.SubterraneanEchoSystem;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.List;

/**
 * Director of the 20-Day Awakening Chronicle (Days 1..20).
 * Triggers one unique milestone per day, unlocks Horror Journal entries,
 * and integrates Watcher (Day 8), Mimic (Day 11), animal disappearance (Day 13),
 * anomalous weather (Day 17), mass hunt (Day 18), ritual preparation (Day 19), and Day 20 finale.
 */
public final class TwentyDayChronicleDirector {

    private TwentyDayChronicleDirector() {
    }

    public static String getDayTitleKey(int day) {
        int clamped = MathHelper.clamp(day, 1, 20);
        return "chronicle.theunseen.day_" + clamped + ".title";
    }

    public static String getDayOmenKey(int day) {
        int clamped = MathHelper.clamp(day, 1, 20);
        return "chronicle.theunseen.day_" + clamped + ".omen";
    }

    public static String formatChronicleSummary(int currentDay, int lastChronicleDay) {
        int displayDay = MathHelper.clamp(currentDay, 1, 20);
        String stage;
        if (displayDay >= 20) {
            stage = "DAY 20 — FINAL RECKONING";
        } else if (displayDay >= 15) {
            stage = "DAYS 15-19 — NIGHTMARE";
        } else if (displayDay >= 10) {
            stage = "DAYS 10-14 — BLOOD MOON & HUNT";
        } else if (displayDay >= 5) {
            stage = "DAYS 5-9 — OBSERVATION";
        } else {
            stage = "DAYS 1-4 — AWAKENING";
        }
        return "Day " + displayDay + "/20 (" + stage + ") | Last milestone triggered: Day " + lastChronicleDay;
    }

    public static void tick(MinecraftServer server, ServerWorld overworld, HorrorWorldData data, int effectiveDay) {
        if (server == null || overworld == null || data == null) {
            return;
        }
        if (overworld.getDifficulty() == Difficulty.PEACEFUL
                || data.isCurseCleared()
                || data.isParkourActive()
                || !ModGameRules.canUnseenSpawn(overworld)) {
            return;
        }

        int targetDay = MathHelper.clamp(effectiveDay, 1, 20);
        if (targetDay <= data.getLastChronicleDay()) {
            return;
        }

        long tod = Math.floorMod(overworld.getDayTime(), 24000L);
        boolean duskOrNight = tod >= 12000L || targetDay == 1 || targetDay == 15 || targetDay == 20 || ModConfig.isFastMode();
        if (!duskOrNight) {
            return;
        }

        List<ServerPlayerEntity> online = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        List<ServerPlayerEntity> targets = new ArrayList<ServerPlayerEntity>();
        for (ServerPlayerEntity p : online) {
            if (HorrorEventHandler.isValidHorrorTarget(p)
                    && ModConfig.isDimensionAllowed(p.getLevel().dimension().location())) {
                targets.add(p);
            }
        }
        if (targets.isEmpty()) {
            return;
        }

        data.setLastChronicleDay(targetDay);

        ServerPlayerEntity focal = targets.get(0);
        for (ServerPlayerEntity p : targets) {
            if (HorrorEventHandler.isValidHorrorTarget(p)) {
                focal = p;
                break;
            }
        }

        for (ServerPlayerEntity p : targets) {
            data.unlockJournalBit(p.getUUID(), HorrorJournalData.dayBit(targetDay));
            p.sendMessage(
                    new TranslationTextComponent(getDayTitleKey(targetDay))
                            .withStyle(targetDay >= 15 ? TextFormatting.DARK_RED : TextFormatting.RED, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
            p.sendMessage(
                    new TranslationTextComponent(getDayOmenKey(targetDay))
                            .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC),
                    Util.NIL_UUID
            );
            RitualManager.syncJournal(p, data, false);
        }

        if (HorrorEventHandler.isValidHorrorTarget(focal)) {
            executeDailyBeat(focal, overworld, data, targetDay);
        }
    }

    private static void executeDailyBeat(ServerPlayerEntity player, ServerWorld overworld, HorrorWorldData data, int day) {
        ServerWorld world = player.getLevel();
        switch (day) {
            case 1:
                // Calm survival debut — subtle whisper & journal ready
                break;
            case 2:
                HorrorEventHandler.triggerFootstepsBehind(player);
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.FOOTSTEPS_BEHIND, 7.0F, 20 * 15);
                break;
            case 3:
                HorrorEventHandler.spawnStalker(player, false, 36.0D, 48.0D, true);
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.STALKER_DISTANT, 9.0F, 20 * 20);
                break;
            case 4:
                HorrorEventHandler.triggerWorldAnomalyOutOfSight(player);
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.WORLD_ANOMALY, 10.0F, 20 * 18);
                break;
            case 5:
                HorrorEventHandler.spawnStalker(player, false, 24.0D, 36.0D, false);
                data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_ENTITY_UNSEEN);
                break;
            case 6:
                HorrorEventHandler.placeCreepySignNearBase(player, day);
                HorrorEventHandler.giveDisappearingNote(player);
                break;
            case 7:
                HorrorEventHandler.triggerWorldAnomalyOutOfSight(player);
                WorldParanoiaDirector.triggerParanoiaEvent(player, false);
                break;
            case 8:
                spawnWatcherNearPlayer(world, player, data);
                break;
            case 9:
                HorrorEventHandler.playPrivateSound(player, ModSounds.FRENZIED_IDLE.get(), SoundCategory.HOSTILE,
                        player.getX() + 10.0D, player.getY(), player.getZ() - 8.0D, 1.35F, 0.56F);
                HorrorEventHandler.playPrivateSound(player, ModSounds.AMBIENT_STRUCTURE_CREAK.get(), SoundCategory.AMBIENT,
                        player.getX() - 6.0D, player.getY() + 1.0D, player.getZ() + 6.0D, 1.25F, 0.68F);
                break;
            case 10:
                ISeeYouTracker.start(player, ISeeYouTracker.FinaleMode.ATTACK, true);
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.I_SEE_YOU, 18.0F, 20 * 25);
                break;
            case 11:
                spawnMimicNearPlayer(world, player, data);
                break;
            case 12:
                HorrorEventHandler.playPrivateSound(player, ModSounds.AMBIENT_RADIO_TOWER.get(), SoundCategory.AMBIENT,
                        player.getX(), player.getY() + 6.0D, player.getZ(), 1.2F, 0.85F);
                AnomalousWeatherManager.trigger(overworld, AnomalousWeatherManager.WEATHER_ASH, 20 * 90, true);
                break;
            case 13:
                day13Silence(world, player);
                break;
            case 14:
                HorrorEventHandler.playPrivateSound(player, ModSounds.GOD_AMBIENT.get(), SoundCategory.HOSTILE,
                        player.getX(), player.getY() + 6.0D, player.getZ(), 1.65F, 0.62F);
                ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_MOON_OVERRIDE, 2400, 1.0F, 1);
                HorrorEventHandler.triggerWorldCorruption(player);
                break;
            case 15:
                ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_GLITCH_BURST, 40, 0.80F, 0);
                break;
            case 16:
                Day15NightmareHandler.spawnHallucination(player);
                HorrorEventHandler.playPrivateSound(player, ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE,
                        player.getX(), player.getY(), player.getZ(), 1.45F, 0.78F);
                break;
            case 17:
                AnomalousWeatherManager.trigger(overworld, AnomalousWeatherManager.WEATHER_CRIMSON_CALM, 20 * 120, true);
                if (player.getY() < 48.0D && !world.canSeeSky(player.blockPosition())) {
                    SubterraneanEchoSystem.triggerTestEcho(player);
                } else {
                    WorldParanoiaDirector.triggerParanoiaEvent(player, true);
                }
                break;
            case 18:
                spawnMassHuntWave(world, player, data);
                break;
            case 19:
                HorrorEventHandler.playPrivateSound(player, ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE,
                        player.getX(), player.getY() + 14.0D, player.getZ(), 1.35F, 0.45F);
                ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_MOON_OVERRIDE, 2400, 1.0F, 2);
                player.sendMessage(new TranslationTextComponent("message.theunseen.day19_ritual_hint")
                        .withStyle(TextFormatting.GOLD, TextFormatting.ITALIC), Util.NIL_UUID);
                break;
            case 20:
                HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "survive_20_days"));
                // HorrorParkourManager triggers the final Void ascent & endings
                break;
            default:
                break;
        }
    }

    private static void spawnWatcherNearPlayer(ServerWorld world, ServerPlayerEntity player, HorrorWorldData data) {
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        double dist = 22.0D + world.random.nextDouble() * 14.0D;
        int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
        int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
        int sy = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (!world.isLoaded(new BlockPos(sx, sy, sz))) {
            return;
        }
        WatcherEntity watcher = ModEntities.WATCHER.get().create(world);
        if (watcher != null) {
            watcher.moveTo(sx + 0.5D, sy, sz + 0.5D, 0.0F, 0.0F);
            watcher.setState(WatcherEntity.STATE_HORIZON_SILHOUETTE);
            world.addFreshEntity(watcher);
            data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_ENTITY_WATCHER);
            HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "encounter_watcher"));
        }
    }

    private static void spawnMimicNearPlayer(ServerWorld world, ServerPlayerEntity player, HorrorWorldData data) {
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        double dist = 16.0D + world.random.nextDouble() * 10.0D;
        int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
        int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
        int sy = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (!world.isLoaded(new BlockPos(sx, sy, sz))) {
            return;
        }
        MimicEntity mimic = ModEntities.MIMIC.get().create(world);
        if (mimic != null) {
            mimic.moveTo(sx + 0.5D, sy, sz + 0.5D, 0.0F, 0.0F);
            world.addFreshEntity(mimic);
            data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_ENTITY_MIMIC);
            HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "encounter_mimic"));
        }
    }

    /** Non-destructive Day 13: atmosphere only; no scans or mutation of real animals. */
    private static void day13Silence(ServerWorld world, ServerPlayerEntity player) {
        if (world == null || player == null || !player.isAlive()) return;
        ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 100, 0.8F, CinematicCuePacket.AUX_FARM_ILLUSION);
        HorrorEventHandler.playPrivateSound(player, ModSounds.WHISPER.get(), SoundCategory.AMBIENT,
                player.getX(), player.getY(), player.getZ(), 1.0F, 0.52F);
    }

    private static void spawnMassHuntWave(ServerWorld world, ServerPlayerEntity player, HorrorWorldData data) {
        double baseAngle = world.random.nextDouble() * Math.PI * 2.0D;
        int sx1 = MathHelper.floor(player.getX() + Math.cos(baseAngle) * 20.0D);
        int sz1 = MathHelper.floor(player.getZ() + Math.sin(baseAngle) * 20.0D);
        int sy1 = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx1, sz1);
        if (world.isLoaded(new BlockPos(sx1, sy1, sz1))) {
            FrenziedEntity f = ModEntities.FRENZIED.get().create(world);
            if (f != null) {
                f.moveTo(sx1 + 0.5D, sy1, sz1 + 0.5D, 0.0F, 0.0F);
                world.addFreshEntity(f);
                f.triggerAlertOnPlayer(player, false);
            }
        }
        int sx2 = MathHelper.floor(player.getX() + Math.cos(baseAngle + 2.2D) * 18.0D);
        int sz2 = MathHelper.floor(player.getZ() + Math.sin(baseAngle + 2.2D) * 18.0D);
        int sy2 = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx2, sz2);
        if (world.isLoaded(new BlockPos(sx2, sy2, sz2))) {
            CrawlerEntity c = ModEntities.CRAWLER.get().create(world);
            if (c != null) {
                c.moveTo(sx2 + 0.5D, sy2, sz2 + 0.5D, 0.0F, 0.0F);
                c.setTarget(player);
                world.addFreshEntity(c);
                data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_ENTITY_CRAWLER);
                HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "encounter_crawler"));
            }
        }
        world.playSound(null, player.getX(), player.getY() + 2.0D, player.getZ(),
                ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.2F, 0.6F);
    }
}
