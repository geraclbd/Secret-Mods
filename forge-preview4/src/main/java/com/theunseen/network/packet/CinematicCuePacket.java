package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Клиентские кинематографичные сигналы (строго PLAY_TO_CLIENT):
 * - CUE_EYELID_DAMP: шторка век сонного паралича и приглушение атмосферы
 * - CUE_GLITCH_BURST: всплеск цифрового глитча и травмы камеры
 * - CUE_GUI_STALKER_FORCE: принудительная активация глаз в GUI следующего контейнера
 * - CUE_MOON_OVERRIDE: тестовое переключение фазы луны (0=reset, 1=blood_moon, 2=eye_moon)
 */
public class CinematicCuePacket {

    public static final int CUE_EYELID_DAMP = 1;
    public static final int CUE_GLITCH_BURST = 2;
    public static final int CUE_GUI_STALKER_FORCE = 3;
    public static final int CUE_MOON_OVERRIDE = 4;
    public static final int CUE_SCREAMER_VARIANT = 5;
    public static final int CUE_ABSOLUTE_SILENCE = 6;
    // Protocol 7 already carries auxMode 0..10. Older clients hear the silence only.
    public static final int AUX_FARM_ILLUSION = 2;
    public static final int CUE_COLOSSUS_TREMOR = 7;
    public static final int CUE_DAY21_SKY = 8;

    public final int cueType;
    public final int durationTicks;
    public final float intensity;
    public final int auxMode;

    public CinematicCuePacket(int cueType, int durationTicks, float intensity, int auxMode) {
        this.cueType = Math.max(0, Math.min(8, cueType));
        this.durationTicks = Math.max(0, Math.min(2400, durationTicks));
        this.intensity = Float.isFinite(intensity) ? Math.max(0.0F, Math.min(1.0F, intensity)) : 0.0F;
        this.auxMode = Math.max(0, Math.min(10, auxMode));
    }

    public static void encode(CinematicCuePacket msg, PacketBuffer buf) {
        buf.writeVarInt(Math.max(0, Math.min(8, msg.cueType)));
        buf.writeVarInt(Math.max(0, Math.min(2400, msg.durationTicks)));
        buf.writeFloat(Float.isFinite(msg.intensity) ? Math.max(0.0F, Math.min(1.0F, msg.intensity)) : 0.0F);
        buf.writeVarInt(Math.max(0, Math.min(10, msg.auxMode)));
    }

    public static CinematicCuePacket decode(PacketBuffer buf) {
        int cue = Math.max(0, Math.min(8, buf.readVarInt()));
        int dur = Math.max(0, Math.min(2400, buf.readVarInt()));
        float inten = buf.readFloat();
        int aux = Math.max(0, Math.min(10, buf.readVarInt()));
        if (!Float.isFinite(inten)) {
            inten = 0.0F;
        }
        return new CinematicCuePacket(cue, dur, Math.max(0.0F, Math.min(1.0F, inten)), aux);
    }

    public static void handle(CinematicCuePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchCinematicCue(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
