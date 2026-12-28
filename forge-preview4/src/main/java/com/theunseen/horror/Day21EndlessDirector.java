package com.theunseen.horror;

import com.theunseen.TheUnseenMod;
import com.theunseen.config.HorrorDifficulty;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.NothingEntity;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Secret Day 21 — "THE DAY THAT NEVER ENDS".
 * Unlocks after Day 20 completion if hidden conditions are met (or via /unseen day21).
 * Locks twilight sky visually, quiets ordinary events, summons THE NOTHING,
 * and grants Ending IV ("Beyond the Endless Day") + safe return to normal survival.
 */
public final class Day21EndlessDirector {

    public static final int ENDING_NOTHING = 3;

    private Day21EndlessDirector() {
    }

    public static boolean checkUnlockConditions(ServerWorld overworld, HorrorWorldData data) {
        if (overworld == null || data == null || data.isDay21Unlocked() || data.isDay21Completed()) {
            return false;
        }
        // Unlocked after clearing the 20-Day Curse with either >=2 endings, false awakening survived, or UNSEEN difficulty
        int endingCount = Integer.bitCount(data.getEndingUnlockedMask());
        boolean eligible = data.isCurseCleared()
                && (endingCount >= 2
                || data.getFalseAwakeningCount() > 0
                || HorrorDifficulty.current() == HorrorDifficulty.UNSEEN);
        if (eligible) {
            return true;
        }
        return false;
    }

    static void recoverBoss(HorrorWorldData data, java.util.UUID replacement, Runnable summon) {
        if (replacement != null) data.setDay21Boss(replacement);
        else summon.run(); // Only a successful spawn replaces the stored UUID.
    }

