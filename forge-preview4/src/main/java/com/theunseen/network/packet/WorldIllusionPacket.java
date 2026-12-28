package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Strictly PLAY_TO_CLIENT temporary world visual illusions (zero world modification):
 * - ILLUSION_EYES: watching eyes placed on walls/trees/caves (vanish on approach)
 * - ILLUSION_FALSE_BLOCKS: temporary visual reality-glitch blocks from The Error
 * - ILLUSION_SHADOW_TREES: moving forest silhouettes from The Rootborn
 * - ILLUSION_LIGHT_DIM: temporary local shadow darkening pulse
 */
public class WorldIllusionPacket {

    public static final int ILLUSION_EYES = 1;
    public static final int ILLUSION_FALSE_BLOCKS = 2;
    public static final int ILLUSION_SHADOW_TREES = 3;
    public static final int ILLUSION_LIGHT_DIM = 4;

    public static final int MAX_ENTRIES = 24;

    public static final class Entry {
        public final BlockPos pos;
        public final int aux; // face ordinal (0..5) or visual block variant (0..4)
        public final int durationTicks;

        public Entry(BlockPos pos, int aux, int durationTicks) {
            this.pos = pos.immutable();
            this.aux = Math.max(0, Math.min(15, aux));
            this.durationTicks = Math.max(20, Math.min(20 * 45, durationTicks));
        }
    }

    public final int illusionType;
    public final List<Entry> entries;

    public WorldIllusionPacket(int illusionType, List<Entry> entries) {
        this.illusionType = Math.max(1, Math.min(4, illusionType));
        if (entries == null || entries.isEmpty()) {
            this.entries = Collections.emptyList();
        } else {
            int count = Math.min(MAX_ENTRIES, entries.size());
            List<Entry> copy = new ArrayList<Entry>(count);
            for (int i = 0; i < count; i++) {
                Entry e = entries.get(i);
                if (e != null && e.pos != null) {
                    copy.add(e);
                }
            }
            this.entries = copy;
        }
    }

    public static void encode(WorldIllusionPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.illusionType);
        int count = Math.min(MAX_ENTRIES, msg.entries.size());
        buf.writeVarInt(count);
        for (int i = 0; i < count; i++) {
            Entry e = msg.entries.get(i);
            buf.writeBlockPos(e.pos);
            buf.writeByte(e.aux);
            buf.writeVarInt(e.durationTicks);
        }
    }

    public static WorldIllusionPacket decode(PacketBuffer buf) {
        int type = Math.max(1, Math.min(4, buf.readVarInt()));
        int count = Math.max(0, Math.min(MAX_ENTRIES, buf.readVarInt()));
        List<Entry> list = new ArrayList<Entry>(count);
        for (int i = 0; i < count; i++) {
            BlockPos pos = buf.readBlockPos();
            int aux = buf.readByte() & 0xFF;
            int dur = buf.readVarInt();
            list.add(new Entry(pos, aux, dur));
        }
        return new WorldIllusionPacket(type, list);
    }

    public static void handle(WorldIllusionPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchWorldIllusion(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
