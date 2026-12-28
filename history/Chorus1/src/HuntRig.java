package com.theunseen.client.hunt;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import java.util.*;
/** Model-local state. Bind once in the constructor, never retain a world or entity. */
public final class HuntRig {
 private final int kind;
 private final Model model;
 private final Map<String,ModelRenderer> names=new HashMap<>();
 private final ArrayList<Joint> bindings=new ArrayList<>();
 private Joint[] joints;
 private final float[] waves=new float[7];
 private static final float[] sine=new float[7],cosine=new float[7];
 static {for(int i=0;i<7;i++){sine[i]=sin(i*.7);cosine[i]=(float)Math.cos(i*.7);}}
 private static final float[] rates={1.31f,.54f,1.42f,1.12f,.72f,1.38f,.94f,.66f,1.02f,.58f,1,.62f,1.26f,1.12f,.85f,.96f,.63f,.71f};
 private static final class Joint{
  final ModelRenderer bone;final float x,y,z,a,b,c;final int role,side,index;final boolean show;
  Joint(ModelRenderer p,int role,int side,int n){
   bone=p;x=p.field_78800_c;y=p.field_78797_d;z=p.field_78798_e;
   a=p.field_78795_f;b=p.field_78796_g;c=p.field_78808_h;show=p.field_78806_j;
   this.role=role;this.side=side;index=n;
  }
  void reset(){ModelRenderer p=bone;p.field_78800_c=x;p.field_78797_d=y;p.field_78798_e=z;
   p.field_78795_f=a;p.field_78796_g=b;p.field_78808_h=c;p.field_78806_j=show;}
 }
 public HuntRig(int id, Model owner){kind=id;model=owner;}
 public void bind(String name,ModelRenderer p){
  if(p==null||names.put(name,p)!=null)return;
  String k=name.toLowerCase(Locale.ROOT);
  int s=k.contains("right")||k.endsWith("r")||k.matches("(leg|arm|root|branch|limb)r.*")?-1:1;
  int i=k.contains("limb")?k.contains("2")?1:k.contains("3")?2:0:k.startsWith("mid")?1:k.startsWith("back")?2:0;
  int role=0;
  if(k.equals("pelvis")||k.equals("corepelvis")||k.equals("trunkbase"))role=1;
  else if(k.matches("head|skull|headl|headr|crown")&&!(kind==1&&k.equals("crown")))role=2;
  else if(k.matches("leg[lr]upper|thigh.*|root[lr]upper|leftleg|rightleg"))role=3;
  else if(k.matches("leg[lr]fore|shin.*|root[lr]fore"))role=4;
  else if(k.matches("leg[lr]hand|foot.*|root[lr]hand"))role=5;
  else if(k.matches("arm[lr]upper|upperarm.*|branch[lr]upper|leftarm|rightarm|lowerarm(left|right)"))role=6;
  else if(k.matches("arm[lr]fore|forearm.*|branch[lr]fore|upperforearm.*|lowerforearm.*"))role=7;
  else if(k.matches("torso|chest|upperchest|torsoa|torsoCore|coretorso|trunkmid|midspine|thorax|torsocore|body"))role=8;
  else if(k.matches("jaw|lowerjaw|outerjaw|horrorjaw"))role=9;
  else if(k.matches("limb.*upper|frontarm.|midupper.|backupper."))role=10;
  else if(k.matches("limb.*fore|frontfore.|midlower.|backlower."))role=11;
  else if(k.matches("gownlower|veil.|tailseg.|haloring"))role=12;
  bindings.add(new Joint(p,role,s,i));
 }
 // All auxiliary boxes sample dedicated strips below existing islands.
 private ModelRenderer piece(ModelRenderer p,float x,float y,float z,float w,float h,float d,float a,float b,float c,int skin,int s){
  if(p==null)throw new IllegalArgumentException("Unbound parent in rig "+kind);
  int row=kind==10?12:model.field_78089_u-12;
  ModelRenderer q=new ModelRenderer(model,skin*21,row);
  q.func_78793_a(x,y,z);q.func_228301_a_(-w*.5f,0,-d*.5f,w,h,d,0);
  q.field_78795_f=a;q.field_78796_g=b;q.field_78808_h=c;p.func_78792_a(q);
  bindings.add(new Joint(q,13+skin,s,bindings.size()%7));return q;
 }
 private ModelRenderer part(String n){return names.get(n);}
 public void finish(){
  for(int s=-1;s<=1;s+=2){
   ModelRenderer q;
   switch(kind){
    case 0: // hooked palps and folded flank fins
     q=piece(part("head"),s*2.7f,0,-5,1.4f,4,1.6f,-.8f,0,-s*.55f,1,s);
     piece(q,0,3.8f,0,.8f,2.4f,1,-1.23f,0,s*.65f,0,s);
     for(int j=0;j<3;j++)piece(part("thorax"),s*4,-1,-2-j*2,1.2f,4-j*.6f,2,.62f,0,-s*1.94f,2,s);
     break;
    case 1: // unequal stone pauldrons
     for(int j=0;j<(s>0?4:2);j++){
      q=piece(part("chest"),s*(10+j*1.65f),-26+j*2,0,5,8,3,.23f,0,-s*(2.9f-j*.21f),2,s);
      piece(q,0,7,0,3,4,2,.25f,0,s*.18f,0,s);
     }
     piece(part("head"),s*6,-4,-6,2,8,2,-.32f,0,-s*.52f,1,s);break;
    case 2:
     q=piece(part("skull"),s*3,-1,-5,1,6,1,-1.09f,0,-s*1.56f,1,s);
     piece(q,0,6,0,.65f,4,.65f,-.5f,0,s*.38f,0,s);
     for(int j=0;j<4;j++)piece(part("thorax"),s*3,-2,-1-j*2,1,4-j*.5f,1.5f,.66f,0,-s*2.45f,0,s);
     break;
    case 3:
     for(int j=0;j<5;j++)piece(part(s<0?"headR":"headL"),s*(1.55f+j*.34f),-7+j*1.35f,-1,1+j*.55f,1,2,0,.28f*j,s*1.38f,3,s);
     break;
    case 4: // high shroud collar and trailing folds
     piece(part("chest"),s*3.6f,-11,0,2,6,3,.48f,0,-s*2.48f,2,s);
     for(int j=0;j<3;j++){
      q=piece(part("shoulderBar"),s*(3+j),0,1.7f,2,8,1,.32f,0,-s*.13f,2,s);
      piece(q,0,7.8f,0,1.6f,7-j*1.5f,1,.16f,0,s*.18f,2,s);
     }break;
    case 5:
     q=piece(part("tornRibcage"),s*3,-6,1,2,6,2,.57f,0,-s*2.15f,1,s);
     piece(q,0,5.6f,0,1,4,1,-.38f,0,-s*.39f,0,s);
     for(int j=0;j<3;j++)piece(part(s<0?"foreArmRight":"foreArmLeft"),s*1.2f,1+2*j,0,1.4f,4-j*.6f,1,.37f,0,-s*2.15f,0,s);
     break;
    case 6:
     for(int j=0;j<4;j++){
      q=piece(part("torso"),s*3.8f,-11+j*2.6f,-1,1.2f,3,1.3f,-.7f,0,-s*1.3f,1,s);
      piece(q,0,3,0,.8f,2.6f,.8f,-.83f,0,s*.96f,0,s);
     }break;
    case 7: // articulated radial crown
     for(int j=0;j<4;j++){
      q=piece(part("openRibcage"),s*7,-18+j*4,2,2.7f,8,2.5f,.24f,0,-s*(2.29f-j*.36f),2,s);
      ModelRenderer t=piece(q,0,7.5f,0,2.1f,7,2,.11f,0,-s*.19f,1,s);
      piece(t,0,6.6f,0,1.2f,6,1,.11f,0,-s*.27f,3,s);
     }break;
    case 8:
     for(int j=0;j<4;j++)piece(part(s<0?"chestDoorRight":"chestDoorLeft"),s*2.8f,-3.1f+j*2.03f,-1.7f,.8f,1.8f,.9f,-.3f,0,s*1.34f,0,s);
     break;
    case 9:
     for(int j=0;j<5;j++)piece(part("coreTorso"),s*(5+j*.75f),-16+j*4,3,1.5f,7-j*.6f,1.4f,.46f,0,-s*(2.46f-j*.5f),3,s);
     break;
    case 10:
     q=piece(part("horrorJaw"),s*3,.6f,-2.5f,1,3,1,-.8f,0,-s*.9f,1,s);
     piece(q,0,2.9f,0,.66f,2,.8f,-1,0,s*.3f,0,s);
     for(int j=0;j<3;j++)piece(part("horrorJaw"),s*(.5f+j),.4f,-3.15f,.63f,1.25f+j*.4f,.55f,3,0,-s*.1f,0,s);
     break;
    case 11:
     q=piece(part("trunkTop"),s*3,-12,1,2.2f,8,2.4f,.16f,0,-s*2.19f,2,s);
     for(int j=0;j<3;j++){
      ModelRenderer twig=piece(q,0,3+j*2,0,1.4f,6+j,1,.15f,0,-s*(.33f+j*.29f),2,s);
      piece(twig,0,4,0,.85f,3,1,-.7f,0,-s*.84f,1,s);
     }break;
    case 12:
     for(int j=0;j<3;j++){
      q=piece(part("torso"),s*3,-12+j*4,1,1,6,1,.65f,0,-s*1.95f,1,s);
      piece(q,0,5.9f,0,.7f,5+j,.7f,-1.5f,0,s*.52f,2,s);
     }break;
    case 13:
     q=piece(part("head"),s*3.8f,-2,-2.6f,1,4,1,-.22f,0,-s*1.97f,1,s);
     piece(q,0,3.7f,0,.9f,3,.8f,.2f,0,s*.86f,0,s);
     for(int j=0;j<3;j++)piece(q,0,1+j,0,.55f,1+j*.52f,.7f,.1f,0,s*1.38f,0,s);
     break;
    case 14:
     for(int j=0;j<3;j++){
      q=piece(part("torso"),s*4,-15+j*4,1,1,5,1,.17f,0,-s*(2.47f-j*.66f),1,s);
      ModelRenderer tip=piece(q,0,5,0,2.5f,2.5f,2.5f,-.23f,0,s*(2.47f-j*.66f),0,s);
      piece(tip,0,.55f,-1.3f,1.45f,1.4f,.4f,0,0,0,3,s);
     }break;
    case 15:
     q=piece(part("upperChest"),s*3,-7,1,1.5f,6,1.7f,.22f,0,-s*2.16f,2,s);
     for(int j=0;j<3;j++)piece(q,0,1.6f+j*1.7f,0,1,4+j,1,.21f,0,-s*.64f,0,s);
     piece(part("skull"),s*2.4f,-3,2.4f,1,6,1,.38f,0,-s*.18f,2,s);break;
    case 16:
     for(int j=0;j<5;j++)piece(part("skull"),s*2.6f,-8+j*1.56f,.6f,1,6-j*.66f,1,.17f,0,-s*(2.51f-.43f*j),2,s);
     break;
    case 17:
     for(int j=0;j<3;j++){
      q=piece(part("head"),s*(2.45f+j*.53f),-7,1+j*.77f,2,9,1,.24f,0,-s*.23f,2,s);
      ModelRenderer fold=piece(q,0,8.8f,0,1.85f,8,1,.12f,0,s*.18f,2,s);
      piece(fold,0,7.8f,0,1.55f,8-j*2,1,-.12f,0,-s*.08f,2,s);
     }break;
   }
  }
  anatomy(-1);anatomy(1);links=tendons.toArray(new Tendon[0]);tendons.clear();
  joints=bindings.toArray(new Joint[0]);bindings.clear();
 }
 public void begin(){for(Joint j:joints)j.reset();}
 static float sin(double x){return (float)Math.sin(x);}
 static float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
 static float mix(float x,float y,float t){return x+(y-x)*t;}
 public void animate(float swing,float speed,float age,float yaw,float pitch,float attack,int remaining,int variant,float extra){
  float gait=ease(speed*2.9f),run=ease((speed-.34f)*1.78f),rate=rates[kind];
  float phase=swing*.68f*rate,breath=sin(age*.107f*rate),turn=(float)Math.tanh(yaw*.019f);
  float a=ease(attack),foot=sin(phase),drive=gait*(.48f+.43f*run),shift=foot*gait;
  float impact=sin(a*3.141593f),idle=1-gait;
  boolean drift=kind==9||kind==17||kind==7;
  if(drift)drive*=.33f;
  double angle=age*.125f*rate;
  float sn=sin(angle),cs=(float)Math.cos(angle);
  for(int i=0;i<7;i++)waves[i]=sn*cosine[i]+cs*sine[i];
  float trail=sin(phase-1.42f)*drive,elbow=sin(phase-.73f);
  int timed=wind[kind]>0?remaining:0;
  float raise=timed>6?ease((remaining-6)*.32f)*a:0;
  float strike=timed>0&&remaining<=6?ease(remaining*.32f)*a:0;
  float hitSide=(kind==13||kind==4)?-1:1;
  float tilt=kind==6?.85f:kind==4?.43f:.67f;
  for(Joint j:joints){
   ModelRenderer p=j.bone;int s=j.side;float step=s*foot,curve=step*drive;
   switch(j.role){
    case 1:
     p.field_78800_c+=shift*(kind==1?.96f:.42f);
     p.field_78797_d+=drift?1.06f*breath:(.32f+.4f*run)*gait*(1-2*foot*foot)+idle*breath*.14f;
     p.field_78796_g+=.095f*shift+.09f*turn;p.field_78808_h+=.048f*shift;break;
    case 2:
     p.field_78796_g+=.18f*turn+.082f*idle*sin(age*.054f+kind)+.04f*s;
     p.field_78795_f+=.032f*breath-.05f*shift+.15f*a-.15f*impact+.002f*Math.max(-45,Math.min(45,pitch));
     p.field_78808_h+=kind==3?s*.18f*sin(age*.35f):kind==13?.19f+.08f*breath:kind==12?.12f*sin(age*.57f):.036f*breath;break;
    case 3:p.field_78795_f=mix(p.field_78795_f,j.a+curve,gait*.83f);p.field_78808_h+=s*.055f*gait;break;
    case 4:p.field_78795_f=mix(p.field_78795_f,j.a+.14f+Math.max(0,s*trail)*.92f,.73f*gait);break;
    case 5:p.field_78795_f-=curve*.6f+.13f*drive;p.field_78796_g+=s*.065f*gait;break;
    case 6:
     p.field_78795_f=mix(p.field_78795_f,j.a-.83f*curve,gait*.62f*(1-a));
     p.field_78795_f+=.06f*breath-.23f*impact-.29f*a;
     if(s==hitSide||kind==4){p.field_78795_f+=tilt*raise-.59f*strike;p.field_78808_h+=s*(.5f*raise+.1f*strike);}
     else p.field_78795_f+=.29f*strike-.24f*raise;
     p.field_78808_h+=s*(.035f*breath+.12f*impact+.06f*run);break;
    case 7:if(kind==8)p.field_78797_d=j.y;p.field_78795_f-=drive*(.25f+.21f*s*elbow)+.25f*impact+.045f*breath;break;
    case 8:p.field_78795_f+=.028f*breath+.117f*run-.075f*impact+.117f*a;
     p.field_78795_f+=.29f*strike-.17f*raise;
     p.field_78796_g+=turn*.17f-.126f*shift+.12f*a+hitSide*(.27f*raise-.19f*strike);p.field_78808_h+=.038f*shift+.033f*turn;break;
    case 9:p.field_78795_f+=.064f*(1+breath)+a*.18f;break;
    case 10:case 11:
     float stagger=s*sin(phase+j.index*2.094f),lift=Math.max(0,s*sin(phase+j.index*2.094f-1.57f));
     if(j.role==10){p.field_78795_f+=stagger*drive*.51f-.25f*a;p.field_78808_h+=lift*drive*s*.27f;}
     else p.field_78795_f+=lift*drive*.6f-.26f*impact;break;
    case 12:p.field_78808_h+=.06f*breath+.085f*shift;p.field_78796_g+=.095f*turn;break;
    case 13:case 14:case 15:case 16:
     float ripple=waves[j.index];
     p.field_78795_f+=.048f*ripple+.09f*shift+(j.role==13?.13f:.23f)*a;
     p.field_78808_h+=s*(.045f*ripple+.08f*impact+.062f*run);
     if(kind==3)p.field_78800_c+=.36f*sin(age*.91f+j.index)*s;
     if(kind==14)p.field_78796_g+=.3f*sin(age*.15f+j.index);
     break;
   }
  }
  signature(age,speed,attack,remaining,variant,extra,turn);
 }
 // Each linked segment opens from its folded position in the first two stages.
 private static final class Tendon{
  final ModelRenderer bone;final float x,z,open,curl,reach,lag,side;
  Tendon(ModelRenderer b,int s,float a,float c,float h,float t){bone=b;x=b.field_78795_f;z=b.field_78808_h;side=s;open=a;curl=c;reach=h;lag=t;}
  void pose(float wake,float burst,float prep,float hit,float phase,float bias){
   float t=ease((wake-lag)/(1-lag)),r=sin(phase-lag*4+side*.36f);
   float swing=burst*(.8f+.2f*side*bias);
   bone.field_78795_f=x+t*open+(hit-prep*.42f)*reach+.05f*r;
   bone.field_78808_h=z+side*(curl*(.74f*t+.26f*swing)+.06f*r-.19f*prep+.12f*hit);
  }
 }
 private final List<Tendon> tendons=new ArrayList<>();
 private Tendon[] links;
 private ModelRenderer link(ModelRenderer parent,int s,float x,float y,float z,float w,float h,float d,float a,float roll,int tile,float open,float spread,float stab,float lag){
  ModelRenderer b=piece(parent,s*x,y,z,w,h,d,a,0,s*roll,tile,s);
  tendons.add(new Tendon(b,s,open,spread,stab,lag));return b;
 }
 private void anatomy(int s){
  String l=s>0?"L":"R",side=s>0?"Left":"Right";
  ModelRenderer u,v;
  switch(kind){
   case 0: // scissor mouth
    u=link(part("thorax"),s,3.8f,.3f,-6,2,6,2,-1.7f,-.5f,2,.56f,-.78f,-.58f,0);
    v=link(u,s,0,5.5f,0,1.4f,5,1.4f,-.3f,.4f,1,-.38f,.76f,.6f,.26f);
    link(v,s,0,4.7f,0,.8f,3,1,.6f,.55f,0,.2f,.34f,.39f,.55f);break;
   case 1: // resonating horn tubes on the back, two lengths
    for(int j=0;j<2;j++){
     u=link(part("chest"),s,6+j*5,-22,7,5,7,5,2.38f,-.13f,2,.04f,-.35f,.2f,0);
     v=link(u,s,0,6.8f,0,4,8-j*3,4,.37f,.09f,0,.46f,-.25f,.19f,.17f);
     piece(v,0,7.5f-j*3,0,6,2,6,0,0,0,1,s);
     piece(v,0,9.5f-j*3,0,4,.7f,4,0,0,0,3,s);
    }break;
   case 2: // serrated hooked front feet
    u=link(part("frontHand"+l),s,.8f,.8f,0,1.8f,3.7f,1.5f,-.36f,-.18f,2,-.55f,-.49f,-.48f,0);
    v=link(u,s,0,3.4f,0,1.22f,3.7f,1.35f,-.48f,.3f,0,-.52f,.37f,.9f,.27f);
    for(int j=0;j<3;j++)piece(v,-s*.55f,1+j,0,.55f,1,.5f,-.1f,0,s*1.3f,0,s);break;
   case 3: // broken frame around the split face
    for(int j=0;j<3;j++){
     u=link(part("torsoB"),s,3+j*.58f,-6,2,1.3f,7-j,1.3f,2.9f,-.15f,2,.16f,-.45f-j*.32f,-.85f,j*.14f);
     v=link(u,s,0,7-j,0,1.5f,4,1.3f,.16f,.18f,3,.18f,.64f,.9f,.48f);
     piece(v,0,4.65f,0,1.4f,1.35f,1.35f,0,0,0,3,s);
    }break;
   case 4: // overlapping blank mask plates
    for(int j=0;j<3;j++){
     u=link(part("head"),s,3.8f,-9+j*2.7f,-3.6f,2.15f,3,1,0,-.09f,0,-.3f,-.61f-.19f*j,-.58f,j*.15f);
     link(u,s,0,2.7f,0,1.4f,3.35f,.83f,0,.24f,2,-.1f,.63f,.44f,.53f);
    }break;
   case 5: // cleaver-shaped ulna
    u=link(part("foreArm"+side),s,1.55f,1,.7f,2.9f,7,2.3f,.13f,-.33f,1,.18f,-.38f,-.51f,0);
    v=link(u,s,0,6.6f,0,1.65f,5,1.75f,-.4f,.12f,0,-.38f,.23f,-.34f,.26f);
    link(v,s,0,4.7f,0,1,3,1,-.4f,.25f,0,-.34f,.24f,.43f,.48f);break;
   case 6: // sternum splits into a second mouth
    for(int j=0;j<4;j++){
     u=link(part("torso"),s,3.9f,-10.7f+j*2.5f,-3,1.24f,3.5f,1.25f,-.23f,1.46f,0,-1.05f,-.97f,-.53f,j*.12f);
     link(u,s,0,3.2f,0,.8f,2,.9f,.28f,.4f,1,.23f,.58f,.73f,.55f);
    }break;
   case 7: // forked crown
    for(int j=0;j<3;j++){
     u=link(part("skull"),s,5.8f,-11+j*3,2,3.8f,8,2.8f,2.94f,-.22f,1,-.34f,-.37f-.38f*j,-.78f,j*.11f);
     v=link(u,s,0,7,0,2.5f,7,2.3f,.1f,.1f,0,.39f,.24f,.41f,.28f);
     link(v,s,0,6.7f,0,1.3f,5,1.4f,.15f,.14f,3,.3f,.22f,.13f,.61f);
    }break;
   case 8: // folding inner mandibles 
    u=link(part("mawCore"),s,1.6f,.2f,-1,1.7f,4,1.7f,-.26f,-.26f,1,-.86f,-.68f,-.74f,0);
    v=link(u,s,0,3.5f,0,1.2f,4,1,-.34f,.18f,0,-.45f,.68f,.63f,.3f);
    link(v,s,0,3.7f,0,.7f,2,.65f,.4f,.34f,0,.28f,.45f,.46f,.49f);break;
   case 9: // suspended broken orbit
    for(int j=0;j<3;j++){
     u=link(part("coreTorso"),s,5,-12,4,1.6f,8,1.6f,.12f,-.32f-j*.26f,2,.22f,-.48f-j*.68f,-.54f,j*.1f);
     v=link(u,s,0,9,0,2.4f,6,2.4f,.21f,-.28f,3,-.16f,-.45f,-1.16f,.4f);
     piece(v,0,7.6f,0,2.5f,2.5f,2.5f,.5f,.35f,.6f,0,s);
    }break;
   case 11: // roots trail under the boughs
    for(int j=0;j<3;j++){
     u=link(part("branch"+l+"Hand"),s,j-1,2,-.6f,1.44f,5,1.5f,-.36f,-.08f,2,-.62f,-.35f*j,-.77f,j*.1f);
     v=link(u,s,0,4.7f,0,1,4+j,1,.26f,.11f,2,-.63f,.21f,.62f,.35f);
     link(v,s,0,3.8f+j,0,.7f,3,.7f,.28f,.2f,1,.39f,.21f,.43f,.62f);
    }break;
   case 12: // extra pair of elbows near the collar
    u=link(part("torso"),s,2.9f,-11,1.8f,1.7f,8,1.8f,.34f,-.18f,2,.25f,-1.92f,-1.21f,0);
    v=link(u,s,0,7.7f,0,1.25f,9,1.3f,-.58f,.22f,1,-.68f,1.26f,.21f,.31f);
    for(int j=-1;j<2;j++)link(v,s,j*.6f,8.5f,0,.58f,3.6f-j*.5f,.58f,-.45f,.13f*j,0,-.37f,j*.25f,.38f,.45f);break;
   case 13: // vertical corners of a hinged grin
    u=link(part("head"),s,4.1f,-3,-3.35f,1.4f,4,1,-.15f,-.41f,1,-.44f,-.79f,-.43f,0);
    v=link(u,s,0,3.6f,0,.95f,4,1,-.19f,1,0,-.24f,.46f,.39f,.36f);
    for(int j=0;j<3;j++)piece(v,0,.55f+j*1.16f,-.26f,.63f,1.66f,.66f,-.36f,0,s*1.46f,0,s);break;
   case 14: // swivelling ocular fans
    for(int j=0;j<3;j++){
     u=link(part("head"),s,4.1f,-8+j*2.6f,.2f,1,4.8f,1,.21f,-.46f,1,-.27f,-1.94f+j*.52f,-.88f,.12f*j);
     v=link(u,s,0,4.4f,0,2.65f,2.7f,2.6f,-.21f,.46f,0,.27f,1.94f-j*.52f,.88f,.4f);
     piece(v,0,.39f,-1.27f,1.9f,1.9f,.39f,0,0,0,3,s);piece(v,0,.56f,-1.5f,.55f,1.56f,.2f,0,0,0,2,s);
    }break;
   case 15: // second set of collar blades
    for(int j=0;j<2;j++){
     u=link(part("upperChest"),s,3,-6+j*2,1.7f,2.5f,7,2.2f,2.39f,-.37f,2,.43f,-.65f-j*.74f,-.46f,j*.19f);
     v=link(u,s,0,6,0,1.5f,7,1.4f,.25f,-.21f,0,.39f,-.35f,-.6f,.32f);
     link(v,s,0,6.6f,0,.84f,4,.9f,.32f,.11f,0,.29f,.19f,.68f,.52f);
    }break;
   case 16: // folding blinders
    for(int j=0;j<3;j++){
     u=link(part("skull"),s,2.75f,-9+j*2.7f,-2.36f,1.75f,4,.9f,.07f,.17f,2,-.28f,-2.22f+j*.51f,-.7f,.1f*j);
     v=link(u,s,0,3.7f,0,1.14f,3,.85f,.1f,.27f,0,.33f,.49f,.43f,.39f);
     piece(v,0,2.2f,-.52f,.79f,.77f,.3f,0,0,0,3,s);
    }break;
   case 17: // two long sleeves ending in reaching fingers
    u=link(part("torso"),s,3.3f,-11,2,3,8,2,.14f,-.18f,2,.37f,-1.45f,-1.24f,0);
    v=link(u,s,0,7.8f,0,2.5f,8,1.85f,.14f,.1f,2,-.31f,.86f,-.92f,.27f);
    for(int j=-1;j<2;j++)link(v,s,.75f*j,7.6f,0,.75f,5-j*.6f,.83f,-.09f,.08f*j,0,-.32f,.22f*j,.45f,.52f);break;
  }
 }
 private static final int[] wind={8,0,0,7,10,0,8,0,0,12,0,10,7,5,8,0,0,9};
 private static final float[] weight={.4f,1,.6f,.63f,.85f,1,.89f,1,.77f,.87f,1,1,.55f,.5f,.69f,1,.33f,.92f};
 private void accent(String name,float a,float b,float c){
  ModelRenderer p=part(name);if(p==null)return;
  p.field_78795_f+=a;p.field_78796_g+=b;p.field_78808_h+=c;
 }
 private void signature(float age,float speed,float attack,int left,int variant,float extra,float turn){
  boolean snap=kind==2||kind==5||kind==8||kind==15;
  float hit=0,prep=0,phase=age*.108f*rates[kind];
  if(snap){
   int len=kind==5?10:kind==15?12:14;
   hit=ease(left/(float)(len-2));prep=ease(attack)*(1-hit)*.42f;
  }else if(kind==1){
   float beat=age%120;
   variant=1+((int)(age/120)%3);
   prep=ease(beat/16)*(1-ease((beat-16)/8))*extra;
   hit=ease((beat-16)/8)*(1-ease((beat-36)/22))*extra;
  }else if(kind==16){
   variant=left<15?1:left<22?2:3;
   prep=ease(left/17f);hit=ease(attack)*(.6f+.4f*sin(phase*1.52f));
  }else if(kind==7){
   variant=variant>0?1+(variant-1)%3:1;
   prep=extra*ease((left-2)/8f);hit=Math.max(ease(attack),extra*(1-ease((left-1)/8f)));
  }else if(left>0){
   float t=1-(left-6f)/wind[kind];prep=ease(t*2)*(1-ease((t-.58f)/.42f));
   hit=ease((t-.57f)/.43f)*ease(left/5f);
  }
  float burst=Math.min(1,prep+hit),w=weight[kind],bias=variant==2?-1:variant==3?0:1;
  float wake=Math.max(ease((age-5)/40f),Math.max(speed,burst));
  if(kind==8)wake=Math.max(extra,burst);
  float uncoil=ease((wake-.28f)*1.5f);
  for(Tendon t:links)t.pose(wake,burst,prep,hit,phase,bias);
  for(Joint j:joints){
   ModelRenderer b=j.bone;int s=j.side;
   switch(j.role){
    case 1:b.field_78798_e-=w*(variant==3?2.45f:1.55f)*hit;b.field_78797_d+=w*(prep*.7f-hit*.36f);break;
    case 2:b.field_78808_h+=.34f*(1-uncoil)*s+.15f*prep*bias;
     b.field_78795_f+=.15f*(1-wake)-.17f*hit;break;
    case 6:case 7:
     float lead=bias==0||bias==s?1:.32f;
     if(j.role==6){
      float aim=-1.85f-w*.36f;
      if(kind==1)aim=-1.23f;
      if(kind==7)aim=variant==1?-2.8f:-1.84f;
      if(kind==16)aim=-2.69f;
      if(kind==17)aim=-2.15f;
      b.field_78795_f=mix(b.field_78795_f,aim,hit*lead);
      b.field_78808_h+=s*(-.68f*prep*lead-.12f*uncoil+.18f*hit*lead);
      b.field_78796_g+=s*(variant==2?.59f:.29f)*hit*lead;
     }else b.field_78795_f-=lead*(prep*.64f+.12f*hit);
     break;
    case 8:b.field_78796_g+=bias*w*(.26f*prep-.25f*hit);
     b.field_78795_f+=w*(.18f*(1-uncoil)-.15f*prep+(variant==3?.22f:.11f)*hit);break;
    case 9:b.field_78795_f+=.16f*uncoil+.37f*prep+(variant==2?.08f:.31f)*hit;break;
    case 10:if(j.index==0){b.field_78808_h-=s*.53f*prep;b.field_78795_f-=hit*.56f*(s==bias||bias==0?1:.22f);}break;
    case 11:if(j.index==0)b.field_78795_f+=.28f*hit-.49f*prep;break;
   }
  }
  float curl=w*(prep+hit*.33f),snapBack=w*hit;
  switch(kind){
   case 0:accent("abdomen",-.58f*prep,.37f*hit*bias,0);accent("neck",-.24f*hit,0,.28f*bias*burst);break;
   case 1:accent("waist",-.21f*prep+.31f*hit,.39f*bias*hit,0);accent("crown",-.24f*hit,0,0);break;
   case 2:accent("mandibleLeft",0,-.52f*burst,.23f*hit);accent("mandibleRight",0,.52f*burst,-.23f*hit);accent("abdomen",-.48f*hit,0,0);break;
   case 3:part("headL").field_78800_c+=2.3f*burst;part("headR").field_78800_c-=2.3f*burst;accent("torsoB",.19f*hit,-.57f*hit*bias,.21f*sin(phase*7)*burst);break;
   case 4:accent("shoulderBar",0,-.38f*hit*bias,-.16f*bias*prep);accent("neck",-.39f*prep,.26f*hit*bias,0);break;
   case 5:accent("innerJaw",.6f*hit,0,0);accent("tornRibcage",.27f*hit,-.33f*bias*hit,0);break;
   case 6:accent("neck1",-.34f*curl,0,.37f*hit*bias);accent("hump",-.24f*burst,0,0);break;
   case 7:accent("haloRing",0,.38f*burst,.43f*burst*bias);accent("abyssCoreRingInner",0,0,age*.064f+hit);accent("lowerJaw",.35f*prep,0,0);break;
   case 8:accent("chestDoorLeft",0,-.57f*hit,0);accent("chestDoorRight",0,.57f*hit,0);part("mawCore").field_78798_e-=2*hit;break;
   case 9:accent("voidHeart",hit,phase*.85f,.61f*prep);accent("neck",-.49f*prep,0,-.49f*hit*bias);break;
   case 11:accent("trunkTop",-.22f*prep+.36f*hit,.37f*hit*bias,0);accent("crown",-.22f*hit,0,.31f*burst*bias);break;
   case 12:accent("neck",-.45f*curl,.27f*hit*bias,.24f*sin(phase*5)*burst);break;
   case 13:accent("collar",0,.39f*hit*bias,0);accent("head",-.18f*hit,0,.44f*burst*bias);break;
   case 14:accent("head",-.33f*prep,-.3f*turn,.24f*hit*bias);break;
   case 15:accent("lowerJaw",.31f*hit,0,0);accent("lowerSpine",.21f*hit,-.3f*hit*bias,0);break;
   case 16:accent("skull",-.27f*hit,-.14f*turn,.37f*bias*prep);accent("collar",0,.18f*prep*bias,0);break;
   case 17:accent("veilL",.44f*burst,0,-.44f*hit);accent("veilR",.44f*burst,0,.44f*hit);accent("gownLower",-.34f*snapBack,0,.26f*hit*bias);break;
  }
 }
}
