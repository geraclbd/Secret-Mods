package com.theunseen.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.Day15NightmareHandler;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorPacingEngine;
import com.theunseen.horror.HorrorParkourManager;
import com.theunseen.horror.ISeeYouTracker;
import com.theunseen.horror.TwentyDayChronicleDirector;
import com.theunseen.horror.VoiceNoiseDispatcher;
import com.theunseen.horror.WorldParanoiaDirector;
import com.theunseen.horror.sequence.BedsideNightmareSequence;
import com.theunseen.horror.sequence.CabinSiegeSequence;
import com.theunseen.horror.sequence.SubterraneanEchoSystem;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public final class UnseenCommand {

    private UnseenCommand() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("unseenvoice")
                .executes(ctx -> executeVoiceConsent(ctx, "status"))
                .then(Commands.literal("status").executes(ctx -> executeVoiceConsent(ctx, "status")))
                .then(Commands.literal("consent").executes(ctx -> executeVoiceConsent(ctx, "consent")))
                .then(Commands.literal("revoke").executes(ctx -> executeVoiceConsent(ctx, "revoke"))));
        dispatcher.register(
                Commands.literal("unseen")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("day")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("day", IntegerArgumentType.integer(1, 20))
                                        .executes(UnseenCommand::executeSetDay)))
                        .then(Commands.literal("iseeu")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> executeISeeYou(ctx, ISeeYouTracker.FinaleMode.RANDOM))
                                .then(Commands.literal("fake")
                                        .executes(ctx -> executeISeeYou(ctx, ISeeYouTracker.FinaleMode.FAKE)))
                                .then(Commands.literal("attack")
                                        .executes(ctx -> executeISeeYou(ctx, ISeeYouTracker.FinaleMode.ATTACK))))
                        .then(Commands.literal("trigger")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("anomaly")
                                        .executes(UnseenCommand::executeTriggerAnomaly))
                                .then(Commands.literal("stalker")
                                        .executes(UnseenCommand::executeTriggerStalker))
                                .then(Commands.literal("freeze")
                                        .executes(UnseenCommand::executeTriggerFreeze))
                                .then(Commands.literal("sign")
                                        .executes(UnseenCommand::executeTriggerSign))
                                .then(Commands.literal("note")
                                        .executes(UnseenCommand::executeTriggerNote))
                                .then(Commands.literal("turn")
                                        .executes(UnseenCommand::executeTriggerTurn))
                                .then(Commands.literal("hallucination")
                                        .executes(UnseenCommand::executeTriggerHallucination))
                                .then(Commands.literal("frenzied")
                                        .executes(UnseenCommand::executeTriggerFrenzied))
                                .then(Commands.literal("paranoia")
                                        .executes(UnseenCommand::executeTriggerParanoia))
                                .then(Commands.literal("voice")
                                        .then(Commands.literal("talk")
                                                .executes(ctx -> executeTriggerVoice(ctx, false)))
                                        .then(Commands.literal("scream")
                                                .executes(ctx -> executeTriggerVoice(ctx, true)))))
                        .then(Commands.literal("test")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("bedside")
                                        .executes(UnseenCommand::executeTestBedside))
                                .then(Commands.literal("siege")
                                        .executes(UnseenCommand::executeTestSiege))
                                .then(Commands.literal("echo")
                                        .executes(UnseenCommand::executeTestEcho))
                                .then(Commands.literal("gui")
                                        .executes(UnseenCommand::executeTestGui))
                                .then(Commands.literal("glitch")
                                        .executes(UnseenCommand::executeTestGlitch))
                                .then(Commands.literal("blood_moon")
                                        .executes(ctx -> executeTestMoon(ctx, 1)))
                                .then(Commands.literal("eye_moon")
                                        .executes(ctx -> executeTestMoon(ctx, 2)))
                                .then(Commands.literal("nightmare")
                                        .executes(UnseenCommand::executeNightmare)))
                        .then(Commands.literal("nightmare")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeNightmare))
                        .then(Commands.literal("status")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeStatus))
                        .then(Commands.literal("chronicle")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeChronicle))
                        .then(Commands.literal("escape")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeEscape))
                        .then(Commands.literal("parkour")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeParkour))
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeReset))
                        .then(Commands.literal("diag")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeDiag))
                        .then(Commands.literal("ngplus")
                                .requires(source -> source.hasPermission(2))
                                .executes(UnseenCommand::executeNgPlus))
                        .then(Commands.literal("sanity")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, 100))
                                        .executes(UnseenCommand::executeSetSanity)))
                        .then(Commands.literal("spawn")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("crawler").executes(ctx -> executeSpawnNew(ctx, "crawler")))
                                .then(Commands.literal("mimic").executes(ctx -> executeSpawnNew(ctx, "mimic")))
                                .then(Commands.literal("watcher").executes(ctx -> executeSpawnNew(ctx, "watcher")))
                                .then(Commands.literal("faceless").executes(ctx -> executeSpawnNew(ctx, "faceless")))
                                .then(Commands.literal("hollow").executes(ctx -> executeSpawnNew(ctx, "hollow")))
                                .then(Commands.literal("smiling_one").executes(ctx -> executeSpawnNew(ctx, "smiling_one")))
                                .then(Commands.literal("ceiling_dweller").executes(ctx -> executeSpawnNew(ctx, "ceiling_dweller")))
                                .then(Commands.literal("sleepless").executes(ctx -> executeSpawnNew(ctx, "sleepless")))
                                .then(Commands.literal("rootborn").executes(ctx -> executeSpawnNew(ctx, "rootborn")))
                                .then(Commands.literal("thousand_eyes").executes(ctx -> executeSpawnNew(ctx, "thousand_eyes")))
                                .then(Commands.literal("error_entity").executes(ctx -> executeSpawnNew(ctx, "error_entity")))
                                .then(Commands.literal("weeping_mother").executes(ctx -> executeSpawnNew(ctx, "weeping_mother")))
                                .then(Commands.literal("colossus").executes(ctx -> executeSpawnNew(ctx, "colossus")))
                                .then(Commands.literal("other_you").executes(ctx -> executeSpawnNew(ctx, "other_you")))
                                .then(Commands.literal("the_nothing").executes(ctx -> executeSpawnNew(ctx, "the_nothing"))))
                        .then(Commands.literal("event")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("id", IntegerArgumentType.integer(1, 20))
                                        .executes(UnseenCommand::executeParanormalEvent)))
                        .then(Commands.literal("day21")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> {
                                    boolean started = com.theunseen.horror.Day21EndlessDirector.activateDay21(ctx.getSource().getServer(), true);
                                    if (!started) ctx.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
                                    return started ? 1 : 0;
                                }))
                        .then(Commands.literal("false_awakening")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> {
                                    ServerPlayerEntity p = ctx.getSource().getPlayerOrException();
                                    return com.theunseen.dimension.FalseAwakeningManager.startNow(p, p.blockPosition()) ? 1 : 0;
                                }))
                        .then(Commands.literal("difficulty")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("atmospheric").executes(ctx -> executeDifficulty(ctx, "ATMOSPHERIC")))
                                .then(Commands.literal("normal").executes(ctx -> executeDifficulty(ctx, "NORMAL")))
                                .then(Commands.literal("nightmare").executes(ctx -> executeDifficulty(ctx, "NIGHTMARE")))
                                .then(Commands.literal("unseen").executes(ctx -> executeDifficulty(ctx, "UNSEEN"))))
                        .then(Commands.literal("ending")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("banishment")
                                        .executes(ctx -> executeEnding(ctx, "banishment")))
                                .then(Commands.literal("sealed")
                                        .executes(ctx -> executeEnding(ctx, "sealed")))
                                .then(Commands.literal("abyssal")
                                        .executes(ctx -> executeEnding(ctx, "abyssal"))))
                        .then(Commands.literal("journal")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("unlock_all")
                                        .executes(UnseenCommand::executeJournalUnlockAll)))
                        .then(Commands.literal("weather")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("none")
                                        .executes(ctx -> executeWeather(ctx, 0)))
                                .then(Commands.literal("ash")
                                        .executes(ctx -> executeWeather(ctx, 1)))
                                .then(Commands.literal("crimson_calm")
                                        .executes(ctx -> executeWeather(ctx, 2))))
                        .then(Commands.literal("nightfall")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("kit")
                                        .then(Commands.literal("tier1").executes(ctx -> executeNightfallKit(ctx, 1)))
                                        .then(Commands.literal("tier2").executes(ctx -> executeNightfallKit(ctx, 2)))
                                        .then(Commands.literal("tier3").executes(ctx -> executeNightfallKit(ctx, 3)))
                                        .then(Commands.literal("tier4").executes(ctx -> executeNightfallKit(ctx, 4)))))
        );
    }

    private static int executeVoiceConsent(CommandContext<CommandSource> ctx, String action) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
        java.util.UUID id = player.getUUID();
        if ("revoke".equals(action)) {
            com.theunseen.compat.voicechat.VoicechatCompat.onPlayerLogout(id);
            ctx.getSource().sendSuccess(new TranslationTextComponent("command.theunseen.voice.revoked"), false);
            return 1;
        }
        if ("consent".equals(action)) {
            if (!ModConfig.isVoicechatIntegrationEnabled()
                    || !com.theunseen.compat.voicechat.VoicechatCompat.isVoicechatLoaded()) {
                ctx.getSource().sendFailure(new TranslationTextComponent("command.theunseen.voice.unavailable"));
                return 0;
            }
            com.theunseen.compat.voicechat.VoiceConsent.grant(id);
            ctx.getSource().sendSuccess(new TranslationTextComponent("command.theunseen.voice.granted"), false);
            return 1;
        }
        String status = ModConfig.isVoicechatIntegrationEnabled()
                && com.theunseen.compat.voicechat.VoicechatCompat.isVoicechatLoaded()
                && com.theunseen.compat.voicechat.VoiceConsent.current(id) != 0L
                ? "command.theunseen.voice.active" : "command.theunseen.voice.inactive";
        ctx.getSource().sendSuccess(new TranslationTextComponent(status), false);
        ctx.getSource().sendSuccess(new TranslationTextComponent("command.theunseen.voice.explain"), false);
        return 1;
    }

    private static int executeSetDay(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        MinecraftServer server = context.getSource().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return 0;
        }

        int desiredDay = IntegerArgumentType.getInteger(context, "day");
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if ((desiredDay >= 20 && data.isParkourActive()) || data.isDay21Active() || data.isDay21Completed() || data.isDay21Unlocked()
                || data.isCurseCleared() || data.isFinalParkourCompleted()) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
            return 0;
        }

        // Recovery is deliberately non-destructive: do not change daylight or reissue a reward.
        if (data.needsCampaignReview()) {
            long confirmed = (ModConfig.toRawWorldDay(desiredDay) - 1L) * com.theunseen.data.CampaignRules.DAY;
            data.forceProgressionDayTime(confirmed);
            int restored = HorrorEventHandler.getEffectiveProgressionDay(overworld);
            data.setLastChronicleDay(Math.min(restored, data.getLastChronicleDay()));
            HorrorEventHandler.syncAllPlayers(server);
            context.getSource().sendSuccess(new TranslationTextComponent("message.theunseen.resumed", restored), true);
            return 1;
        }

        // Если переходим с 20-го дня (активного паркура) на ранний день — корректно сворачиваем паркур и возвращаем игроков
        if (desiredDay < 20 && (data.isParkourActive() || data.isParkourGenerated())) {
            HorrorParkourManager.exitParkourAndCleanup(server);
        }

        int rawDay = ModConfig.toRawWorldDay(desiredDay);
        long timeOfDay = (desiredDay >= 10) ? 14000L : 1000L;
        long targetDayTime = (rawDay - 1L) * 24000L + timeOfDay;
        overworld.setDayTime(targetDayTime);
        data.forceProgressionDayTime(targetDayTime);
        desiredDay = com.theunseen.data.CampaignRules.day(targetDayTime, ModConfig.isFastMode());

        data.setCurseCleared(false);
        data.setPendingNightmare(false);
        data.setLastChronicleDay(Math.max(0, desiredDay - 1));
        if (desiredDay < 15) {
            data.setDay15Announced(false);
            Day15NightmareHandler.resetTimers();
            overworld.setWeatherParameters(12000, 0, false, false);
        } else if (desiredDay < 20) {
            data.setDay15Announced(false);
        }

        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] World set to Day " + desiredDay + ".")
                        .withStyle(TextFormatting.RED),
                true
        );

        if (desiredDay >= 20) {
            player.sendMessage(
                    new TranslationTextComponent(TwentyDayChronicleDirector.getDayTitleKey(20))
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                    net.minecraft.util.Util.NIL_UUID
            );
            player.sendMessage(
                    new TranslationTextComponent(TwentyDayChronicleDirector.getDayOmenKey(20))
                            .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC),
                    net.minecraft.util.Util.NIL_UUID
            );
            data.setLastChronicleDay(20);
            HorrorParkourManager.startParkour(server, player);
        } else {
            HorrorEventHandler.syncAllPlayers(server);
        }
        return 1;
    }

    private static int executeISeeYou(CommandContext<CommandSource> context,
                                      ISeeYouTracker.FinaleMode mode) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean started = ISeeYouTracker.start(player, mode, true);
        if (!started) {
            context.getSource().sendFailure(
                    new StringTextComponent("[The Unseen] I SEE YOU is already active for you.")
            );
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Started I SEE YOU tracker (mode: " + mode.name() + ").")
                        .withStyle(TextFormatting.DARK_RED),
                false
        );
        return 1;
    }

    private static int executeTriggerAnomaly(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        HorrorEventHandler.triggerFootstepsBehind(player);
        boolean blockAnomaly = HorrorEventHandler.triggerWorldAnomalyOutOfSight(player);
        HorrorEventHandler.triggerFakeAdvancement(player);

        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Anomaly triggered (footsteps + fake advancement"
                        + (blockAnomaly ? " + out-of-FOV torch/door" : "") + ").")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerStalker(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        UnseenEntity stalker = HorrorEventHandler.spawnStalker(player, true);
        if (stalker == null) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Could not find valid stalker spawn position."));
            return 0;
        }
        int dist = (int) Math.round(stalker.distanceTo(player));
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Stalker spawned " + dist + " blocks away at ("
                        + stalker.blockPosition().getX() + ", "
                        + stalker.blockPosition().getY() + ", "
                        + stalker.blockPosition().getZ() + ").")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerFreeze(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        int count = HorrorEventHandler.triggerMobFreeze(player);
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Frozen " + count + " peaceful mob(s) for 4 seconds.")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerSign(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        ServerWorld overworld = context.getSource().getServer().getLevel(World.OVERWORLD);
        int day = (overworld != null)
                ? HorrorEventHandler.getEffectiveProgressionDay(overworld)
                : 1;
        boolean placed = HorrorEventHandler.placeCreepySignNearBase(player, day);
        if (!placed) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Could not find clear ground near your base for a sign."));
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Placed creepy sign near your base.").withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerNote(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean given = HorrorEventHandler.giveDisappearingNote(player);
        if (!given) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Your inventory is full."));
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Note placed into your inventory (disappears in 10 seconds).")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerTurn(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean triggered = HorrorEventHandler.triggerForcedTurnBehind(player);
        if (!triggered) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Failed to spawn stalker behind you."));
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Forced camera turn triggered.").withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerHallucination(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean ok = Day15NightmareHandler.spawnHallucination(player);
        if (!ok) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Could not find spawn ground for hallucination."));
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Hallucination shadow spawned.").withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerFrenzied(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        FrenziedEntity frenzied = HorrorEventHandler.spawnFrenziedNear(player, true);
        if (frenzied == null) {
            context.getSource().sendFailure(new StringTextComponent("[The Unseen] Could not find spawn ground for Frenzied."));
            return 0;
        }
        int dist = (int) Math.round(frenzied.distanceTo(player));
        String creativeHint = player.isCreative()
                ? " (Switch to Survival so it can detect and chase you!)"
                : " (Stay crouched & hidden, or make noise to trigger its light-speed rush!)";
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Frenzied monster spawned " + dist + " blocks away at ("
                        + frenzied.blockPosition().getX() + ", "
                        + frenzied.blockPosition().getY() + ", "
                        + frenzied.blockPosition().getZ() + ")." + creativeHint)
                        .withStyle(TextFormatting.DARK_RED),
                false
        );
        return 1;
    }

    private static int executeStatus(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        ServerWorld overworld = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (overworld == null) {
            return 0;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        int nearbyFrenzied = player.getLevel().getEntitiesOfClass(
                FrenziedEntity.class,
                player.getBoundingBox().inflate(64.0D),
                FrenziedEntity::isAlive
        ).size();

        String phase;
        if (data.isCurseCleared()) {
            phase = "CURSE CLEARED";
        } else if (data.isParkourActive()) {
            phase = "DAY 20 SKY PARKOUR (Hearts left: " + data.getRemainingHeartsCount() + ")";
        } else if (effectiveDay >= 15) {
            phase = "DAY 15-19 NIGHTMARE";
        } else if (effectiveDay >= 10) {
            phase = "DAYS 10-14: SIEGE (BLOOD MOON)";
        } else if (effectiveDay >= 5) {
            phase = "DAYS 5-9: PRESENCE";
        } else {
            phase = "DAYS 1-4: SHADOWS";
        }

        context.getSource().sendSuccess(
                new StringTextComponent(
                        "§4§l[The Unseen Status]\n"
                                + "§7Day: §f" + effectiveDay + " §7| Phase: §c" + phase + "\n"
                                + "§7Paranoia: §c" + HorrorEventHandler.getPlayerParanoiaLevel(player.getUUID()) + "/100"
                                + " §7| FastMode: §f" + ModConfig.isFastMode()
                                + " §7| Daily Frenzied: §f" + ModConfig.isDailyFrenziedEnabled()
                                + " §7| Nearby Frenzied: §c" + nearbyFrenzied + "\n"
                                + "§7GameRules: spawn=§f" + ModGameRules.canUnseenSpawn(overworld)
                                + "§7, worldChanges=§f" + ModGameRules.canModifyWorld(overworld)
                                + "§7, countdown=§f" + ModGameRules.isCountdownEnabled(overworld) + "\n"
                                + "§7I SEE YOU Active: §f" + ISeeYouTracker.isActiveFor(player.getUUID()) + "\n"
                                + "§7" + HorrorPacingEngine.formatStatus(player)
                ),
                false
        );
        return 1;
    }

    private static int executeTestBedside(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean ok = BedsideNightmareSequence.start(player, player.blockPosition(), true);
        if (!ok) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.test.bedside.active"));
            return 0;
        }
        context.getSource().sendSuccess(
                new TranslationTextComponent("command.theunseen.test.bedside.started").withStyle(TextFormatting.DARK_RED),
                false
        );
        return 1;
    }

    private static int executeTestSiege(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean ok = CabinSiegeSequence.start(player, true);
        if (!ok) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.test.siege.active"));
            return 0;
        }
        context.getSource().sendSuccess(
                new TranslationTextComponent("command.theunseen.test.siege.started").withStyle(TextFormatting.DARK_RED),
                false
        );
        return 1;
    }

    private static int executeTestEcho(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        SubterraneanEchoSystem.triggerTestEcho(player);
        context.getSource().sendSuccess(
                new TranslationTextComponent("command.theunseen.test.echo.started")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTestGui(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GUI_STALKER_FORCE, 400, 1.0F, 0));
        context.getSource().sendSuccess(
                new TranslationTextComponent("command.theunseen.test.gui.started")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTestGlitch(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_GLITCH_BURST, 45, 0.95F, 0));
        HorrorEventHandler.playPrivateSound(
                player, ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE,
                player.getX(), player.getY(), player.getZ(), 1.4F, 0.95F
        );
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Triggered screen glitch burst.").withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTestMoon(CommandContext<CommandSource> context, int mode) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        ServerWorld overworld = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (overworld != null) {
            long currentTime = Math.max(0L, overworld.getDayTime());
            long tod = Math.floorMod(currentTime, 24000L);
            if (tod < 13000L || tod > 22500L) {
                long baseDay = currentTime - tod;
                overworld.setDayTime(baseDay + 18000L);
            }
        }
        ModNetworking.sendToPlayer(player, new CinematicCuePacket(CinematicCuePacket.CUE_MOON_OVERRIDE, 600, 1.0F, mode));
        String label = (mode == 2) ? "EYE MOON" : "BLOOD MOON";
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Forced " + label + " sky override for 30s.").withStyle(TextFormatting.DARK_RED),
                false
        );
        return 1;
    }

    private static int executeTriggerParanoia(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean triggered = WorldParanoiaDirector.triggerParanoiaEvent(player, true);
        if (!triggered) {
            context.getSource().sendFailure(
                    new StringTextComponent("[The Unseen] No valid door, torch, or sign ground behind you.")
            );
            return 0;
        }
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Base paranoia event triggered behind you.")
                        .withStyle(TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeTriggerVoice(CommandContext<CommandSource> context, boolean scream) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        VoiceNoiseDispatcher.onPlayerVoiceDetected(player, scream ? -8.0D : -24.0D, scream);
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Simulated voice trigger: " + (scream ? "SCREAM" : "TALK") + ".")
                        .withStyle(scream ? TextFormatting.DARK_RED : TextFormatting.GRAY),
                false
        );
        return 1;
    }

    private static int executeNightmare(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        boolean captured = NightmareRealmManager.capturePlayerIntoNightmare(player);
        if (!captured) {
            context.getSource().sendFailure(
                    new StringTextComponent("[The Unseen] Could not transfer to theunseen:nightmare_realm.")
            );
            return 0;
        }
        return 1;
    }

    private static int executeChronicle(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerWorld overworld = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (overworld == null) {
            return 0;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        String summary = TwentyDayChronicleDirector.formatChronicleSummary(effectiveDay, data.getLastChronicleDay());
        int clamped = Math.max(1, Math.min(20, effectiveDay));
        context.getSource().sendSuccess(
                new StringTextComponent("§4§l[The Unseen Chronicle] §7" + summary),
                false
        );
        context.getSource().sendSuccess(
                new TranslationTextComponent(TwentyDayChronicleDirector.getDayTitleKey(clamped))
                        .withStyle(TextFormatting.RED, TextFormatting.BOLD),
                false
        );
        context.getSource().sendSuccess(
                new TranslationTextComponent(TwentyDayChronicleDirector.getDayOmenKey(clamped))
                        .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC),
                false
        );
        return 1;
    }

    private static int executeEscape(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        MinecraftServer server = context.getSource().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return 0;
        }
        java.util.UUID id = player.getUUID();
        ISeeYouTracker.stopForPlayer(id, server);
        BedsideNightmareSequence.clearPlayer(id, server);
        CabinSiegeSequence.clearPlayer(id, server);
        player.removeEffect(com.theunseen.init.ModEffects.DREAD_PARALYSIS.get());
        player.removeEffect(net.minecraft.potion.Effects.BLINDNESS);

        HorrorWorldData data = HorrorWorldData.get(overworld);
        boolean returned = false;
        if (NightmareRealmManager.isInNightmareRealm(player)) {
            if (data.isParkourActive()) {
                HorrorWorldData.SavedReturnPosition ret = data.getReturnPosition(id);
                ServerPlayerEntity moved = NightmareRealmManager.returnPlayerFromSavedPosition(server, player, ret);
                if (moved == null || NightmareRealmManager.isInNightmareRealm(moved)) return 0;
                data.removeReturnPosition(id);
                player = moved;
            } else {
                NightmareRealmManager.releasePlayerFromNightmare(player);
            }
            returned = true;
        }
        HorrorEventHandler.despawnExcessUnseenForPlayer(player.getLevel(), id, null);
        HorrorEventHandler.grantRespawnGrace(player);
        HorrorEventHandler.syncPlayer(player, true);
        context.getSource().sendSuccess(
                new TranslationTextComponent(returned
                        ? "command.theunseen.escape.returned"
                        : "command.theunseen.escape.cleared")
                        .withStyle(TextFormatting.AQUA),
                false
        );
        return 1;
    }

    private static int executeParkour(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrException();
        HorrorWorldData data = HorrorWorldData.get(player.getLevel());
        if (!data.canStartFinalParkour()) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
            return 0;
        }
        HorrorParkourManager.startParkour(context.getSource().getServer(), player);
        return data.isParkourActive() ? 1 : 0;
    }

    private static int executeReset(CommandContext<CommandSource> context) {
        HorrorParkourManager.resetAll(context.getSource().getServer());
        context.getSource().sendSuccess(
                new StringTextComponent("[The Unseen] Curse reset, sky parkour cleaned, window title and world restored.")
                        .withStyle(TextFormatting.GREEN),
                true
        );
        return 1;
    }

    private static int executeDiag(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        ServerWorld sw = p.getLevel();
        HorrorWorldData data = HorrorWorldData.get(sw);
        int day = HorrorEventHandler.getEffectiveProgressionDay(sw);
        float sanity = com.theunseen.horror.SanityManager.getSanity(p);
        String msg = String.format(
                "[The Unseen Diag] Day=%d/20 | NG+=%d | Sanity=%.1f | EndingsMask=%d | Weather=%d | StructMarkers=%d | %s",
                day, data.getNgPlusCycle(), sanity, data.getEndingUnlockedMask(),
                data.getAnomalousWeatherType(), data.getStructureMarkers().size(),
                HorrorPacingEngine.formatStatus(p)
        );
        context.getSource().sendSuccess(new StringTextComponent(msg).withStyle(TextFormatting.AQUA), false);
        return 1;
    }

    private static int executeNgPlus(CommandContext<CommandSource> context) {
        ServerWorld world = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (world == null) return 0;
        HorrorWorldData data = HorrorWorldData.get(world);
        if (!data.isCurseCleared() || data.isParkourActive() || data.isDay21Active()) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
            return 0;
        }
        com.theunseen.horror.RitualManager.startNewGamePlus(context.getSource().getServer());
        return 1;
    }

    private static int executeSetSanity(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        int val = IntegerArgumentType.getInteger(context, "value");
        com.theunseen.horror.SanityManager.setSanity(p, val);
        com.theunseen.horror.RitualManager.syncJournal(p, HorrorWorldData.get(p.getLevel()), false);
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Sanity set to " + val).withStyle(TextFormatting.GREEN), false);
        return 1;
    }

    private static int executeSpawnNew(CommandContext<CommandSource> context, String id) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        ServerWorld sw = p.getLevel();
        double sx = p.getX() + p.getLookAngle().x * 8.0D;
        double sz = p.getZ() + p.getLookAngle().z * 8.0D;
        double sy = p.getY();
        net.minecraft.entity.Entity e = null;
        if ("crawler".equals(id)) {
            e = com.theunseen.init.ModEntities.CRAWLER.get().create(sw);
        } else if ("mimic".equals(id)) {
            e = com.theunseen.init.ModEntities.MIMIC.get().create(sw);
        } else if ("watcher".equals(id)) {
            e = com.theunseen.init.ModEntities.WATCHER.get().create(sw);
        } else if ("faceless".equals(id)) {
            e = com.theunseen.init.ModEntities.FACELESS.get().create(sw);
        } else if ("hollow".equals(id)) {
            e = com.theunseen.init.ModEntities.HOLLOW.get().create(sw);
        } else if ("smiling_one".equals(id)) {
            e = com.theunseen.init.ModEntities.SMILING_ONE.get().create(sw);
        } else if ("ceiling_dweller".equals(id)) {
            e = com.theunseen.init.ModEntities.CEILING_DWELLER.get().create(sw);
        } else if ("sleepless".equals(id)) {
            e = com.theunseen.init.ModEntities.SLEEPLESS.get().create(sw);
        } else if ("rootborn".equals(id)) {
            e = com.theunseen.init.ModEntities.ROOTBORN.get().create(sw);
        } else if ("thousand_eyes".equals(id)) {
            e = com.theunseen.init.ModEntities.THOUSAND_EYES.get().create(sw);
        } else if ("error_entity".equals(id)) {
            e = com.theunseen.init.ModEntities.ERROR_ENTITY.get().create(sw);
        } else if ("weeping_mother".equals(id)) {
            e = com.theunseen.init.ModEntities.WEEPING_MOTHER.get().create(sw);
        } else if ("colossus".equals(id)) {
            e = com.theunseen.init.ModEntities.COLOSSUS.get().create(sw);
            sx = p.getX() + p.getLookAngle().x * 64.0D;
            sz = p.getZ() + p.getLookAngle().z * 64.0D;
        } else if ("other_you".equals(id)) {
            com.theunseen.entity.OtherYouEntity oy = com.theunseen.init.ModEntities.OTHER_YOU.get().create(sw);
            if (oy != null) {
                oy.copyAppearanceFrom(p);
                e = oy;
            }
        } else if ("the_nothing".equals(id)) {
            ServerWorld origin = context.getSource().getServer().getLevel(World.OVERWORLD);
            if (origin == null || HorrorWorldData.get(origin).isDay21Active()
                    || HorrorWorldData.get(origin).isParkourActive()) return 0;
            e = com.theunseen.init.ModEntities.THE_NOTHING.get().create(sw);
        }
        if (e != null) {
            e.moveTo(sx, sy, sz, p.yRot + 180.0F, 0.0F);
            sw.addFreshEntity(e);
            context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Spawned " + id + ".").withStyle(TextFormatting.GOLD), false);
            return 1;
        }
        return 0;
    }

    private static int executeEnding(CommandContext<CommandSource> context, String id) {
        ServerWorld world = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (world == null) return 0;
        HorrorWorldData data = HorrorWorldData.get(world);
        if (data.isCurseCleared() || data.isDay21Active() || data.isDay21Completed()
                || (data.isParkourActive() && "banishment".equalsIgnoreCase(id))) {
            context.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
            return 0;
        }
        com.theunseen.horror.RitualManager.triggerEnding(context.getSource().getServer(), id);
        return data.isCurseCleared() ? 1 : 0;
    }

    private static int executeJournalUnlockAll(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        HorrorWorldData data = HorrorWorldData.get(p.getLevel());
        data.setJournalMask(p.getUUID(), com.theunseen.horror.HorrorJournalData.ALL_ENTRIES_MASK);
        com.theunseen.horror.RitualManager.syncJournal(p, data, false);
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Unlocked all 40 Horror Journal entries.").withStyle(TextFormatting.GOLD), false);
        return 1;
    }

    private static int executeParanormalEvent(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        int id = IntegerArgumentType.getInteger(context, "id");
        com.theunseen.horror.ParanormalEventDirector.EventId ev = com.theunseen.horror.ParanormalEventDirector.EventId.fromNumber(id);
        if (ev == null) {
            return 0;
        }
        boolean ok = com.theunseen.horror.ParanormalEventDirector.fireEvent(p, p.getLevel(), ev);
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Event #" + id + " (" + ev.name() + ") -> " + ok).withStyle(TextFormatting.AQUA), false);
        return ok ? 1 : 0;
    }

    private static int executeDifficulty(CommandContext<CommandSource> context, String mode) {
        if (ModConfig.COMMON_SPEC.isLoaded()) {
            ModConfig.HORROR_DIFFICULTY_PRESET.set(mode);
            ModConfig.save();
        }
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Difficulty mode set to " + mode + ".").withStyle(TextFormatting.GOLD), true);
        return 1;
    }

    private static int executeWeather(CommandContext<CommandSource> context, int type) {
        ServerWorld overworld = context.getSource().getServer().getLevel(World.OVERWORLD);
        if (overworld != null) {
            com.theunseen.horror.AnomalousWeatherManager.trigger(overworld, type, type == 0 ? 0 : 20 * 120, true);
        }
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Weather anomaly set to " + type + ".").withStyle(TextFormatting.GRAY), false);
        return 1;
    }

    private static int executeNightfallKit(CommandContext<CommandSource> context, int tier) throws CommandSyntaxException {
        ServerPlayerEntity p = context.getSource().getPlayerOrException();
        give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_WORKBENCH.get()));
        give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.MEDKIT.get()));
        give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.PARANORMAL_DETECTOR.get()));
        if (tier == 1) {
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF9_GUARDIAN.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_STANDARD.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_FRAG.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK1_HELMET.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK1_CHESTPLATE.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK1_LEGGINGS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK1_BOOTS.get()));
        } else if (tier == 2) {
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF74_HUNTER.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF12_REAPER.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_ARMOR_PIERCING.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_FLASHBANG.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK2_HELMET.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK2_CHESTPLATE.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK2_LEGGINGS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK2_BOOTS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.TACTICAL_BACKPACK.get()));
        } else if (tier == 3) {
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF416_SPECTRE.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF308_SENTINEL.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_ULTRAVIOLET.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_SILVER.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_UV.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_EMP.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK3_HELMET.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK3_CHESTPLATE.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK3_LEGGINGS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK3_BOOTS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.ENTITY_SCANNER.get()));
        } else {
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NFX01_OBLIVION.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NFX02_VOIDBREAKER.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NF249_CERBERUS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_ANTI_PARANORMAL.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.AMMO_VOID_ENERGY.get(), 64));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_VOID.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.GRENADE_STASIS.get(), 4));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK4_HELMET.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK4_CHESTPLATE.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK4_LEGGINGS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.NIGHTFALL_MK4_BOOTS.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.THERMAL_VISOR.get()));
            give(p, new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.PROTECTIVE_BEACON.get()));
        }
        context.getSource().sendSuccess(new StringTextComponent("[The Unseen] Granted NIGHTFALL Tier " + tier + " kit.").withStyle(TextFormatting.AQUA), false);
        return 1;
    }

    private static void give(ServerPlayerEntity p, net.minecraft.item.ItemStack stack) {
        if (!p.inventory.add(stack)) {
            p.drop(stack, false);
        }
    }
}
