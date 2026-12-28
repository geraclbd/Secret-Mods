package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncHorrorStatePacket {

    public final int currentDay;
    public final boolean iSeeYouActive;
    public final float distanceToEntity;
    public final boolean isBehindYouPhase;
    public final boolean nightmareActive;
    public final boolean parkourActive;
    public final int screamerTicks;
    public final int cameraShakeTicks;
    public final int windowTitleMode;
    public final boolean muteVanillaMusic;
    public final boolean curseCleared;
    public final String parkourFlashText;

    public SyncHorrorStatePacket(int currentDay,
                                 boolean iSeeYouActive,
                                 float distanceToEntity,
                                 boolean isBehindYouPhase,
                                 boolean nightmareActive,
                                 boolean parkourActive,
                                 int screamerTicks,
                                 int cameraShakeTicks,
                                 int windowTitleMode,
                                 boolean muteVanillaMusic,
                                 boolean curseCleared,
                                 String parkourFlashText) {
        this.currentDay = Math.max(1, Math.min(100000, currentDay));
        this.iSeeYouActive = iSeeYouActive;
        this.distanceToEntity = Float.isFinite(distanceToEntity)
                ? Math.max(0.0F, Math.min(1024.0F, distanceToEntity))
                : 65.0F;
        this.isBehindYouPhase = isBehindYouPhase;
        this.nightmareActive = nightmareActive;
        this.parkourActive = parkourActive;
        this.screamerTicks = Math.max(0, Math.min(100, screamerTicks));
        this.cameraShakeTicks = Math.max(0, Math.min(100, cameraShakeTicks));
        this.windowTitleMode = Math.max(0, Math.min(3, windowTitleMode));
        this.muteVanillaMusic = muteVanillaMusic;
        this.curseCleared = curseCleared;
        String safeFlash = (parkourFlashText != null) ? parkourFlashText : "";
        this.parkourFlashText = safeFlash.length() > 64 ? safeFlash.substring(0, 64) : safeFlash;
    }

    public static void encode(SyncHorrorStatePacket msg, PacketBuffer buf) {
        buf.writeVarInt(Math.max(1, Math.min(100000, msg.currentDay)));
        buf.writeBoolean(msg.iSeeYouActive);
        float safeDist = Float.isFinite(msg.distanceToEntity)
                ? Math.max(0.0F, Math.min(1024.0F, msg.distanceToEntity))
                : 65.0F;
        buf.writeFloat(safeDist);
        buf.writeBoolean(msg.isBehindYouPhase);
        buf.writeBoolean(msg.nightmareActive);
        buf.writeBoolean(msg.parkourActive);
        buf.writeVarInt(Math.max(0, Math.min(100, msg.screamerTicks)));
        buf.writeVarInt(Math.max(0, Math.min(100, msg.cameraShakeTicks)));
        buf.writeVarInt(Math.max(0, Math.min(3, msg.windowTitleMode)));
        buf.writeBoolean(msg.muteVanillaMusic);
        buf.writeBoolean(msg.curseCleared);
        String safeFlash = (msg.parkourFlashText != null) ? msg.parkourFlashText : "";
        buf.writeUtf(safeFlash.length() > 64 ? safeFlash.substring(0, 64) : safeFlash, 64);
    }

    public static SyncHorrorStatePacket decode(PacketBuffer buf) {
        int currentDay = Math.max(1, Math.min(100000, buf.readVarInt()));
        boolean iSeeYouActive = buf.readBoolean();
        float rawDist = buf.readFloat();
        float distanceToEntity = Float.isFinite(rawDist)
                ? Math.max(0.0F, Math.min(1024.0F, rawDist))
                : 65.0F;
        boolean isBehindYouPhase = buf.readBoolean();
        boolean nightmareActive = buf.readBoolean();
        boolean parkourActive = buf.readBoolean();
        int screamerTicks = Math.max(0, Math.min(100, buf.readVarInt()));
        int cameraShakeTicks = Math.max(0, Math.min(100, buf.readVarInt()));
        int windowTitleMode = Math.max(0, Math.min(3, buf.readVarInt()));
        boolean muteVanillaMusic = buf.readBoolean();
        boolean curseCleared = buf.readBoolean();
        String parkourFlashText = buf.readUtf(64);
        return new SyncHorrorStatePacket(
                currentDay,
                iSeeYouActive,
                distanceToEntity,
                isBehindYouPhase,
                nightmareActive,
                parkourActive,
                screamerTicks,
                cameraShakeTicks,
                windowTitleMode,
                muteVanillaMusic,
                curseCleared,
                parkourFlashText
        );
    }

    public boolean hasOneShotEffects() {
        return this.screamerTicks > 0
                || this.cameraShakeTicks > 0
                || (this.parkourFlashText != null && !this.parkourFlashText.isEmpty());
    }

    public boolean matchesPersistentState(SyncHorrorStatePacket other) {
        if (other == null) {
            return false;
        }
        return this.currentDay == other.currentDay
                && this.iSeeYouActive == other.iSeeYouActive
                && Math.round(this.distanceToEntity) == Math.round(other.distanceToEntity)
                && this.isBehindYouPhase == other.isBehindYouPhase
                && this.nightmareActive == other.nightmareActive
                && this.parkourActive == other.parkourActive
                && this.windowTitleMode == other.windowTitleMode
                && this.muteVanillaMusic == other.muteVanillaMusic
                && this.curseCleared == other.curseCleared;
    }

    public static void handle(SyncHorrorStatePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchSyncHorrorState(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
