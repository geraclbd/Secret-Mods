package com.theunseen.motion;

import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.*;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Server-to-client choreography only. No input, damage or inventory data. */
public final class MotionPacket {
    public static final int WIND=20, RELEASE=21, CANCEL=22;
    public static volatile Consumer<MotionPacket> receiver = m->{};
    public final int actor, action, duration, detail;
    public MotionPacket(int actor,int action,int duration,int detail){
        this.actor=actor; this.action=action; this.duration=Math.max(1,Math.min(160,duration)); this.detail=detail;
    }
    public static void register(int index){
        ModNetworking.CHANNEL.registerMessage(index,MotionPacket.class,MotionPacket::encode,MotionPacket::decode,MotionPacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    public static void encode(MotionPacket m,PacketBuffer b){
        b.func_150787_b(m.actor); b.writeByte(m.action); b.writeByte(m.duration); b.writeByte(m.detail);
    }
    public static MotionPacket decode(PacketBuffer b){
        return new MotionPacket(b.func_150792_a(),b.readUnsignedByte(),b.readUnsignedByte(),b.readUnsignedByte());
    }
    static void handle(MotionPacket m, Supplier<NetworkEvent.Context> context){
        NetworkEvent.Context c=context.get();
        if(c.getDirection()==NetworkDirection.PLAY_TO_CLIENT && c.getSender()==null)
            c.enqueueWork(()->receiver.accept(m));
        c.setPacketHandled(true);
    }
    static void grenade(ServerPlayerEntity p,int action,int detail){
        if(p.field_71135_a!=null)
            ModNetworking.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),
                new MotionPacket(p.func_145782_y(),action,ThrowQueue.WINDUP,detail));
    }
    public static void cue(ServerPlayerEntity p,Object o){
        ModNetworking.sendToPlayer(p,o);
        if(p==null || p.field_71135_a==null || !(o instanceof NightfallEffectCuePacket))return;
        NightfallEffectCuePacket c=(NightfallEffectCuePacket)o;
        if(c.animType<1 || c.animType>14 || c.animType==12 || c.animType==13)return;
        ModNetworking.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(()->p),
            new MotionPacket(p.func_145782_y(),c.animType,c.durationTicks,0));
    }
}
