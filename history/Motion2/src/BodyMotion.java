package com.theunseen.client.nightfall.anim;

import com.theunseen.motion.ThrowQueue;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;

/** Angles in radians for the player, degrees for first-person matrices.
 * Positive side means right-handed. A single time base drives the two views. */
public final class BodyMotion {
    public static final class State {
        public float stride,run,crouch,air,lateral,land,up,fall;
        public float lastStride,lastRun,lastCrouch,lastAir,lastLateral,lastLand,lastUp;
        public void tick(float speed,float side,float vertical,boolean ground,boolean sprint,boolean duck){
            lastStride=stride; lastRun=run; lastCrouch=crouch; lastAir=air;
            lastLateral=lateral; lastLand=land; lastUp=up;
            stride=mix(stride,ground?clamp(speed*4.5f):0,.39f);
            run=mix(run,sprint&&!duck?clamp(speed*5):0,.34f);
            lateral=mix(lateral, Math.max(-1,Math.min(1,side*5)),.34f);
            crouch=mix(crouch,duck?1:0,.44f);
            air=mix(air,ground?0:1,ground?.47f:.36f);
            up=mix(up,ground?0:Math.min(1,Math.max(-1,vertical*3.1f)),.47f);
            land=ground?Math.max(.66f*land,clamp((fall-.06f)*2.65f)):0;
            fall=ground?0:Math.max(fall,-vertical);
        }
    }
    public static final class Throw {
        public float reach,coil,whip,follow,reset,weight,x,y,z,pitch,yaw,roll;
        public void sample(float ticks,int kind){
            float d=ThrowQueue.WINDUP;
            reach=arc(ticks,0,1.9f,2.4f,4.4f);
            coil=arc(ticks,1.85f,4.9f,5.25f,d);
            whip=arc(ticks,4.95f,d,d+.2f,d+3);
            follow=arc(ticks,d-.45f,d+2.55f,d+2.9f,d+8.9f);
            reset=arc(ticks,d+3,d+5.9f,d+6.05f,d+9);
            weight=kind==2||kind==4?1.12f:kind==1||kind==3?.88f:kind==6?1.18f:1;
            x=.354f-.17f*reach+.119f*coil-.194f*whip-.25f*follow+.016f*reset;
            y=-.264f+.132f*reach+.224f*coil+.34f*whip-.067f*follow-.11f*reset;
            z=-.639f+.06f*reach+.127f*coil-.37f*whip-.18f*follow+.045f*reset;
            pitch=9*reach+weight*48*coil-32*whip-48*follow+5*reset;
            yaw=-16*reach+18*coil-12*whip-18*follow;
            roll=-7+21*reach+weight*32*coil-17*whip-27*follow+7*reset;
        }
    }
    // Output order is dominant arm, support arm, body and both legs.
    public float dx,dy,dz,sx,sy,sz,bend,turn,tilt,rl,ll,rSide,lSide,heave;
    public final Throw toss=new Throw();
    public void solve(State s,float f,float phase,float time,float pitch,float side,int gun,float ads,int action,float t,float ticks,int kind){
        float speed=mix(s.lastStride,s.stride,f), run=mix(s.lastRun,s.run,f),duck=mix(s.lastCrouch,s.crouch,f);
        float air=mix(s.lastAir,s.air,f),lat=mix(s.lastLateral,s.lateral,f),land=mix(s.lastLand,s.land,f);
        float step=cos(phase)*speed, pulse=sin(phase*2)*speed;
        float breath=sin(time*.115f)*.017f, sway=sin(phase)*.046f*speed;
        float look=Math.min(1.34f,Math.max(-1.34f,pitch));
        bend=.066f*speed+.165f*run+.17f*land+.072f*air+breath;
        turn=-.12f*step-.11f*lat;
        tilt=.092f*lat+sway*.68f;
        heave=.42f*speed*(1-cos(2*phase))+.86f*land;
        rl=-step*(.13f+.17f*run)+air*(-.49f+.14f*step)-.18f*land-.09f*duck;
        ll=step*(.13f+.17f*run)+air*.38f+.11f*land+.065f*duck;
        rSide=.07f*lat+.078f*air+.04f*land;
        lSide=.07f*lat-.077f*air-.04f*land;
        dx=side*step*(.17f+.22f*run)-.15f*air-.064f*land;
        sx=-side*step*(.17f+.22f*run)-.20f*air-.054f*land;
        dy=sy=0;dz=side*(.06f*run+.22f*air);sz=-dz;
        if(ticks>=0){
            toss.sample(ticks,kind);
            float a=toss.reach,b=toss.coil,c=toss.whip,h=toss.follow,r=toss.reset;
            dx=-.88f+.46f*look-.08f*step-.47f*a-2.90f*b-1.10f*c+.13f*h+.21f*r;
            dy=side*(-.15f-.42f*a+.25f*b-.15f*c-.47f*h);
            dz=side*(.045f+.14f*a+.38f*b-.08f*c-.14f*h+.075f*r);
            sx=-.24f+.16f*step-.98f*a-1.06f*b-.28f*c+.57f*h;
            sy=side*(.08f+.73f*a+.06f*b-.14f*h);
            sz=-side*(.105f+.2f*a+.26f*b+.31f*h);
            turn+=side*(.09f*a+.58f*b-.17f*c-.52f*h);
            bend+=-.174f*b+.111f*c+.248f*h-.01f*r;
            tilt+=side*(.124f*b-.123f*h);
            rl+=side*(.14f*b-.19f*h);ll-=side*(.14f*b-.19f*h);
            return;
        }
        if(gun<0)return;
        float mass=mass(gun), pistol=gun==0?1:0,heavy=gun==6?1:0;
        float load=(action==3||action==4)?arc(t,0,.165f,.81f,1):0;
        float inspect=action==8?arc(t,0,.21f,.78f,1):0;
        float work=Math.max(load,inspect),draw=action==1?1-ease(t,0,.79f):0;
        float carry=run*(1-work)*(1-ads);
        float u=action==14?clamp(t*2.35f):t;
        float kick=action==2||action==14?mass*(arc(u,0,.17f,.17f,.82f)-.15f*arc(u,.43f,.75f,.75f,1)):0;
        float cycle=action==14?arc(t,.2f,.47f,.58f,.91f):0;
        float rack=action==7?arc(t,.19f,.52f,.59f,.86f):0;
        float cut=action==5?arc(t,.12f,.33f,.39f,.91f):0;
        float jam=action==6?arc(t,0,.2f,.68f,1):0;
        float click=action==11?arc(t,0,.33f,.33f,1):0;
        float easeOff=1-.82f*ads;
        float base=-1.34f-.19f*ads+look*(.72f+.24f*ads)+breath*easeOff;
        float exchange=arc(t,.18f,.39f,.49f,.69f)*load;
        float seat=arc(t,.635f,.705f,.705f,.79f)*load;
        float chamber=arc(t,.7f,.79f,.84f,.92f)*load;
        float feed=0;
        if(gun==1&&load>0){float a=clamp((t-.12f)/.62f)*(action==4?4:3);feed=arc(a-(float)Math.floor(a),0,.41f,.59f,1);}
        float high=gun==4||gun==6?1:0;
        dx=base+.67f*carry+.05f*heavy-.22f*kick+.64f*draw-.028f*load-.125f*inspect-.27f*cut+.057f*jam+.041f*click;
        dy=side*(-.14f-.045f*ads-.53f*carry-.175f*work-.23f*cut+.043f*kick);
        dz=side*(.046f+.16f*carry+load*(.23f-high*.43f)+.23f*inspect-.06f*cycle+.11f*click);
        sx=base+.07f+.12f*pistol+.59f*carry-.16f*kick+.85f*draw+.24f*load+.61f*exchange*(1-2*high)
            -.12f*seat+.21f*cycle+.23f*feed-.29f*rack-.17f*chamber-.16f*cut;
        sy=side*(.76f+.16f*pistol-.27f*carry+.13f*work-.21f*exchange+.13f*cycle+.18f*rack+.12f*chamber);
        sz=-side*(.062f+.16f*carry+.24f*exchange+.14f*draw+.16f*rack);
        bend+=.03f*mass+.08f*ads-.11f*kick+.085f*work+.107f*cut;
        turn=turn*.47f+side*(.176f-.076f*ads+.185f*load+.17f*inspect-.216f*cut+.053f*kick-.25f*carry);
        tilt+=side*(.05f*work+.024f*kick);
        dx+=pulse*.039f*easeOff;sx+=pulse*.043f*easeOff;
    }
    public static float mass(int gun){
        switch(gun){case 0:return .78f;case 1:return 1.33f;case 3:return .92f;case 4:return .69f;
            case 5:return 1.42f;case 6:return 1.18f;case 7:return .96f;case 8:return 1.24f;default:return 1;}
    }
}
