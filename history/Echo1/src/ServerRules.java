package com.theunseen.stability;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.entity.player.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.workbench.NightfallWorkbenchBlock;
import com.theunseen.entity.OtherYouEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;

/** Only called by Forge's world thread. No client class references. */
public final class ServerRules {
    private ServerRules(){}
    private static final Map<UUID,Visit> visits=new HashMap<>();
    private static final WeakHashMap<OtherYouEntity,Windup> strikes=new WeakHashMap<>();
    static final class Visit {
        final WeakReference<ServerWorld> level;
        final WeakReference<ServerPlayerEntity> user;
        final WeakReference<ItemStack> held;
        final BlockPos pos;
        long last;
        Visit(ServerWorld w,ServerPlayerEntity p,BlockPos b){
            level=new WeakReference<>(w);user=new WeakReference<>(p);
            pos=new BlockPos(b.func_177958_n(),b.func_177956_o(),b.func_177952_p());
            held=new WeakReference<>(p.func_184614_ca());last=w.func_82737_E();
        }
        boolean valid(ServerPlayerEntity p){
            ServerWorld w=p.func_71121_q();
            if(user.get()!=p||w==null||level.get()!=w||held.get()!=p.func_184614_ca())return false;
            long time=w.func_82737_E();
            if(time<last||time-last>2400L)return false;
            if(!(p.func_70092_e(pos.func_177958_n()+.5,pos.func_177956_o()+.5,pos.func_177952_p()+.5)<=36.0))return false;
            if(!w.func_175667_e(pos) || !(w.func_180495_p(pos).func_177230_c() instanceof NightfallWorkbenchBlock))return false;
            last=time;return true;
        }
    }
    public static void open(World world,BlockPos pos,PlayerEntity user){
        if(!(world instanceof ServerWorld)||!(user instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)user;
        visits.remove(p.func_110124_au());
        if(!p.func_70089_S()||p.func_175149_v())return;
        Visit v=new Visit((ServerWorld)world,p,pos);
        if(v.valid(p))visits.put(p.func_110124_au(),v);
    }
    public static void leave(UUID id){visits.remove(id);}
    public static void reset(){visits.clear();strikes.clear();}
    public static int validAction(int action){return action>=1&&action<=9?action:0;}
    public static int action(NightfallWeaponActionPacket pkt,ServerPlayerEntity p){
        int n=validAction(pkt.action);
        if(n!=7&&n!=8)return n;
        UUID id=p.func_110124_au();
        if(n==7&&"__close__".equals(pkt.arg)){leave(id);return 0;}
        Visit v=visits.get(id);
        if(v==null)return 0;
        if(!v.valid(p)){leave(id);return 0;}
        return n;
    }
    static final class Windup {
        final int start,delay,style;
        final UUID target;
        Windup(int tick,UUID id,int d,int s){start=tick;target=id;delay=d;style=s;}
    }
    public static int strike(OtherYouEntity e,ServerPlayerEntity p,double range,int cooldown){
        Windup pending=strikes.get(e);
        int tick=e.field_70173_aa;
        if(pending==null && cooldown>0)return cooldown;
        if(!(range<=2.3)|| !e.func_70685_l(p) || !p.func_70089_S() || p.func_175149_v()){
            if(strikes.remove(e)!=null)e.triggerActionTicks(0);return cooldown;
        }
        if(pending==null){
            int previous=e.getSpecialFlag();
            int style=previous==1?2:previous==2?3:1;
            int delay=style==2?9:style==3?12:7;
            e.setSpecialFlag(style);
            strikes.put(e,new Windup(tick,p.func_110124_au(),delay,style));
            e.setAIState(HorrorAIState.ATTACKING);e.triggerActionTicks(delay+10);
            return delay+17;
        }
        int elapsed=tick-pending.start;
        if(!pending.target.equals(p.func_110124_au())||elapsed>pending.delay+3||elapsed<0){
            if(strikes.remove(e)!=null)e.triggerActionTicks(0);return cooldown;
        }
        e.setAIState(HorrorAIState.ATTACKING);
        if(elapsed>=pending.delay){
            strikes.remove(e);
            if(p.func_70097_a(ModDamageSources.otherYouBetrayal(e),8f)){
                SanityManager.adjustSanity(p,-6f);
                if(pending.style==3 && p.func_70089_S()){
                    double x=e.func_226277_ct_()-p.func_226277_ct_();
                    double z=e.func_226281_cx_()-p.func_226281_cx_();
                    double len=Math.sqrt(x*x+z*z);
                    if(len>.85 && len<=2.3){
                        double force=Math.min(.48,(len-.85)*.45)/len;
                        p.func_70024_g(x*force,0,z*force);
                        p.field_70133_I=true;
                    }
                }
            }
        }
        return cooldown;
    }
}
