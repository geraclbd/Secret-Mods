import java.io.*;
import java.util.*;
import com.theunseen.client.model.OtherYouModel;
import com.theunseen.entity.OtherYouEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import com.theunseen.stability.ServerRules;
import com.mojang.blaze3d.matrix.MatrixStack;
class Export{
 static void fight(){
  OtherYouEntity e=new OtherYouEntity();
  ServerPlayerEntity p=new ServerPlayerEntity();
  int cd=0;
  for(int style=1;style<=3;style++){
   int delay=style==2?9:style==3?12:7;
   for(int i=0;i<delay+17;i++){
    e.field_70173_aa++;
    cd=ServerRules.strike(e,p,2.1,cd);
    assert e.getSpecialFlag()==style&&e.tell==delay+10;
    assert p.damage==8*(style-1+(i>=delay?1:0))&&p.sanity==p.damage*(-.75f);
    cd--;
   }
  }
  for(int test=0;test<9;test++){
   e=new OtherYouEntity();p=new ServerPlayerEntity();
   cd=ServerRules.strike(e,p,2,0);
   e.field_70173_aa=test==5?11:7;
   e.see=test!=0;p.immune=test==1;p.alive=test!=2;p.spectate=test==3;
   if(test==4)p.id=UUID.randomUUID();
   if(test==8)ServerRules.reset();
   ServerRules.strike(e,p,test==6?2.301:test==7?Double.NaN:1,cd-7);
   assert p.damage==0&&p.sanity==0;
   if(test!=1&&test!=8)assert e.tell==0;
  }
  for(int mode=0;mode<7;mode++){
   e=new OtherYouEntity();p=new ServerPlayerEntity();
   e.setSpecialFlag(2);p.x=mode==4?0:1.2;p.z=mode==4?0:-1.6;
   cd=ServerRules.strike(e,p,2,0);
   e.field_70173_aa=12;e.see=mode!=2;p.immune=mode==1;
   if(mode==5)p.id=UUID.randomUUID();
   if(mode==6)p.alive=false;
   ServerRules.strike(e,p,mode==3?3:2,cd-12);
   ServerRules.strike(e,p,2,cd-12);
   assert p.vy==0&&p.field_70133_I==(mode==0);
   assert Math.abs(p.vx-(mode==0?-.288:0))<1e-8 && Math.abs(p.vz-(mode==0?.384:0))<1e-8;
  }
  System.out.println("Hook PASS: horizontal impulse once, immune, lost sight, range, overlap, target swap, dead");
  System.out.println("Combat PASS: 3 hits + 9 negative cases on doubles");
 }
 static String boxes(List<float[]> a){return a.stream().map(Arrays::toString).toList().toString();}
 static String pose(OtherYouModel m,int f){
  int style=f>=101&&f<118?1:f>=130&&f<149?2:f>=160&&f<182?3:0;
  int left=style==1?118-f:style==2?149-f:style==3?182-f:0;
  float t=Math.max(0,Math.min(1,(f-28)/50f));
  m.animate(t,0,0,f,(float)Math.sin(f*.078)*6,0,style,left);
  if(f<=28)assert m.eyes.scale==0&&m.jaw.a==0;
  if(f==53)assert m.eyes.scale==1&&m.spine.scale<.2f;
  if(f>=78)assert m.spine.scale==1;
  MatrixStack ms=new MatrixStack();
  m.func_225598_a_(ms,null,0,0,1,1,1,1);m.mutations(ms,null,0,0);
  assert ms.depth==0;
  ArrayList<float[]> a=new ArrayList<>();
  for(var b:m.bones){
   float[] vals={b.dx,b.dy,b.dz,b.a,b.b,b.c,b.scale};a.add(vals);
   for(float v:vals)assert Float.isFinite(v);
   assert b.scale>=0&&b.scale<=1;
  }
  return boxes(a);
 }
 public static void main(String[] args)throws Exception{
  fight();
  OtherYouModel m=new OtherYouModel();String first=pose(m,1);
  int count=0;
  try(PrintWriter w=new PrintWriter("rig.json")){
   w.print("{\"bones\":[");
   for(var b:m.bones){
    if(b.parent!=null)w.println(",");
    count+=b.skin.boxes.size()+b.flesh.boxes.size();
    w.print("[\""+b.name+"\","+m.bones.indexOf(b.parent)+",["+b.x+","+b.y+","+b.z+"],"+boxes(b.skin.boxes)+","+boxes(b.flesh.boxes)+"]");
   }
   w.println("],\"frames\":[");
   for(int f=1;f<=200;f++){if(f>1)w.println(",");w.print(pose(m,f));}
   w.println("]}");
  }
  assert first.equals(pose(m,1))&&count>90;
  System.out.println("Pose PASS: 200 frames, "+m.bones.size()+" joints, "+count+" boxes + reset");
 }
}
