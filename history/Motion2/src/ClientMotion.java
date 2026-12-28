package com.theunseen.client.nightfall.anim;

import java.util.WeakHashMap;
import com.theunseen.TheUnseenMod;
import com.theunseen.motion.*;
import com.theunseen.nightfall.grenade.*;
import com.theunseen.nightfall.weapon.*;
import com.theunseen.item.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.*;
import net.minecraft.util.*;
import net.minecraft.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import static com.theunseen.client.nightfall.NightfallClientState.*;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;
import static com.theunseen.motion.MotionPacket.*;

@Mod.EventBusSubscriber(modid="theunseen",value=Dist.CLIENT)
public final class ClientMotion {
    private static boolean initialized;
    private static final WeakHashMap<AbstractClientPlayerEntity, Track> actors=new WeakHashMap<>();
    static final class Track {
        final BodyMotion.State state=new BodyMotion.State();
        final BodyMotion pose=new BodyMotion();
        int start,action,length=1,kind=-1,wind,release;
        Hand hand=Hand.MAIN_HAND;
        boolean released;
        float clock(int age,float f){
            if(kind<0)return -1;
            if(released){
                float dt=age-release+f;
                return dt<0||dt>=ThrowQueue.RECOVERY?-1:ThrowQueue.WINDUP+dt;
            }
            float dt=age-wind+f;
            return dt<0||dt>30?-1:Math.min(ThrowQueue.WINDUP-.05f,dt);
        }
        void receive(MotionPacket m,int age){
            if(m.action==CANCEL){kind=-1;return;}
            if(m.action==WIND||m.action==RELEASE){
                if(m.detail>13)return;
                hand=(m.detail&1)==0?Hand.MAIN_HAND:Hand.OFF_HAND;
                kind=m.detail/2;released=m.action==RELEASE;
                if(released)release=age;else wind=age;
                return;
            }
            start=age;length=m.duration;action=m.action==9?0:m.action;
        }
    }
    static Track track(AbstractClientPlayerEntity p){return actors.computeIfAbsent(p,key->new Track());}
    static void receive(MotionPacket m){
        Minecraft mc=Minecraft.func_71410_x();if(mc.field_71441_e==null)return;
        Entity e=mc.field_71441_e.func_73045_a(m.actor);
        if(e instanceof AbstractClientPlayerEntity)track((AbstractClientPlayerEntity)e).receive(m,e.field_70173_aa);
    }
    @SubscribeEvent public static void setup(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!initialized){
            initialized=true;
            GrenadeView.prepare();
            MotionPacket.receiver=ClientMotion::receive;
            for(String mod:new String[]{"firstperson","notenoughanimations"}){
                if(!ModList.get().isLoaded(mod))continue;
                try{
                    if(mod.equals("firstperson"))FirstPersonLink.install();else NEALink.install();
                    TheUnseenMod.LOGGER.info("Nightfall Motion linked to "+mod);
                }catch(LinkageError|RuntimeException ex){TheUnseenMod.LOGGER.warn("Nightfall Motion optional API unavailable: "+mod,ex);}
            }
        }
        if(Minecraft.func_71410_x().field_71441_e==null)actors.clear();
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof AbstractClientPlayerEntity))return;
        AbstractClientPlayerEntity p=(AbstractClientPlayerEntity)e.player;
        Track a=track(p);
        if(!p.func_70089_S()||a.clock(p.field_70173_aa,0)<0)a.kind=-1;
        double dx=p.func_226277_ct_()-p.field_70169_q, dz=p.func_226281_cx_()-p.field_70166_s;
        float yaw=p.field_70761_aq*(float)Math.PI/180;
        float speed=(float)Math.sqrt(dx*dx+dz*dz);
        float lateral=(float)(dx*Math.cos(yaw)+dz*Math.sin(yaw));
        if(speed>1.3f){speed=0;lateral=0;}
        a.state.tick(speed,lateral,(float)(p.func_226278_cu_()-p.field_70167_r),p.func_233570_aj_(),
            p.func_70051_ag(),p.func_213283_Z()==net.minecraft.entity.Pose.CROUCHING);
    }
    static boolean armed(AbstractClientPlayerEntity p){
        if(p==null)return false;
        Item i=p.func_184614_ca().func_77973_b();
        Track tr=actors.get(p);
        return i instanceof NightfallWeaponItem || i instanceof NightfallGrenadeItem
            || (tr!=null&&tr.clock(p.field_70173_aa,0)>=0);
    }
    static boolean customCamera(AbstractClientPlayerEntity p){
        if(p==null)return false;
        Item i=p.func_184614_ca().func_77973_b();
        return armed(p)||i instanceof EclipseBladeItem||i instanceof FrenziedScytheItem||
            p.func_184592_cb().func_77973_b() instanceof NightfallGrenadeItem;
    }
    static boolean normal(AbstractClientPlayerEntity p){
        net.minecraft.entity.Pose pose=p.func_213283_Z();
        return (pose==net.minecraft.entity.Pose.STANDING||pose==net.minecraft.entity.Pose.CROUCHING)
                &&!p.func_184218_aH()&&!p.func_175149_v()&&!p.func_70617_f_()&&p.func_70089_S();
    }
    public static boolean hide(LivingEntity who, ItemStack stack, HandSide physical){
        if(!(who instanceof AbstractClientPlayerEntity))return false;
        AbstractClientPlayerEntity p=(AbstractClientPlayerEntity)who;
        Hand h=p.func_184591_cq()==physical?Hand.MAIN_HAND:Hand.OFF_HAND;
        Track a=actors.get(p);
        if(a!=null && a.clock(p.field_70173_aa,0)>=0){
            if(h!=a.hand)return true;
            return a.released || !(stack.func_77973_b() instanceof NightfallGrenadeItem);
        }
        return h==Hand.OFF_HAND&&p.func_184614_ca().func_77973_b() instanceof NightfallWeaponItem;
    }
    public static void apply(PlayerModel<?> m,LivingEntity entity,float swing,float amount,float time){
        if(!(entity instanceof AbstractClientPlayerEntity)||time==0)return;
        AbstractClientPlayerEntity p=(AbstractClientPlayerEntity)entity;
        if(!normal(p))return;
        Track a=track(p);float f=clamp(Minecraft.func_71410_x().func_184121_ak());
        float ticks=a.clock(p.field_70173_aa,f);
        Item item=p.func_184614_ca().func_77973_b();
        boolean own=p==Minecraft.func_71410_x().field_71439_g;
        int gun=item instanceof NightfallWeaponItem?((NightfallWeaponItem)item).spec.ordinal():-1;
        boolean grenade=ticks>=0||item instanceof NightfallGrenadeItem;
        if(grenade&&ticks<0)ticks=0;
        int kind=a.kind>=0?a.kind:item instanceof NightfallGrenadeItem?((NightfallGrenadeItem)item).type.ordinal():0;
        int action=own?(animTicks>0?animType:0):a.action;
        float prog=own?1-(animTicks-f)/Math.max(1,animMaxTicks):(p.field_70173_aa-a.start+f)/a.length;
        if(own&&reloading&&reloadTicksLeft>0){action=animType==4?4:3;prog=getReloadProgress(f);}
        if(prog>=1||prog<0)action=0;
        float ads=own?mix(prevAdsProgress,adsProgress,f):0;
        int side=p.func_184591_cq()==HandSide.RIGHT?1:-1;
        if(a.kind>=0&&a.hand==Hand.OFF_HAND)side=-side;
        BodyMotion r=a.pose;
        r.solve(a.state,f,swing*.6662f,time,m.field_78116_c.field_78795_f,side,gun,ads,action,clamp(prog),ticks,kind);
        ModelRenderer d=side>0?m.field_178723_h:m.field_178724_i,s=side>0?m.field_178724_i:m.field_178723_h;
        ModelRenderer body=m.field_78115_e,right=m.field_178721_j,left=m.field_178722_k;
        boolean busy=p.func_184587_cr()||p.field_82175_bq;
        boolean aim=gun>=0||grenade;
        float strength=!aim&&busy?.25f:1;
        body.field_78795_f+=r.bend*strength;body.field_78796_g+=r.turn*strength;
        body.field_78808_h=r.tilt*strength;
        body.field_78797_d+=r.heave;
        right.field_78795_f+=r.rl;left.field_78795_f+=r.ll;
        right.field_78808_h+=r.rSide;left.field_78808_h+=r.lSide;
        if(aim){
            d.field_78795_f=r.dx;d.field_78796_g=r.dy;d.field_78808_h=r.dz;
            s.field_78795_f=r.sx;s.field_78796_g=r.sy;s.field_78808_h=r.sz;
        }else if(!busy){
            d.field_78795_f+=r.dx;d.field_78808_h+=r.dz;
            s.field_78795_f+=r.sx;s.field_78808_h+=r.sz;
        }
        if(!busy||aim){
            float rot=body.field_78796_g;
            d.field_78798_e=side*5*sin(rot);s.field_78798_e=-d.field_78798_e;
            d.field_78800_c=-side*5*cos(rot);s.field_78800_c=-d.field_78800_c;
            d.field_78797_d+=r.heave-side*4*r.tilt;s.field_78797_d+=r.heave+side*4*r.tilt;
        }
        m.field_78116_c.field_78797_d+=r.heave;
        m.field_178720_f.func_217177_a(m.field_78116_c);
        m.field_178734_a.func_217177_a(m.field_178724_i);m.field_178732_b.func_217177_a(m.field_178723_h);
        m.field_178733_c.func_217177_a(m.field_178722_k);m.field_178731_d.func_217177_a(m.field_178721_j);
        m.field_178730_v.func_217177_a(body);
    }
    public static void inertia(AbstractClientPlayerEntity p,NightfallAnimController.Pose pose,float f,float ads,float mass){
        Track a=actors.get(p);if(a==null)return;
        BodyMotion.State s=a.state;
        float lateral=mix(s.lastLateral,s.lateral,f),up=mix(s.lastUp,s.up,f),land=mix(s.lastLand,s.land,f);
        float duck=mix(s.lastCrouch,s.crouch,f),g=1-.93f*ads;
        pose.rootX-=.137f*lateral*g;
        pose.rootRx+=(3.45f*up-5.3f*land+1.6f*duck)*mass*g;
        pose.rootRz+=(-5.3f*lateral+1.35f*up+.9f*duck)*g;
        pose.rootY+=(-.22f*land-.084f*up-.066f*duck)*g;
        pose.rootZ+=(.081f*land-.037f*up)*mass*g;
    }
}
