package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * PLAY_TO_CLIENT packet syncing a player's Horror Journal unlock mask, Sanity,
 * unlocked endings bitmask, and NG+ cycle.
 */
public class SyncJournalPacket {

    public final long unlockedMask;
    public final long advancedUnlockedMask;
    public final float sanity;
    public final int endingMask;
    public final int ngPlusCycle;
    public final boolean openScreen;

    public SyncJournalPacket(long unlockedMask, float sanity, int endingMask, int ngPlusCycle, boolean openScreen) {
        this(unlockedMask, 0L, sanity, endingMask, ngPlusCycle, openScreen);
    }

    public SyncJournalPacket(long unlockedMask, long advancedUnlockedMask, float sanity, int endingMask, int ngPlusCycle, boolean openScreen) {
        this.unlockedMask = unlockedMask;
        this.advancedUnlockedMask = advancedUnlockedMask;
        this.sanity = Float.isFinite(sanity) ? Math.max(0.0F, Math.min(100.0F, sanity)) : 100.0F;
        this.endingMask = endingMask & 0xF;
        this.ngPlusCycle = Math.max(0, Math.min(99, ngPlusCycle));
        this.openScreen = openScreen;
    }

    public static void encode(SyncJournalPacket msg, PacketBuffer buf) {
        buf.writeLong(msg.unlockedMask);
        buf.writeLong(msg.advancedUnlockedMask);
        buf.writeFloat(Float.isFinite(msg.sanity) ? Math.max(0.0F, Math.min(100.0F, msg.sanity)) : 100.0F);
        buf.writeInt(msg.endingMask & 0xF);
        buf.writeInt(Math.max(0, Math.min(99, msg.ngPlusCycle)));
        buf.writeBoolean(msg.openScreen);
    }

    public static SyncJournalPacket decode(PacketBuffer buf) {
        return new SyncJournalPacket(
                buf.readLong(),
                buf.readLong(),
                buf.readFloat(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean()
        );
    }

    public static void handle(SyncJournalPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ClientPacketBridge.dispatchSyncJournal(msg));
        ctx.setPacketHandled(true);
    }
}
