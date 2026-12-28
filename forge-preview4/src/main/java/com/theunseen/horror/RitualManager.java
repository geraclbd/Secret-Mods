package com.theunseen.horror;

import com.theunseen.TheUnseenMod;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.init.ModBlocks;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.SyncJournalPacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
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
 * Handles protective rituals, 3 distinct endings (Banishment, True Sealed, Abyssal Ascension),
 * and New Game+ progression cycle preserving the Horror Journal and gear.
 */
public final class RitualManager {

    public static final int ENDING_BANISHMENT = 0;
    public static final int ENDING_SEALED = 1;
    public static final int ENDING_ABYSSAL = 2;

    private RitualManager() {
    }

    public static boolean isProtectedAltarSite(ServerWorld world, BlockPos altarPos) {
        if (world == null || altarPos == null) {
            return false;
        }
        int totems = 0;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.set(altarPos.getX() + dx, altarPos.getY() + dy, altarPos.getZ() + dz);
                    if (world.isLoaded(cursor) && world.getBlockState(cursor).is(ModBlocks.WARD_TOTEM.get())) {
                        totems++;
                    }
                }
            }
        }
        return totems >= 2;
    }

    public static void performCleansingRitual(ServerWorld world, BlockPos altarPos, ServerPlayerEntity player) {
        if (world == null || player == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(world);
        SanityManager.adjustSanity(player, 35.0F);
        player.addEffect(new EffectInstance(Effects.REGENERATION, 160, 1, false, true));
        player.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 200, 0, false, true));
        data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_RITUAL_CLEANSE);
        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                altarPos.getX() + 0.5D, altarPos.getY() + 1.4D, altarPos.getZ() + 0.5D,
                32, 1.4D, 1.0D, 1.4D, 0.05D);
        world.playSound(null, altarPos.getX() + 0.5D, altarPos.getY() + 1.2D, altarPos.getZ() + 0.5D,
                ModSounds.RITUAL_COMPLETE.get(), SoundCategory.PLAYERS, 2.0F, 1.05F);
        player.sendMessage(new TranslationTextComponent("message.theunseen.ritual_cleanse_done")
                .withStyle(TextFormatting.AQUA, TextFormatting.BOLD), Util.NIL_UUID);
        syncJournal(player, data, false);
    }

    public static void triggerEnding(MinecraftServer server, String endingId) {
        if (server == null || endingId == null) {
            return;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.needsCampaignReview() || data.isCurseCleared() || data.isDay21Active() || data.isDay21Completed()) return;
        if (data.isParkourActive()) {
            if (!"sealed".equalsIgnoreCase(endingId) && !"abyssal".equalsIgnoreCase(endingId)) return;
            HorrorParkourManager.exitParkourAndCleanup(server);
        }
        int bit;
        int journalBit;
        String titleKey;
        String bodyKey;
        TextFormatting color;
        if ("sealed".equalsIgnoreCase(endingId)) {
            bit = ENDING_SEALED;
            journalBit = HorrorJournalData.BIT_ENDING_SEALED;
            titleKey = "ending.theunseen.sealed.title";
            bodyKey = "ending.theunseen.sealed.body";
            color = TextFormatting.AQUA;
        } else if ("abyssal".equalsIgnoreCase(endingId)) {
            bit = ENDING_ABYSSAL;
            journalBit = HorrorJournalData.BIT_ENDING_ABYSSAL;
            titleKey = "ending.theunseen.abyssal.title";
            bodyKey = "ending.theunseen.abyssal.body";
            color = TextFormatting.DARK_PURPLE;
        } else {
            endingId = "banishment";
            bit = ENDING_BANISHMENT;
            journalBit = HorrorJournalData.BIT_ENDING_BANISHMENT;
            titleKey = "ending.theunseen.banishment.title";
            bodyKey = "ending.theunseen.banishment.body";
            color = TextFormatting.GOLD;
        }

        data.unlockEnding(endingId, bit);
        data.setCurseCleared(true);
        data.setAnomalousWeather(0, 0);
        overworld.setWeatherParameters(12000, 0, false, false);

        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            data.unlockJournalBit(p.getUUID(), journalBit);
            if ("sealed".equals(endingId)) {
                data.unlockJournalBit(p.getUUID(), HorrorJournalData.BIT_RITUAL_SEAL);
                SanityManager.setSanity(p, 100.0F);
            } else if ("abyssal".equals(endingId)) {
                data.unlockJournalBit(p.getUUID(), HorrorJournalData.BIT_RITUAL_PACT);
                p.addEffect(new EffectInstance(Effects.NIGHT_VISION, 600, 0, false, false));
                p.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 600, 1, false, true));
            }
            p.sendMessage(new TranslationTextComponent(titleKey).withStyle(color, TextFormatting.BOLD), Util.NIL_UUID);
            p.sendMessage(new TranslationTextComponent(bodyKey).withStyle(TextFormatting.GRAY, TextFormatting.ITALIC), Util.NIL_UUID);
            p.getLevel().playSound(null, p.getX(), p.getY() + 1.0D, p.getZ(),
                    ModSounds.RITUAL_COMPLETE.get(), SoundCategory.MASTER, 2.0F, 0.9F);
            HorrorEventHandler.grantAdvancement(p, new ResourceLocation(TheUnseenMod.MOD_ID, "ending_" + endingId));
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_MOON_OVERRIDE, 0, 0.0F, 0);
            syncJournal(p, data, false);
        }
        HorrorEventHandler.syncAllPlayers(server);
    }

    public static void startNewGamePlus(MinecraftServer server) {
        if (server == null) {
            return;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (!data.isCurseCleared() || data.isParkourActive() || data.isDay21Active()) return;
        com.theunseen.dimension.NightmareRealmManager.releaseAllFromNightmare(server);
        for (net.minecraft.entity.Entity e : new java.util.ArrayList<>(overworld.getEntities(
                com.theunseen.init.ModEntities.THE_NOTHING.get(), boss -> true))) e.remove();
        data.resetForNewGamePlus();
        overworld.setDayTime(1000L);
        overworld.setWeatherParameters(12000, 0, false, false);
        HorrorEventHandler.clearTransientOnReset(server);

        int cycle = data.getNgPlusCycle();
        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            SanityManager.setSanity(p, 100.0F);
            p.sendMessage(new TranslationTextComponent("message.theunseen.ngplus_started", cycle)
                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD), Util.NIL_UUID);
            p.getLevel().sendParticles(ModParticles.SHADOW_SMOKE.get(),
                    p.getX(), p.getY() + 1.5D, p.getZ(), 28, 1.5D, 1.2D, 1.5D, 0.06D);
            HorrorEventHandler.grantAdvancement(p, new ResourceLocation(TheUnseenMod.MOD_ID, "enter_ng_plus"));
            syncJournal(p, data, false);
        }
        HorrorEventHandler.syncAllPlayers(server);
    }

    private static final java.util.Map<ServerPlayerEntity, java.util.List<Number>> LAST_JOURNAL = new java.util.WeakHashMap<>();

    public static void syncJournalIfChanged(ServerPlayerEntity player, HorrorWorldData data) {
        syncJournal(player, data, false, true);
    }

    public static void syncJournal(ServerPlayerEntity player, HorrorWorldData data, boolean openScreen) {
        syncJournal(player, data, openScreen, false);
    }

    private static void syncJournal(ServerPlayerEntity player, HorrorWorldData data, boolean openScreen, boolean periodic) {
        if (player == null || data == null) {
            return;
        }
        long mask = data.getJournalMask(player.getUUID());
        // Backfill chronicle entries without replaying missed encounters.
        long updated = HorrorJournalData.withChronicle(mask, data.getLastChronicleDay());
        if (player.isAlive() && !player.isSpectator()) {
            if ((updated & (1L << HorrorJournalData.BIT_ENTITY_FRENZIED)) == 0 && !player.getLevel()
                    .getEntitiesOfClass(com.theunseen.entity.FrenziedEntity.class, player.getBoundingBox().inflate(48), e -> e.isAlive()).isEmpty())
                updated |= 1L << HorrorJournalData.BIT_ENTITY_FRENZIED;
            if ((updated & (1L << HorrorJournalData.BIT_ENTITY_HORROR_GOD)) == 0 && !player.getLevel()
                    .getEntitiesOfClass(com.theunseen.entity.HorrorGodEntity.class, player.getBoundingBox().inflate(96), e -> e.isAlive()).isEmpty())
                updated |= 1L << HorrorJournalData.BIT_ENTITY_HORROR_GOD;
        }
        if (updated != mask) data.setJournalMask(player.getUUID(), updated);
        mask = updated;
        java.util.List<Number> snapshot = java.util.Arrays.<Number>asList(mask,
                data.getAdvancedJournalMask(player.getUUID()), SanityManager.getSanity(player),
                data.getEndingUnlockedMask(), data.getNgPlusCycle());
        if (snapshot.equals(LAST_JOURNAL.put(player, snapshot)) && periodic) return;
        if ((mask & HorrorJournalData.ALL_ENTRIES_MASK) == HorrorJournalData.ALL_ENTRIES_MASK) {
            HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "complete_journal"));
        }
        ModNetworking.sendToPlayer(player, new SyncJournalPacket(
                mask,
                data.getAdvancedJournalMask(player.getUUID()),
                SanityManager.getSanity(player),
                data.getEndingUnlockedMask(),
                data.getNgPlusCycle(),
                openScreen
        ));
    }
}
