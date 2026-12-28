import com.theunseen.stability.ServerRules;
import com.theunseen.client.stability.*;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.workbench.NightfallWorkbenchBlock;
import com.theunseen.entity.OtherYouEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.item.ItemStack;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.FontRenderer;
import com.theunseen.client.model.OtherYouModel;
public class Check {
 static int action(ServerPlayerEntity p,int n){return ServerRules.action(new NightfallWeaponActionPacket(n,""),p);}
 static void open(ServerPlayerEntity p){ServerRules.open(p.world,new BlockPos(0,0,0),p);}
 static class Matrix extends MatrixStack{
  double x,y,scale;
  public void func_227861_a_(double a,double b,double c){x=a;y=b;}
  public void func_227862_a_(float a,float b,float c){scale=a;}
 }
 public static void main(String[] args){
  HorrorWorldData d=new HorrorWorldData();
  d.advanceProgressionTime(9700000L,1200000);
  assert d.getEffectiveProgressionTicks(9800000L)==0;
  for(int j=1;j<=24000;j++)d.advanceProgressionTime(j*49000L,1200000+j);
  assert d.getEffectiveProgressionTicks(0)==24000;
  d.advanceProgressionTime(0,1224000);assert d.getEffectiveProgressionTicks(0)==24000;
  d.advanceProgressionTime(0,99999999);assert d.getEffectiveProgressionTicks(0)==24001;
  d.forceProgressionDayTime(440000);d.advanceProgressionTime(9800000,200);assert d.getEffectiveProgressionTicks(9800000)==440000;
  System.out.println("OK world data: first load, 24000 ticks, sleep/time jumps, duplicate, preserved counter");
  ServerPlayerEntity p=new ServerPlayerEntity();p.world.state.b=new NightfallWorkbenchBlock();
  for(int n=-256;n<=256;n++)assert new NightfallWeaponActionPacket(n,"").action==(n>0&&n<=9?n:0);
  assert action(p,7)==0&&action(p,8)==0&&action(p,9)==9;
  open(p);assert action(p,7)==7&&action(p,8)==8;
  p.distance=37;assert action(p,8)==0;p.distance=0;assert action(p,8)==0;
  open(p);p.stack=new ItemStack(p.stack.it);assert action(p,7)==0;
  open(p);p.world.loaded=false;assert action(p,7)==0;p.world.loaded=true;
  open(p);p.world.time+=2401;assert action(p,7)==0;
  open(p);ServerRules.leave(p.id);assert action(p,7)==0;
  open(p);p.world.state.b=null;assert action(p,8)==0;p.world.state.b=new NightfallWorkbenchBlock();
  open(p);assert ServerRules.action(new NightfallWeaponActionPacket(7,"__close__"),p)==0&&action(p,7)==0;
  open(p);p.world=new ServerWorld();p.world.state.b=new NightfallWorkbenchBlock();assert action(p,7)==0;
  open(p);ServerRules.reset();assert action(p,8)==0;
  System.out.println("OK packet constructor and bench rules: range, item, chunk, timeout, logout, block, close, dimension, reset");
  for(int mode=0;mode<5;mode++){
    p.damage=p.sanity=0;p.immune=mode==3;
    OtherYouEntity e=new OtherYouEntity();int cd=ServerRules.strike(e,p,2,0);
    assert cd==24&&e.tell==17&&e.getSpecialFlag()==1&&p.damage==0;
    for(int tick=1;tick<=18;tick++){
      e.field_70173_aa=tick;e.see=mode!=2||tick!=7;
      cd=ServerRules.strike(e,mode==4&&tick==7?new ServerPlayerEntity():p,mode==1&&tick==7?4:2,cd-1);
      assert p.damage==(tick>=7&&mode==0?8:0)&&p.sanity==(tick>=7&&mode==0?-6:0);
    }
  }
  System.out.println("OK strike: delayed damage, dodge, obstruction, immunity, changed target");
  Matrix m=new Matrix();FontRenderer f=new FontRenderer();
  for(int w:new int[]{240,320,419,420,640,960})for(int len:new int[]{40,181,450,1024}){
    f.width=len;
    for(int y:new int[]{10,22,32}){
     CinderUI.caption(m,f,null,w/2,y,0);
     assert m.x>=7.99&&m.x+m.scale*len<=w-7.99&&m.y+m.scale*9<36&&m.depth==0;
    }
    for(int bw:new int[]{55,90,110,220})for(String kind:new String[]{"PRIMARY","NORMAL","DANGER","COMPACT"}){
      CinderUI.button(m,f,null,"",kind,0,0,bw,20,true,1);
      assert m.x>=0&&m.x+m.scale*len<=bw&&m.depth==0;
    }
  }
  var model=new OtherYouModel();var layer=new MutationLayer(null,model);var e=new OtherYouEntity();e.animTransformBlend=1; model.setupAnim(e,0,0,1,0,0);
  layer.func_225628_a_(m,r->null,0,e,0,0,0,0,0,0);
  assert m.depth==0&&model.head.pivot.calls==1&&model.lower.pivot.calls==1;
  e.invisible=true;layer.func_225628_a_(m,r->null,0,e,0,0,0,0,0,0);assert model.head.pivot.calls==1;
  System.out.println("OK caption/button geometry, layer visibility and transform balance");
 }
}