    public static boolean activateDay21(MinecraftServer server, boolean force) {
        if (server == null) {
            return false;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return false;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (!data.canStartSecret(force) || !summon(server, overworld, data)) {
            return false;
        }
        data.setDay21Completed(false);
        data.setDay21Unlocked(true);
        data.setDay21Active(true);
        data.setCurseCleared(false);
        overworld.setDayTime(13200L);

        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            data.unlockAdvancedJournalBit(p.getUUID(), HorrorJournalData.ADV_BIT_DAY_21);
            HorrorEventHandler.grantAdvancement(p, new ResourceLocation(TheUnseenMod.MOD_ID, "unlock_day_21"));
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_DAY21_SKY, 2400, 1.0F, 1);
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 160, 0.80F, 1);
            p.sendMessage(new TranslationTextComponent("message.theunseen.day21_start_title")
                    .withStyle(TextFormatting.DARK_PURPLE, TextFormatting.BOLD), Util.NIL_UUID);
            p.sendMessage(new TranslationTextComponent("message.theunseen.day21_start_sub")
                    .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC), Util.NIL_UUID);
            p.getLevel().playSound(null, p.getX(), p.getY() + 2.0D, p.getZ(),
                    ModSounds.AMBIENT_DAY21_VOID.get(), SoundCategory.AMBIENT, 1.8F, 0.72F);
            RitualManager.syncJournal(p, data, false);
        }

        return true;
    }

    private static boolean summon(MinecraftServer server, ServerWorld world, HorrorWorldData data) {
        for (net.minecraft.entity.Entity existing : world.getEntities(ModEntities.THE_NOTHING.get(), e -> e.isAlive())) {
            data.setDay21Boss(existing.getUUID());
            data.trackBoss(existing.getUUID(), existing.blockPosition());
            return true;
        }
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            if (p.getLevel() != world || !HorrorEventHandler.isValidHorrorTarget(p)) continue;
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                BlockPos base = p.blockPosition().offset((int)(14 * Math.cos(angle)), 0, (int)(14 * Math.sin(angle)));
                if (!world.isLoaded(base)) continue;
                BlockPos pos = world.getHeightmapPos(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, base);
                if (pos.getY() <= 1 || pos.getY() > 246 || !world.getFluidState(pos.below()).isEmpty()) continue;
                NothingEntity boss = ModEntities.THE_NOTHING.get().create(world);
                if (boss == null) continue;
                boss.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0, 0);
                boss.setPersistenceRequired();
                if (!world.noCollision(boss) || !world.addFreshEntity(boss)) continue;
                data.setDay21Boss(boss.getUUID());
                data.trackBoss(boss.getUUID(), pos);
                data.unlockAdvancedJournalBit(p.getUUID(), HorrorJournalData.ADV_BIT_ENTITY_NOTHING);
                return true;
            }
        }
        return false;
    }

    public static void tick(MinecraftServer server, ServerWorld overworld, HorrorWorldData data) {
        if (server == null || overworld == null || data == null) {
            return;
        }
        if (!data.isDay21Active()) {
            if ((overworld.getGameTime() % 200L) == 0L && checkUnlockConditions(overworld, data)) {
                activateDay21(server, false);
            }
            return;
        }
        // Adopt a loaded boss from a pre-1.1.1 save before attempting recovery.
        if (overworld.getGameTime() % 200L == 0) {
            java.util.UUID id = data.getDay21Boss();
            net.minecraft.entity.Entity current = id == null ? null : overworld.getEntity(id);
            // A UUID lookup alone cannot distinguish a missing boss from an unloaded one.
            BlockPos saved = data.bossChunk();
            boolean dormant = current == null && saved != null && !overworld.isLoaded(saved);
            if (!dormant && (!(current instanceof NothingEntity) || !current.isAlive())) {
                java.util.UUID replacement = null;
                for (net.minecraft.entity.Entity boss : overworld.getEntities(ModEntities.THE_NOTHING.get(), e -> e.isAlive())) {
                    replacement = boss.getUUID();
                    break;
                }
                recoverBoss(data, replacement, () -> summon(server, overworld, data));
                if (replacement != null) {
                    net.minecraft.entity.Entity adopted = overworld.getEntity(replacement);
                    if (adopted != null) data.trackBoss(replacement, adopted.blockPosition());
                }
            }
        }
        // Hold twilight sky softly without destroying gameTime counters
        if ((overworld.getGameTime() % 40L) == 0L) {
            overworld.setDayTime(13200L);
            for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
                ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_DAY21_SKY, 120, 1.0F, 1);
            }
        }
    }

    public static void onNothingDefeated(MinecraftServer server, java.util.UUID defeated) {
        if (server == null) {
            return;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (!data.claimSecretVictory(defeated)) return;
        data.unlockEnding("beyond_endless_day", ENDING_NOTHING);
        overworld.setDayTime(1000L); // Restore dawn!

        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            data.unlockAdvancedJournalBit(p.getUUID(), HorrorJournalData.ADV_BIT_ENDING_NOTHING);
            HorrorEventHandler.grantAdvancement(p, new ResourceLocation(TheUnseenMod.MOD_ID, "ending_beyond_endless"));
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_DAY21_SKY, 0, 0.0F, 0);
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 0, 0.0F, 0);
            p.getLevel().sendParticles(ModParticles.SHADOW_SMOKE.get(),
                    p.getX(), p.getY() + 1.5D, p.getZ(), 32, 2.0D, 1.5D, 2.0D, 0.05D);
            p.sendMessage(new TranslationTextComponent("ending.theunseen.beyond_endless_day.title")
                    .withStyle(TextFormatting.GOLD, TextFormatting.BOLD), Util.NIL_UUID);
            p.sendMessage(new TranslationTextComponent("ending.theunseen.beyond_endless_day.body")
                    .withStyle(TextFormatting.AQUA, TextFormatting.ITALIC), Util.NIL_UUID);
            RitualManager.syncJournal(p, data, false);
        }
        HorrorEventHandler.syncAllPlayers(server);
    }
}
