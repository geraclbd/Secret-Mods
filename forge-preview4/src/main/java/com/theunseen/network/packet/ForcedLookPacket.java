package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class ForcedLookPacket {

    private static final double MAX_HORIZ_COORD = 3.0E7D;
    private static final double MIN_Y_COORD = -64.0D;
    private static final double MAX_Y_COORD = 320.0D;

    public final double targetX;
    public final double targetY;
    public final double targetZ;
    public final int durationTicks;

    public ForcedLookPacket(double targetX, double targetY, double targetZ, int durationTicks) {
        if (!isValidCoord(targetX, targetY, targetZ)) {
            this.targetX = 0.0D;
            this.targetY = 0.0D;
            this.targetZ = 0.0D;
            this.durationTicks = 0;
        } else {
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.durationTicks = Math.max(0, Math.min(40, durationTicks));
        }
    }

    private static boolean isValidCoord(double x, double y, double z) {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                && Math.abs(x) <= MAX_HORIZ_COORD
                && Math.abs(z) <= MAX_HORIZ_COORD
                && y >= MIN_Y_COORD && y <= MAX_Y_COORD;
    }

    public static void encode(ForcedLookPacket msg, PacketBuffer buf) {
        if (!isValidCoord(msg.targetX, msg.targetY, msg.targetZ)) {
            buf.writeDouble(0.0D);
            buf.writeDouble(0.0D);
            buf.writeDouble(0.0D);
            buf.writeVarInt(0);
            return;
        }
        buf.writeDouble(msg.targetX);
        buf.writeDouble(msg.targetY);
        buf.writeDouble(msg.targetZ);
        buf.writeVarInt(Math.max(0, Math.min(40, msg.durationTicks)));
    }

    public static ForcedLookPacket decode(PacketBuffer buf) {
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        int duration = Math.max(0, Math.min(40, buf.readVarInt()));
        if (!isValidCoord(x, y, z)) {
            return new ForcedLookPacket(0.0D, 0.0D, 0.0D, 0);
        }
        return new ForcedLookPacket(x, y, z, duration);
    }

    public static void handle(ForcedLookPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchForcedLook(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
