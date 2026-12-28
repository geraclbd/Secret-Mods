package com.theunseen.horror;

import com.theunseen.TheUnseenMod;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Triggers one-time story events & unlocks Horror Journal entries when players discover
 * cursed structures recorded safely via a thread-safe queue from worldgen worker threads.
 * Zero chunk scanning and zero direct WorldSavedData access from Feature.place()!
 */
public final class StructureEventDirector {

    private static final double DISCOVER_DIST_SQ = 22.0D * 22.0D;
    private static final int MAX_PENDING_MARKERS = 128;

    private static final class PendingMarker {
        final String structureId;
        final BlockPos pos;

        PendingMarker(String structureId, BlockPos pos) {
            this.structureId = structureId;
            this.pos = pos.immutable();
        }
    }

    private static final ConcurrentLinkedQueue<PendingMarker> PENDING = new ConcurrentLinkedQueue<PendingMarker>();

    private StructureEventDirector() {
    }

    /**
     * Thread-safe entrypoint callable from Feature.place() on chunk-worker threads.
     */
    public static void recordGeneratedMarker(String structureId, BlockPos pos) {
        if (structureId == null || structureId.isEmpty() || pos == null) {
            return;
        }
        if (PENDING.size() >= MAX_PENDING_MARKERS) {
            return;
        }
        PENDING.offer(new PendingMarker(structureId, pos));
    }

    /**
     * Main-thread drain called from HorrorEventHandler.onServerTick.
     */
    public static void drainPendingMarkers(ServerWorld overworld) {
        if (overworld == null || PENDING.isEmpty()) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int drained = 0;
        PendingMarker marker;
        while (drained < 64 && (marker = PENDING.poll()) != null) {
            data.recordStructureMarker(marker.structureId, marker.pos);
            drained++;
        }
    }

    public static void clearPendingMarkers() {
        PENDING.clear();
    }

    public static void tickPlayer60(ServerPlayerEntity player, ServerWorld world) {
        if (player == null || world == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(world);
        Map<String, List<BlockPos>> markers = data.getStructureMarkers();
        if (markers.isEmpty()) {
            return;
        }
        BlockPos pPos = player.blockPosition();
        for (Map.Entry<String, List<BlockPos>> entry : markers.entrySet()) {
            String id = entry.getKey();
            int bit = HorrorJournalData.structureBit(id);
            if (bit < 0 || (data.getJournalMask(player.getUUID()) & (1L << bit)) != 0L) {
                continue;
            }
            List<BlockPos> positions = entry.getValue();
            for (int i = 0; i < positions.size(); i++) {
                BlockPos sPos = positions.get(i);
                if (sPos.distSqr(pPos) <= DISCOVER_DIST_SQ) {
                    onDiscover(player, world, data, id, bit, sPos);
                    return;
                }
            }
        }
    }

    private static void onDiscover(ServerPlayerEntity player, ServerWorld world,
                                   HorrorWorldData data, String id, int bit, BlockPos sPos) {
        data.markStructureDiscovered(id);
        data.unlockJournalBit(player.getUUID(), bit);
        HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "discover_cursed_structure"));
        SanityManager.adjustSanity(player, -4.0F);
        world.playSound(null, sPos.getX() + 0.5D, sPos.getY() + 1.5D, sPos.getZ() + 0.5D,
                "radio_tower".equals(id) ? ModSounds.AMBIENT_RADIO_TOWER.get() : ModSounds.AMBIENT_STRUCTURE_CREAK.get(),
                SoundCategory.AMBIENT, 1.5F, 0.92F);
        player.sendMessage(
                new TranslationTextComponent("message.theunseen.structure_discovered",
                        new TranslationTextComponent("journal.theunseen.struct." + id + ".title"))
                        .withStyle(TextFormatting.GOLD, TextFormatting.ITALIC),
                Util.NIL_UUID
        );
        RitualManager.syncJournal(player, data, false);
    }
}
