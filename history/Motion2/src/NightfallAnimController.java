package com.theunseen.client.nightfall.anim;

import com.theunseen.client.nightfall.NightfallClientState;
import static com.theunseen.client.nightfall.NightfallClientState.*;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3d;

/** Render-thread only. Root translations use the original renderer's scale.
 * Root angles are degrees, ModelRenderer angles radians, parts and hands in pixels. */
public final class NightfallAnimController {
    public static final class Pose {
        public float rootX,rootY,rootZ,rootRx,rootRy,rootRz;
        public float lHandDx,lHandDy,lHandDz,rHandDx,rHandDy,rHandDz;
        void clear(){
            rootX=rootY=rootZ=rootRx=rootRy=rootRz=0;
            lHandDx=lHandDy=lHandDz=rHandDx=rHandDy=rHandDz=0;
        }
    }
    public static final Pose POSE=new Pose();
    private NightfallAnimController(){}
    static float clamp(float a){return Math.max(0,Math.min(1,a));}
    static float mix(float a,float b,float t){return a+(b-a)*t;}
    static float ease(float t,float a,float b){float s=clamp((t-a)/(b-a));return s*s*(3-2*s);}
    static float arc(float t,float a,float b,float c,float d){return ease(t,a,b)*(1-ease(t,c,d));}
    static float sin(double t){return (float)Math.sin(t);}
    static float cos(double t){return (float)Math.cos(t);}
    // Weight, muzzle rise, rearward travel, roll, inspection yaw and reload cant.
    private enum Rig {
        PISTOL(.64f,8.0f,.135f,2.1f, 35, 29),
        PUMP(1.19f,9.2f,.21f,2.9f, 26, 41),
        ROCK(1.02f,4.6f,.107f,1.9f, 28, 26),
        STRAIGHT(.93f,3.55f,.09f,-1.2f,31,20),
        TOP(.78f,2.9f,.082f,1.45f,37,-31),
        BOLT(1.28f,7.7f,.17f,-2.5f,24,17),
        BELT(1.46f,3.3f,.095f,1.5f,22,-23),
        PULSE(.97f,3.8f,.126f,-2.1f,29,30),
        VOID(1.23f,6.1f,.158f,3.35f,25,-35);
        final float weight,rise,back,roll,inspect,cant;
        Rig(float w,float r,float b,float s,float i,float c){weight=w;rise=r;back=b;roll=s;inspect=i;cant=c;}
    }
    static Rig rig(String id){
        switch(id){
            case "nf12_reaper":return Rig.PUMP;
            case "nf74_hunter":return Rig.ROCK;
            case "nf416_spectre":return Rig.STRAIGHT;
            case "nf90_phantom":return Rig.TOP;
            case "nf308_sentinel":return Rig.BOLT;
            case "nf249_cerberus":return Rig.BELT;
            case "nfx01_oblivion":return Rig.PULSE;
            case "nfx02_voidbreaker":return Rig.VOID;
            default:return Rig.PISTOL;
        }
    }
    public static void solve(AbstractClientPlayerEntity player,ItemStack stack,AbstractNightfallWeaponModel m,float frame){
        float f=clamp(frame);
        m.resetDynamicPose();
        Pose p=POSE;
        p.clear();
        Rig r=rig(m.id);
        float ads=clamp(mix(prevAdsProgress,adsProgress,f));
        // Smooth approach to the optical axis, with maximum damping near full aim.
        ads=ads*ads*(3-2*ads);
        float sprint=clamp(mix(prevSprintBlend,sprintBlend,f))*(1-ads);
        float time=(player.field_70173_aa%1000000)+f;
        Vector3d v=player.func_213322_ci();
        float speed=clamp(4.2f*(float)Math.sqrt(v.field_72450_a*v.field_72450_a+v.field_72449_c*v.field_72449_c));
        int action=animTicks>0?animType:0;
        float t=clamp(1-(animTicks-f)/Math.max(1,animMaxTicks));
        if(reloading && reloadTicksLeft>0){action=animType==4?4:3;t=clamp(getReloadProgress(f));}
        boolean service=action==3||action==4||action==8;
        float busy=service?arc(t,0,.13f,.87f,1):0;
        ads*=1-busy;
        float walk=bobPhase-.18f*(1-f)*speed,free=1-ads;
        float pace=free*speed*(1-busy),dash=sprint*free*(1-busy);
        float breathe=(sin(.106f*time)+.34f*sin(.184f*time))*.72f;
        NightfallAttachment optic=NightfallWeaponItem.getAttachment(stack,NightfallAttachment.Slot.OPTIC);
        float top=r==Rig.TOP?4.06f:r==Rig.BELT?3.1f:r==Rig.PUMP?2.54f:r==Rig.BOLT?2.37f:r==Rig.ROCK?2.75f:r==Rig.VOID?2.71f:2.52f;
        float line=optic==NightfallAttachment.SCOPE?1.15f:optic==NightfallAttachment.REFLEX?.78f:r==Rig.ROCK?.41f:.26f;
        float y=-(top+line)*m.fpScale/16;
        p.rootX=mix(m.fpOffX,0,ads)+free*swayYaw*.0026f+pace*.022f*sin(walk);
        p.rootY=mix(m.fpOffY,y,ads)+free*(.008f*breathe+.0024f*swayPitch)-pace*.017f*cos(2*walk);
        p.rootZ=m.fpOffZ+ads*.051f+pace*.012f*sin(walk*2-.45f);
        p.rootRx=free*(.26f*breathe+.16f*swayPitch)+pace*.77f*sin(2*walk);
        p.rootRy=free*.21f*swayYaw+.65f*pace*sin(walk-.43f);
        p.rootRz=pace*.89f*cos(walk)-.065f*swayYaw*free;
        p.rootX-=dash*(.19f+.038f*sin(walk));p.rootY-=dash*(.18f+.036f*cos(2*walk));
        p.rootZ+=dash*.068f;p.rootRy+=dash*(r==Rig.PISTOL?21:34);p.rootRx-=dash*12;
        p.rootRz+=dash*(17+3.1f*sin(walk-.33f));
        ClientMotion.inertia(player,p,f,ads,r.weight);
        ModelRenderer bolt=m.boltOrSlide;
        switch(action){
          case 1:{
            float draw=1-ease(t,0,.78f),lock=arc(t,.46f,.81f,.81f,1);
            p.rootY-=.51f*draw-.028f*lock;p.rootZ+=.18f*draw;
            p.rootRx+=-51*draw+4*lock;p.rootRz-=27*draw;p.rootX+=.23f*draw;
            p.lHandDy-=3.9f*(1-ease(t,.11f,.86f));break;
          }
          case 2:case 14:{
            boolean manual=action==14&&(r==Rig.PUMP||r==Rig.BOLT);
            float a=manual?clamp(t*2.35f):t;
            float kick=arc(a,0,.135f,.14f,.69f),over=arc(a,.34f,.65f,.7f,1);
            float gain=1-.46f*ads;
            p.rootZ+=gain*r.back*(1.07f*kick-.14f*over);
            p.rootRx+=gain*r.rise*(arc(a,.01f,.19f,.21f,.76f)-.15f*over);
            p.rootRy+=gain*r.roll*.45f*(kick-over*.51f);
            p.rootRz+=gain*r.roll*arc(a,.01f,.28f,.33f,.92f);
            p.rHandDz+=.37f*kick;p.lHandDy-=.34f*arc(a,.12f,.29f,.33f,.8f);
            m.trigger.field_78798_e=.28f*arc(a,0,.09f,.28f,.73f);
            if(manual)cycle(m,p,r,t);
            else if(r!=Rig.PUMP&&r!=Rig.BOLT)bolt.field_78798_e=(r==Rig.PISTOL?1.6f:r==Rig.BELT?1.3f:.86f)*arc(t,0,.19f,.28f,.61f);
            if(r==Rig.PULSE||r==Rig.VOID){
             m.energyCore.field_78808_h=(r==Rig.PULSE?1:-1)*.84f*arc(t,0,.4f,.42f,1);
             m.energyCore.field_78798_e=kick*(r==Rig.PULSE?1.4f:1.75f);
            }break;
          }
          case 3:case 4:reload(m,p,r,t,action==4);break;
          case 5:{
            float back=arc(t,0,.23f,.23f,.46f),cut=arc(t,.22f,.43f,.48f,1);
            p.rootX+=.12f*back-.46f*cut;p.rootY+=.095f*back-.13f*cut;p.rootZ+=.12f*back-.27f*cut;
            p.rootRz+=29*cut-12*back;p.rootRy+=22*cut-17*back;p.rootRx-=12*cut;break;
          }
          case 6:case 7:{
            float roll=arc(t,0,.23f,.69f,1),tug=arc(t,.25f,.53f,.59f,.78f);
            p.rootRx+=8*roll;p.rootRz+=(action==6?13:27)*roll;p.rootX-=.12f*roll;
            bolt.field_78798_e=tug*(action==6?.3f:1.54f);
            p.lHandDy+=3.18f*roll;p.lHandDz+=4.4f*roll+bolt.field_78798_e;
            break;
          }
          case 8:{
            float a=arc(t,0,.24f,.32f,.61f),b=arc(t,.32f,.64f,.78f,1);
            float show=arc(t,0,.19f,.79f,1),test=arc(t,.61f,.69f,.72f,.81f);
            p.rootX-=show*.33f;p.rootY+=show*.081f;p.rootZ+=.088f*show+.04f*b;
            p.rootRy+=r.inspect*(a-.79f*b);p.rootRx+=8*a-6*b+2*test;
            p.rootRz+=-32*a+26*b;p.lHandDx-=.94f*a;p.rHandDy+=.36f*test;
            if(r==Rig.PULSE||r==Rig.VOID)m.energyCore.field_78808_h=(r==Rig.PULSE?1:-1)*2.1f*b;
            else if(r==Rig.BELT)hinge(m.feedCover,-.41f*test,2.52f,-4.76f);
            else bolt.field_78798_e=(r==Rig.PUMP?.36f:.59f)*test;
            break;
          }
          case 10:case 11:{
            float tap=arc(t,0,.27f,.32f,1);
            p.rootRz+=tap*(action==10?-2.8f:9);p.rootY-=.031f*tap;p.rHandDx+=.42f*tap;break;
          }
        }
        if(r!=Rig.PUMP)copy(m.magazine,m.extMag);
    }
    static void copy(ModelRenderer a,ModelRenderer b){
      b.field_78800_c=a.field_78800_c;b.field_78797_d=a.field_78797_d;b.field_78798_e=a.field_78798_e;
      b.field_78795_f=a.field_78795_f;b.field_78796_g=a.field_78796_g;b.field_78808_h=a.field_78808_h;
    }
    private static void hinge(ModelRenderer b,float angle,float y,float z){
      b.field_78795_f=angle;b.field_78797_d=y*(1-cos(angle))+z*sin(angle);b.field_78798_e=z*(1-cos(angle))-y*sin(angle);
    }
    private static void cycle(AbstractNightfallWeaponModel m,Pose p,Rig r,float u){
      float take=arc(u,.1f,.32f,.76f,1),slide=arc(u,.3f,.54f,.6f,.84f);
      ModelRenderer b=m.boltOrSlide;
      if(r==Rig.PUMP){
       b.field_78798_e=3.36f*slide;p.lHandDz+=b.field_78798_e;
       p.rootRx+=-4*slide+1.55f*arc(u,.7f,.86f,.86f,1);p.rootRz+=8*take;
      }else{
       float angle=.94f*arc(u,.17f,.35f,.78f,.94f);
       b.field_78808_h=angle;b.field_78800_c=1.38f*sin(angle);b.field_78797_d=1.38f*(1-cos(angle));
       b.field_78798_e=2.92f*slide;p.rHandDx+=2.63f*take;p.rHandDy+=3.74f*take+angle;
       p.rHandDz+=b.field_78798_e-2.37f*take;p.rootRx-=3.41f*slide;p.rootRz-=9*take;
      }
    }
    private static void reload(AbstractNightfallWeaponModel m,Pose p,Rig r,float t,boolean empty){
      ModelRenderer mag=m.magazine,bolt=m.boltOrSlide;
      float hold=arc(t,0,.19f,.79f,1),release=arc(t,.14f,.34f,.43f,.63f);
      float out=arc(t,.165f,.37f,.46f,.67f),seat=arc(t,.59f,.69f,.69f,.77f);
      float rock=arc(t,.26f,.39f,.48f,.64f),rack=arc(t,.71f,.81f,.84f,.938f);
      float reach=arc(t,.018f,.155f,.68f,.904f);
      p.rootX-=.148f*hold;p.rootZ+=.093f*hold;p.rootY+=.037f*hold+.021f*seat;
      p.rootRz+=r.cant*(hold+.15f*rock-.078f*seat);
      p.rootRx+=8*hold-4*rock+2.7f*seat;p.rootRy-=11*hold+4*release;
      if(!empty){p.rootRy+=5.2f*release;p.rootX-=.058f*rock;p.rootRx-=3*hold;}
      float x=-1.52f*rock,y=-5.4f*out+.19f*seat,z=.32f*out,dx=-.43f,dy=-3.3f,dz=-1.26f;
      switch(r){
       case PISTOL:
        dz=1.78f;dy=-4.38f;y=-4.91f*out+.21f*seat;x=-1.26f*rock;z=.93f*release;
        mag.field_78808_h=-.27f*rock;
        bolt.field_78798_e=empty?1.44f*arc(t,0,.14f,.705f,.76f):.86f*rack;
        p.rootRx+=3*seat;break;
       case PUMP:{
        float one=arc(t,.078f,.19f,.23f,.37f),two=arc(t,.39f,.52f,.56f,.71f);
        float shells=empty?one+two:arc(t,.105f,.322f,.435f,.633f);
        x=-1.96f*shells;y=-2.69f*shells;z=1.41f*shells;
        dz=-1.12f;dy=-.89f;mag.field_78795_f=.46f*shells;
        p.rootRz+=11*hold-5*shells;p.rootRx-=4.5f*shells;
        bolt.field_78798_e=empty?3.17f*rack:0;
        p.lHandDz+=bolt.field_78798_e;reach=arc(t,0,.09f,.63f,.73f);break;
       }
       case ROCK:
        hinge(mag,.58f*release-.11f*seat,-.2f,-2.36f);
        y=-4.84f*out;z=1.42f*rock;dz=-2.18f;p.rootRy-=8*release;break;
       case STRAIGHT:
        x=-2.35f*rock;y=-5.95f*out+.32f*seat;mag.field_78808_h=-.21f*rock;
        p.rootRx-=2*release;break;
       case TOP:
        x=-2.84f*rock;y=3.71f*out-.21f*seat;z=-3.6f*release;
        dz=-2.33f;dy=2.9f;mag.field_78795_f=.27f*rock;mag.field_78808_h=-.22f*rock;
        p.rootRy-=8*hold;break;
       case BOLT:
        x=-1.85f*rock;y=-4.42f*out+.17f*seat;mag.field_78808_h=.22f*rock;
        if(empty)cycle(m,p,r,clamp((t-.65f)/.35f));else p.rootRx-=3.15f*rack;break;
       case BELT:{
        float open=arc(t,.061f,.218f,.7f,.887f);
        hinge(m.feedCover,-1.04f*open,2.58f,-4.8f);
        x=-3.38f*rock;y=-5.79f*out;z=.83f*out;dy=-3.9f;
        p.rootRx-=7*open;p.rootY-=.079f*open;
        p.lHandDy+=6.5f*(arc(t,0,.09f,.15f,.27f)+arc(t,.63f,.74f,.79f,.9f));break;
       }
       case PULSE:case VOID:{
        boolean plasma=r==Rig.PULSE;float k=plasma?-1:1;
        x=k*3.4f*rock;y=-4.27f*out;z=.97f*release;
        mag.field_78808_h=.41f*k*rock;
        m.energyCore.field_78808_h=-k*(plasma?1.58f:2.36f)*arc(t,.13f,.36f,.61f,.86f);
        m.energyCore.field_78798_e=1.61f*release-.63f*seat;
        p.rootRy+=k*9*rock;p.rootZ-=.08f*seat;break;
       }
      }
      mag.field_78800_c+=x;mag.field_78797_d+=y;mag.field_78798_e+=z;
      p.lHandDx+=(dx-m.lHandX)*reach+x;p.lHandDy+=(dy-m.lHandY)*reach+y;p.lHandDz+=(dz-m.lHandZ)*reach+z;
      if(r!=Rig.PUMP&&r!=Rig.BOLT&&r!=Rig.PISTOL)bolt.field_78798_e=(empty?1.54f:.38f)*rack;
    }
}
