package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Strictly PLAY_TO_CLIENT weapon animation, muzzle flash & recoil cue packet.
 */
public class NightfallEffectCuePacket {

    public static final int ANIM_EQUIP = 1;
    public static final int ANIM_FIRE = 2;
    public static final int ANIM_RELOAD = 3;
    public static final int ANIM_EMPTY_RELOAD = 4;
    public static final int ANIM_MELEE = 5;
    public static final int ANIM_JAM = 6;
    public static final int ANIM_UNJAM = 7;
    public static final int ANIM_INSPECT = 8;
    public static final int ANIM_RELOAD_CANCEL = 9;
    public static final int ANIM_RELOAD_DONE = 10;
    public static final int ANIM_MODE_SWITCH = 11;
    public static final int ANIM_HITMARKER = 12;
    public static final int ANIM_HITMARKER_WEAK = 13;
    public static final int ANIM_BOLT_CYCLE = 14;

    public final int animType;
    public final float recoilKick;
    public final int durationTicks;

    public NightfallEffectCuePacket(int animType, float recoilKick, int durationTicks) {
        this.animType = Math.max(0, Math.min(16, animType));
        this.recoilKick = Float.isFinite(recoilKick) ? Math.max(0.0F, Math.min(6.0F, recoilKick)) : 0.0F;
        this.durationTicks = Math.max(0, Math.min(160, durationTicks));
    }

    public static void encode(NightfallEffectCuePacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.animType);
        buf.writeFloat(msg.recoilKick);
        buf.writeVarInt(msg.durationTicks);
    }

    public static NightfallEffectCuePacket decode(PacketBuffer buf) {
        return new NightfallEffectCuePacket(buf.readVarInt(), buf.readFloat(), buf.readVarInt());
    }

    public static void handle(NightfallEffectCuePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchNightfallCue(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
