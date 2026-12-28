package com.theunseen.client.nightfall.anim;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;
import com.theunseen.motion.MotionPacket;
import com.theunseen.motion.ThrowQueue;
import java.lang.reflect.*;
public class BodyTest {
 public static void main(String[] args)throws Exception{
    float previous=0;
    for(int i=0;i<=2000;i++){
        double d=i*.001;
        float v=com.theunseen.client.nightfall.Flight.visibility(d*d);
        assert v>=previous&&v<=1&&Float.isFinite(v);
        if(d<=.55)assert v==0;
        if(d>=1)assert v==1;
        previous=v;
    }
    System.out.println("PASS camera distance clipping and monotonic transition, 2001 samples");
    BodyMotion r=new BodyMotion();BodyMotion.State s=new BodyMotion.State();int samples=0;
    Field[] fields=BodyMotion.class.getFields();
    for(int k=0;k<7;k++){
        ClientMotion.Track a=new ClientMotion.Track();
        a.receive(new MotionPacket(4,20,7,k*2),10);
        assert a.kind==k && a.clock(10,.0f)==0&&a.clock(17,.85f)<7;
        a.receive(new MotionPacket(4,21,7,k*2),17);
        assert a.clock(17,0)==7 && a.clock(25,.9f)>15 && a.clock(26,0)<0;
        a.receive(new MotionPacket(4,20,7,k*2+1),28);
        a.receive(new MotionPacket(4,22,1,k*2+1),31);
        assert a.clock(31,0)<0;
        for(int side:new int[]{1,-1})for(int step=0;step<=160;step++){
          r.solve(s,.5f,0,0,0,side,-1,0,0,0,step*.1f,k);
          if(step==49)assert r.dx<-3.5;
          if(step==70)assert Math.abs(r.dx+1.98f)<.03f;
          for(Field field:fields)if(field.getType()==float.class)assert Float.isFinite(field.getFloat(r));
          samples++;
        }
    }
    System.out.println("PASS 7 grenades both sides, release and cancel, "+samples+" samples");
    int n=0;
    for(int gun=-1;gun<9;gun++)for(int action=0;action<=14;action++)for(int side:new int[]{1,-1}){
     for(int i=0;i<240;i++){
        float c=i/239f; s.tick(i<150?.25f:0,.085f,i<55?.29f:-.26f,i<48||i>61,i<80,i>168);
        r.solve(s,.5f,i*.26f,i,.37f,side,gun,i>90?.8f:0,action,c,-1,0);
        for(Field field:fields)if(field.getType()==float.class){
            float value=field.getFloat(r);assert Float.isFinite(value)&&Math.abs(value)<5;
        }n++;
     }
    }
    System.out.println("PASS idle and 9 weapons x 15 cue states x 2 sides: "+n+" samples, changing gait, jump, landing and crouch");
 }
}
