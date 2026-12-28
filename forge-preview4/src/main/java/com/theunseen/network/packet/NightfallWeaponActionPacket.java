package com.theunseen.network.packet;

import com.theunseen.nightfall.weapon.NightfallWeaponServerHandler;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Strictly PLAY_TO_SERVER intent packet. Carries ZERO damage or ammo values —
 * server validates held item, cooldown, NBT magazine ammo, inventory reserves, and wear.
 */
public class NightfallWeaponActionPacket {

    public static final int ACTION_FIRE = 1;
    public static final int ACTION_RELOAD = 2;
    public static final int ACTION_TOGGLE_MODE = 3;
    public static final int ACTION_UNJAM = 4;
    public static final int ACTION_MELEE = 5;
    public static final int ACTION_INSPECT = 6;
    public static final int ACTION_SET_ATTACHMENT = 7;
    public static final int ACTION_REPAIR_WORKBENCH = 8;
    public static final int ACTION_EXO_PULSE = 9;

    public final int action;
    public final String arg;

    public NightfallWeaponActionPacket(int action, String arg) {
        this.action = Math.max(1, Math.min(9, action));
        this.arg = (arg != null && arg.length() <= 48) ? arg : "";
    }

    public static void encode(NightfallWeaponActionPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.action);
        buf.writeUtf(msg.arg, 48);
    }

    public static NightfallWeaponActionPacket decode(PacketBuffer buf) {
        return new NightfallWeaponActionPacket(buf.readVarInt(), buf.readUtf(48));
    }

    public static void handle(NightfallWeaponActionPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_SERVER) {
            ctx.setPacketHandled(true);
            return;
        }
        ServerPlayerEntity sender = ctx.getSender();
        if (sender != null) {
            ctx.enqueueWork(() -> NightfallWeaponServerHandler.handle(sender, msg));
        }
        ctx.setPacketHandled(true);
    }
}
