package com.theunseen.client.model;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import com.theunseen.entity.OtherYouEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import java.util.*;
/** All pivots in model pixels, local XYZ Euler angles in radians. The outside
 * of the face and the two arm segments follow the current player's skin. */
public class OtherYouModel extends EntityModel {
 public final ArrayList<Joint> bones=new ArrayList<>();
 public final class Joint{
  public final String name;
  public final Joint parent;
  public final ArrayList<Joint> children=new ArrayList<>();
  public final ModelRenderer pivot,skin,flesh;
  public final float x,y,z;
  public float a,b,c,dx,dy,dz,scale=1;
  boolean hasSkin,hasFlesh;
  Joint(String n,Joint p,float X,float Y,float Z){
   name=n;parent=p;x=X;y=Y;z=Z;
   pivot=new ModelRenderer(OtherYouModel.this,0,0);
   skin=new ModelRenderer(OtherYouModel.this,0,0);
   flesh=new ModelRenderer(OtherYouModel.this,0,0);
   bones.add(this);if(p!=null)p.children.add(this);
  }
  Joint cover(int u,int v,float x,float y,float z,float w,float h,float d,float inflate){
   skin.func_78784_a(u,v).func_228301_a_(x,y,z,w,h,d,inflate);hasSkin=true;return this;
  }
  Joint box(int mat,float x,float y,float z,float w,float h,float d){
   flesh.func_78784_a((mat%2)*32,mat/2*16).func_228301_a_(x,y,z,w,h,d,0);hasFlesh=true;return this;
  }
  void set(float rx,float ry,float rz){a=rx;b=ry;c=rz;}
  void reset(){set(0,0,0);dx=dy=dz=0;scale=1;}
  void paint(MatrixStack stack,IVertexBuilder v,int light,int overlay,boolean mutation,float r,float g,float b,float alpha){
   if(scale<.002f)return;
   stack.func_227860_a_();
   try{
    pivot.func_78793_a(x+dx,y+dy,z+dz);
    pivot.field_78795_f=a;pivot.field_78796_g=this.b;pivot.field_78808_h=c;
    pivot.func_228307_a_(stack);
    if(scale!=1)stack.func_227862_a_(scale,scale,scale);
    if(mutation?hasFlesh:hasSkin)(mutation?flesh:skin).func_228309_a_(stack,v,light,overlay,r,g,b,alpha);
    for(int k=0;k<children.size();k++)children.get(k).paint(stack,v,light,overlay,mutation,r,g,b,alpha);
   }finally{stack.func_227865_b_();}
  }
 }
 public final Joint root,hips,waist,chest,neck,head,jaw,throat,teeth,lower,eyes,spine;
 final Side[] sides=new Side[2];
 final class Side{
  final int s;
  final Joint leg,knee,arm,elbow,wrist,fan,scapula,blade,tip,cheek,fang,ribs;
  Side(int s){
   this.s=s;String tag=s<0?".R":".L";
   leg=new Joint("Thigh"+tag,root,s*2,0,0).cover(s<0?0:16,s<0?16:48,-2,0,-2,4,6,4,0);
   knee=new Joint("Shin"+tag,leg,0,6,0).cover(s<0?0:16,s<0?22:54,-2,0,-2,4,6,4,0);
   arm=new Joint("Shoulder"+tag,chest,s*5.96f,-2,0).cover(s<0?40:32,s<0?16:48,-2,-2,-2,4,6,4,0);
   elbow=new Joint("Forearm"+tag,arm,0,4,0).cover(s<0?40:32,s<0?22:54,-2,0,-2,4,6,4,.015f);
   wrist=new Joint("Wrist"+tag,elbow,0,5.5f,0).box(0,-2.14f,-1,-2.05f,4.28f,2,4.1f);
   wrist.box(3,-1.7f,-.5f,-2.2f,3.4f,.55f,.5f);
   fan=new Joint("Talons"+tag,wrist,0,.7f,0);
   for(int i=-1;i<=1;i++){
    float len=i==0?4.7f:i==s?3.2f:3.85f;
    Joint digit=new Joint("Digit"+i+tag,fan,i*1.35f,0,-.8f);
    digit.box(2,-.55f,-.18f,-.58f,1.1f,len,1.16f).box(4,-.33f,len-.3f,-1,.66f,1.42f,.8f);
   }
   fan.box(1,s*1.9f-.5f,-.4f,.44f,1,2.4f,1.4f);
   cheek=new Joint("Mandible"+tag,head,s*3.46f,-2.8f,-1.42f);
   cheek.box(1,-.66f,-.55f,-.7f,1.32f,3.7f,1.4f).box(2,-.5f,.2f,-1,1,2,.52f);
   fang=new Joint("Mandible_tip"+tag,cheek,0,2.95f,0);
   fang.box(4,-.45f,0,-.42f,.9f,2.23f,.84f).box(2,-.24f,2,-.42f,.48f,1.05f,.52f);
   ribs=new Joint("Ribs"+tag,chest,s*3.8f,-3.3f,.6f);
   for(int i=0;i<3;i++){
    ribs.box(1,s*.6f-1,1.52f*i,-1.6f,2,.74f,2.4f);
    ribs.box(2,s*.98f-.46f,1.52f*i,-2.5f,.92f,.63f,1.6f);
   }
   scapula=new Joint("Scapula"+tag,chest,s*2.7f,-2,1.55f);
   scapula.box(0,-1.27f,-.8f,-1.17f,2.54f,8.85f,2.34f)
    .box(1,-.76f,1,-1.46f,1.52f,6,.55f).box(3,-.24f,1.3f,-1.58f,.48f,5.3f,.26f);
   for(int i=0;i<3;i++)scapula.box(2,-1.55f,i*2.45f,-1.3f,3.1f,.77f,2.6f);
   blade=new Joint("Sickle"+tag,scapula,0,8,0);
   blade.box(1,-1.35f,-1.14f,-1.35f,2.7f,2.7f,2.7f).box(2,-.83f,1,-1,1.66f,6,2)
    .box(0,-.48f,1.2f,-1.1f,.96f,5,.3f).box(4,-.6f,6,-.65f,1.2f,2,1.3f);
   tip=new Joint("Hook"+tag,blade,0,7.7f,0);
   tip.box(4,-.48f,-.4f,-.63f,.96f,3.5f,1.26f).box(2,-.3f,3,-.85f,.6f,1.75f,.8f);
  }
 }
 public OtherYouModel(){
  field_78090_t=64;field_78089_u=64;
  root=new Joint("Root",null,0,12,0);
  hips=new Joint("Pelvis",root,0,0,0).cover(16,24,-4,-4,-2,8,4,4,0);
  waist=new Joint("Lumbar",hips,0,-4,0).cover(16,20,-4,-4,-2,8,4,4,.023f);
  chest=new Joint("Thorax",waist,0,-4,0).cover(16,16,-4,-4,-2,8,4,4,.025f);
  neck=new Joint("Neck",chest,0,-4,0);
  head=new Joint("Mask",neck,0,0,0).cover(0,0,-4,-8,-4,8,6,8,0).cover(32,0,-4,-8,-4,8,6,8,.35f);
  jaw=new Joint("Jaw",head,0,-2,2).cover(0,6,-4,0,-6,8,2,8,0).cover(32,6,-4,0,-6,8,2,8,.35f);
  throat=new Joint("Gullet",head,0,-2.05f,1);
  throat.box(0,-3.63f,0,-4.47f,7.26f,3.8f,5.8f).box(1,-2.7f,.23f,-4.65f,5.4f,2.7f,.45f);
  throat.box(3,-1.3f,1.26f,-4.96f,2.6f,.37f,.4f);
  teeth=new Joint("Upper_fangs",head,0,-2.2f,-3.96f);
  lower=new Joint("Lower_fangs",jaw,0,.1f,-5.7f);
  for(int j=-3;j<=3;j++){
   float h=Math.abs(j)==2?1.87f:1.04f;
   teeth.box(4,j*.95f-.35f,0,-.27f,.7f,h,.6f);
   lower.box(2,j*.95f-.29f,-h*.67f,-.23f,.58f,h*.8f,.58f);
  }
  eyes=new Joint("Eyes",head,0,-3.9f,-4.36f);
  for(int s:new int[]{-1,1}){
   eyes.box(0,s*1.9f-1.6f,-.81f,-.19f,3.2f,1.54f,.38f);
   eyes.box(3,s*1.9f-1.14f,-.25f,-.28f,2.28f,.48f,.2f).box(5,s*1.9f-.21f,-.44f,-.35f,.42f,.87f,.21f);
  }
  spine=new Joint("Dorsal",chest,0,-3,1.74f);
  for(int i=0;i<6;i++)spine.box(i%2==0?2:0,-1,i*1.42f-.5f,0,2,1.14f,3.65f-i*.39f);
  sides[0]=new Side(-1);sides[1]=new Side(1);
 }
 static float sin(double x){return (float)Math.sin(x);}
 static float ease(float x,float low,float high){float u=Math.max(0,Math.min(1,(x-low)/(high-low)));return u*u*(3-2*u);}
 static float arc(float x,float a,float b,float c,float d){return ease(x,a,b)*(1-ease(x,c,d));}
 public void setupAnim(OtherYouEntity e,float phase,float speed,float age,float yaw,float pitch){
  animate(e.animTransformBlend,phase,speed,age,yaw,pitch,e.getSpecialFlag(),e.getActionTicks());
 }
 public void animate(float progress,float phase,float speed,float age,float yaw,float pitch,int style,float left){
  for(int i=0;i<bones.size();i++)bones.get(i).reset();
  float crack=ease(progress,.105f,.54f),beast=ease(progress,.54f,.95f);
  float mask=ease(progress,.19f,.44f),reveal=ease(progress,.46f,.78f);
  int delay=style==2?9:style==3?12:7;
  float t=style<1||style>3||left<=0?0:Math.max(0,1-left/(delay+10f));
  float contact=delay/(delay+10f);
  float lift=arc(t,0,contact*.58f,contact*.7f,contact);
  float hit=arc(t,contact*.65f,contact,contact+.06f,.94f);
  float bite=style==2?hit:0,claw=style==1?hit:0,hook=style==3?hit:0;
  float breath=sin(age*.158f),walk=sin(phase*.6662f)*Math.min(1,speed),lean=(float)Math.tanh(yaw*.019f);
  float flex=.2f*crack+.32f*beast+hit*.34f-lift*.21f+.026f*breath;
  root.dy=-.11f*breath-.43f*Math.abs(walk);root.dz=-hit*.95f;
  hips.set(flex*.29f,.08f*walk,0);
  waist.set(flex*.41f,.14f*lean-.12f*walk+.26f*claw,beast*.09f*breath);
  chest.set(flex*.3f,.1f*lean+.32f*claw-(style==1?.48f:0)*lift,-.06f*walk-.09f*claw);
  neck.set(-flex*.66f,0,0);
  head.set(pitch*.01745f-flex*.34f-.14f*crack-.36f*bite+.16f*lift,yaw*.01745f*.78f,.36f*(crack-beast)+.087f*crack*sin(age*.31f));
  float gape=crack*(.24f+.053f*breath)+beast*.34f+lift*(style==2?.68f:.28f)-bite*.33f;
  head.dz=-2.7f*bite;head.dy=.65f*bite;jaw.a=gape; jaw.dy=.18f*crack;
  throat.scale=ease(gape,.08f,.63f);teeth.scale=mask;eyes.scale=mask;
  spine.scale=reveal;spine.a=.24f*beast;
  for(int k=0;k<2;k++){
   Side z=sides[k];int s=z.s;
   float gait=walk*s;
   z.leg.c=-s*.12f*beast;z.leg.a=.89f*gait-.12f*beast;z.knee.a=.21f*beast+Math.max(0,-gait)*.44f;
   z.arm.a=-.86f*gait-.29f*crack-.2f*beast-lift*.44f-.99f*hook-.36f*bite;
   z.arm.c=-s*(.047f+.18f*crack+.17f*beast+.05f*breath+.43f*lift);
   z.elbow.a=-.09f-.24f*crack-.29f*lift+.12f*gait;
   if(style==1&&s==-1){z.arm.a-=1.89f*claw;z.arm.b=.76f*lift-.11f*claw;z.arm.c+=.64f*lift;z.elbow.a-=.24f*claw;z.elbow.b=-.87f*claw;}
   z.wrist.scale=ease(progress,.28f,.57f);z.fan.scale=ease(progress,.4f,.66f);z.fan.a=-.26f+.08f*breath-.45f*hit+.59f*claw;
   z.cheek.scale=reveal;z.cheek.set(-.56f-.32f*bite,.08f*s,-s*(.56f+.26f*lift+.12f*breath));z.fang.set(-.68f,0,s*.92f);
   z.ribs.scale=reveal;z.ribs.c=-s*(.21f+.07f*breath);
   z.scapula.scale=ease(progress,.54f+(s>0?.06f:0),.96f);
   z.scapula.set(.17f-.21f*hook,0,-s*(2.76f-.62f*beast+.08f*breath+.4f*lift+.11f*hook));
   z.blade.set(-.22f-1.91f*hook,-s*.39f*hook,s*(1.9f-.35f*beast-.25f*hook-.41f*lift));
   z.tip.set(-.47f-.26f*hit+.51f*hook,0,s*(1.18f+.13f*breath-.38f*hook));
  }
  lower.scale=mask;
 }
 public void func_225597_a_(Entity e,float a,float b,float c,float d,float f){setupAnim((OtherYouEntity)e,a,b,c,d,f);}
 public void func_225598_a_(MatrixStack stack,IVertexBuilder v,int l,int overlay,float r,float g,float b,float alpha){root.paint(stack,v,l,overlay,false,r,g,b,alpha);}
 public void mutations(MatrixStack stack,IVertexBuilder v,int light,int overlay){root.paint(stack,v,light,overlay,true,1,1,1,1);}
}
