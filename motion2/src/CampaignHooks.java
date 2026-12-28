package com.theunseen.p0;

import com.theunseen.compat.voicechat.*;
import com.theunseen.config.ModConfig;
import com.theunseen.data.*;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModGameRules;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.command.*;
import net.minecraft.util.text.TranslationTextComponent;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.UUID;

/** Called by common-side code on the server thread. No client or optional voice API types. */
public final class CampaignHooks {
    private CampaignHooks() {}
    public static HorrorWorldData data(MinecraftServer server) {
        ServerWorld world = server == null ? null : server.getLevel(World.OVERWORLD);
        return world == null ? null : HorrorWorldData.get(world);
    }
    public static int day(ServerWorld world) {
        if (world == null) return 1;
        HorrorWorldData d = HorrorWorldData.get(world);
        if (d.isDay21Active() || d.isDay21Completed()) return 21;
        return CampaignRules.day(d.getEffectiveProgressionTicks(), ModConfig.isFastMode());
    }
    // Motion2 calls this once at END after its peaceful-mode early return.
    public static void tick(HorrorWorldData d, long ignored, long gameTime, ServerWorld w) {
        boolean enabled = ModGameRules.isCountdownEnabled(w) && !w.getServer().getPlayerList().getPlayers().isEmpty();
        d.advanceProgressionTime(gameTime, enabled);
    }
    public static boolean canParkour(MinecraftServer s, ServerPlayerEntity p) {
        HorrorWorldData d = data(s);
        return p != null && p.isAlive() && d != null && d.canStartFinalParkour()
                && s.getLevel(NightmareRealmManager.NIGHTMARE_REALM) != null;
    }
    public static boolean blockDeathStart(HorrorWorldData d, MinecraftServer s) {
        return !d.canStartFinalParkour() || s.getLevel(NightmareRealmManager.NIGHTMARE_REALM) == null;
    }
    public static boolean canSecret(MinecraftServer s, boolean force) {
        HorrorWorldData d = data(s);
        return d != null && d.canStartSecret(force);
    }
    /** Reuse the pre-filtered, loaded Nothing entities, just as the later recovery scan does. */
    public static boolean adopt(java.util.List<net.minecraft.entity.Entity> loaded, HorrorWorldData d) {
        if (loaded.isEmpty()) return false;
        net.minecraft.entity.Entity boss = loaded.get(0);
        UUID id = boss.getUUID();
        d.setDay21Boss(id);
        d.trackBoss(id,boss.blockPosition());
        return true;
    }
    public static net.minecraft.util.math.BlockPos position(net.minecraft.entity.Entity boss) {
        return boss == null ? null : boss.blockPosition();
    }
    public static boolean validSecretVictory(MinecraftServer s, UUID boss) {
        HorrorWorldData d = data(s);
        return d != null && boss != null && d.isDay21Active() && !d.isDay21Completed()
                && !d.isParkourActive() && boss.equals(d.getDay21Boss());
    }
    public static boolean nextCycle(MinecraftServer s) {
        HorrorWorldData d = data(s);
        return d != null && d.isCurseCleared() && !d.isParkourActive() && !d.isDay21Active();
    }
    public static boolean ending(MinecraftServer s) {
        HorrorWorldData d = data(s);
        return d != null && !d.isDay21Active() && !d.isDay21Completed() && !d.isCurseCleared()
                && !d.isParkourActive() && !d.needsCampaignReview();
    }
    public static boolean arena(ServerWorld world) {
        return world != null && NightmareRealmManager.NIGHTMARE_REALM.equals(world.dimension());
    }
    public static boolean canExit(MinecraftServer s) {
        HorrorWorldData d = data(s);
        if (d == null) return false;
        if (s.getLevel(NightmareRealmManager.NIGHTMARE_REALM) != null) return true;
        // Never allow the legacy fallback to use overworld coordinates as arena blocks.
        d.setParkourActive(false);
        for (ServerPlayerEntity p : new java.util.ArrayList<>(s.getPlayerList().getPlayers())) {
            if (d.hasArenaReturn(p.getUUID())) returnPlayer(s,p,d.getReturnPosition(p.getUUID()));
        }
        return false;
    }
    public static ServerPlayerEntity returnPlayer(MinecraftServer s, ServerPlayerEntity p, HorrorWorldData.SavedReturnPosition pos) {
        if (pos == null && !NightmareRealmManager.isInNightmareRealm(p)) return p;
        ServerPlayerEntity moved = NightmareRealmManager.returnPlayerFromSavedPosition(s,p,pos);
        if (moved != null && !NightmareRealmManager.isInNightmareRealm(moved)) {
            HorrorWorldData d = data(s);
            if (d != null) d.removeReturnPosition(p.getUUID());
        }
        return moved;
    }
    public static ServerPlayerEntity login(HorrorWorldData d, ServerPlayerEntity p) {
        if (d.needsCampaignReview()) {
            p.sendMessage(new TranslationTextComponent("message.theunseen.review", d.getLegacyTicks(),
                    CampaignRules.day(d.getEffectiveProgressionTicks(), ModConfig.isFastMode())), new UUID(0,0));
        }
        UUID id = p.getUUID();
        if (d.shouldRestoreArena() && d.getReturnPosition(id) != null) d.markArenaReturn(id);
        if (!d.isParkourActive() && d.hasArenaReturn(id) && !p.getPersistentData().getBoolean("TheUnseenFalseRoom")) {
            if (NightmareRealmManager.isInNightmareRealm(p)) {
                ServerPlayerEntity moved = returnPlayer(p.getServer(),p,d.getReturnPosition(id));
                if (moved != null) return moved;
            } else d.removeReturnPosition(id);
        }
        return p;
    }
    public static void commands(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("unseenvoice")
            .executes(c -> voice(c,0))
            .then(Commands.literal("status").executes(c -> voice(c,0)))
            .then(Commands.literal("consent").executes(c -> voice(c,1)))
            .then(Commands.literal("revoke").executes(c -> voice(c,2))));
    }
    static int voice(CommandContext<CommandSource> ctx, int action) throws CommandSyntaxException {
        CommandSource src = ctx.getSource();
        ServerPlayerEntity p = src.getPlayerOrException();
        UUID id = p.getUUID();
        if (action == 2) {
            VoicechatCompat.onPlayerLogout(id);
            src.sendSuccess(new TranslationTextComponent("command.theunseen.voice.revoked"),false);
            return 1;
        }
        boolean enabled = ModConfig.isVoicechatIntegrationEnabled() && VoicechatCompat.isVoicechatLoaded();
        if (action == 1) {
            if (!enabled) {
                src.sendFailure(new TranslationTextComponent("command.theunseen.voice.unavailable"));
                return 0;
            }
            VoiceConsent.grant(id,p);
            src.sendSuccess(new TranslationTextComponent("command.theunseen.voice.granted"),false);
            return 1;
        }
        boolean active = enabled && VoiceConsent.owns(id,p);
        src.sendSuccess(new TranslationTextComponent(active ? "command.theunseen.voice.active" : "command.theunseen.voice.inactive"),false);
        src.sendSuccess(new TranslationTextComponent("command.theunseen.voice.explain"),false);
        return 1;
    }
    public static boolean cmdParkour(CommandContext<CommandSource> c) throws CommandSyntaxException {
        return allow(c,canParkour(c.getSource().getServer(),c.getSource().getPlayerOrException()));
    }
    public static boolean cmdCycle(CommandContext<CommandSource> c) { return allow(c,nextCycle(c.getSource().getServer())); }
    public static boolean cmdEnding(CommandContext<CommandSource> c) { return allow(c,ending(c.getSource().getServer())); }
    static boolean allow(CommandContext<CommandSource> c, boolean ok) {
        if (!ok) c.getSource().sendFailure(new TranslationTextComponent("command.theunseen.campaign.phase_blocked"));
        return ok;
    }
    // -1 delegates to the original debug command, 0 blocks it, 1 means migration was confirmed.
    public static int setDay(CommandContext<CommandSource> c) throws CommandSyntaxException {
        CommandSource cmd = c.getSource();
        cmd.getPlayerOrException();
        MinecraftServer s = cmd.getServer();
        HorrorWorldData d = data(s);
        int target = IntegerArgumentType.getInteger(c,"day");
        if (!allow(c, d!=null && target>=1 && target<=20 && !d.isDay21Active() && !d.isDay21Completed()
                 && !d.isDay21Unlocked() && !d.isFinalParkourCompleted() && !d.isCurseCleared()
                 && (!d.isParkourActive() || target<20))) return 0;
        if (!d.needsCampaignReview()) return -1;
        d.forceProgressionDayTime((CampaignRules.rawDay(target, ModConfig.isFastMode())-1L)*CampaignRules.DAY);
        int restored = day(s.getLevel(World.OVERWORLD));
        d.setLastChronicleDay(Math.min(restored,d.getLastChronicleDay()));
        HorrorEventHandler.syncAllPlayers(s);
        cmd.sendSuccess(new TranslationTextComponent("message.theunseen.resumed",restored),true);
        return 1;
    }
}
