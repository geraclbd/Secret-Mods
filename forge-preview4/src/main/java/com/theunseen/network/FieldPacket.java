package com.theunseen.network;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import java.util.function.Supplier;

public final class FieldPacket {
    public final int fear, chapter, cue;
    public FieldPacket(int f,int s,int c){fear=f;chapter=s;cue=c;}
    public static void encode(FieldPacket p,PacketBuffer buf){buf.writeByte(p.fear).writeByte(p.chapter).writeByte(p.cue);}
    public static FieldPacket decode(PacketBuffer b){return new FieldPacket(b.readUnsignedByte(),b.readUnsignedByte(),b.readUnsignedByte());}
    public static void handle(FieldPacket p,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context ctx=supplier.get();
        ctx.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.theunseen.client.FieldDisplay.receive(p)));
        ctx.setPacketHandled(true);
    }
}
