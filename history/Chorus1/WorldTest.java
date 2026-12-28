package com.theunseen.hunt;
import net.minecraft.block.*;
import net.minecraft.entity.player.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import com.theunseen.entity.ai.*;
import com.theunseen.horror.HorrorEventHandler;
import java.util.*;
public class WorldTest implements ISeedReader{
 final Map<String,BlockState> map=new HashMap<>();
 String key(BlockPos p){return p.x+","+p.y+","+p.z;}
 public BlockState func_180495_p(BlockPos p){return map.getOrDefault(key(p),Blocks.field_150350_a.func_176223_P());}
 public boolean func_180501_a(BlockPos p,BlockState s,int flags){
  assert Math.abs(p.x)<=5&&Math.abs(p.z)<=5&&p.y>0&&p.y<=3&&flags==2;
  assert map.put(key(p),s)==null;return true;
 }
 public static void main(String[] args){
  for(int style=0;style<4;style++){
   ServerPlayerEntity p=new ServerPlayerEntity();p.x=4;
   AbstractAdvancedHorrorEntity e=new AbstractAdvancedHorrorEntity();
   e.see=true;assert !HuntWorld.track(e,p,style);
   e.see=false;e.field_70173_aa=1;p.x=91;assert HuntWorld.track(e,p,style);
   assert e.ai==HorrorAIState.AMBUSHING;
   e.light=14;e.field_70173_aa=16;assert HuntWorld.track(e,p,style);
   assert e.ai==HorrorAIState.INVESTIGATING&&e.nav.x==4;
   for(int t=17;t<24;t++){e.field_70173_aa=t;HuntWorld.track(e,p,style);}
   assert e.nav.paths==1;
   e.field_70173_aa=130;assert HuntWorld.track(e,p,style)&&e.ai==HorrorAIState.DORMANT;
   e.see=true;assert !HuntWorld.track(e,p,style);
   e.see=false;assert HuntWorld.track(e,new ServerPlayerEntity(),style)&&e.ai==HorrorAIState.DORMANT;
  }
  for(int i=0;i<4;i++)for(int test=0;test<4;test++){
   AbstractAdvancedHorrorEntity e=new AbstractAdvancedHorrorEntity();ServerPlayerEntity p=new ServerPlayerEntity();
   e.see=true;int duration=new int[]{8,5,10,7}[i];
   for(int step=0;step<=duration+1;step++){
    e.field_70173_aa=step;
    e.see=!(test==1&&step==duration-1);
    p.x=test==2&&step==duration-1?12:1;
    if(test==3&&step==duration-1)p=new ServerPlayerEntity();
    boolean block=HuntWorld.track(e,p,i);
    boolean hit=!block&&HuntWorld.ready(e,i);
    if(step==0)assert e.action==duration+6;
    assert hit==(test==0&&step==duration);
   }
  }
  System.out.println("PASS timed contact x 4, cancellation on sight loss, distance, target change");
  System.out.println("PASS 4 pursuit profiles, dark ambush, search at last seen location, throttle, forget, new target");
  MinecraftServer server=new MinecraftServer();
  for(int i=0;i<64;i++)server.pl.users.add(new ServerPlayerEntity());
  for(int i=0;i<1024;i++)HuntWorld.refresh(server);
  assert HorrorEventHandler.calls.size()==64;
  for(int n:HorrorEventHandler.calls.values())assert n==2;
  System.out.println("PASS 64 simulated players x 1024 ticks: 2 forced refreshes each");
  for(String name:"armory secret_lab final_bunker research_complex command_center outpost".split(" ")){
   WorldTest w=new WorldTest();
   HuntWorld.furnish("nightfall_"+name,new BlockPos(0,0,0),w);int n=w.map.size();assert n>4;
   HuntWorld.furnish("nightfall_"+name,new BlockPos(0,0,0),w);assert w.map.size()==n;
   System.out.println(name+" "+n+" planned air-only placements");
  }
  System.out.println("Synthetic meter calibration only (simulated timestamps)");
  Meter t=new Meter(),f=new Meter();
  for(int j=0;j<=600;j++)t.step("sim-ticks",1L+50000000L*j);
  for(int j=0;j<=1800;j++)f.step("sim-frames",1L+16666667L*j);
 }
}
