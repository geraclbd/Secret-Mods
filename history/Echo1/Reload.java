package com.theunseen.nightfall.weapon;
import net.minecraft.server.management.PlayerList;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import com.theunseen.network.ModNetworking;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import java.util.*;
public class Reload{
 @SuppressWarnings("unchecked")
 public static void main(String[] args)throws Exception{
  var p=PlayerList.p=new ServerPlayerEntity();
  var fld=NightfallWeaponServerHandler.class.getDeclaredField("ACTIVE_RELOADS");
  fld.setAccessible(true);
  var active=(Map<UUID,NightfallWeaponServerHandler.ActiveReload>)fld.get(null);
  var r=new NightfallWeaponServerHandler.ActiveReload(0,p.stack.it,null,null,true,40);
  r.motionStack=p.stack;active.put(p.id,r);
  NightfallWeaponServerHandler.onServerTick(new ServerTickEvent());
  assert r.ticksRemaining==39&&active.size()==1&&ModNetworking.sent==0;
  p.stack=new ItemStack(p.stack.it);
  NightfallWeaponServerHandler.onServerTick(new ServerTickEvent());
  assert r.ticksRemaining==39&&active.size()==0&&ModNetworking.sent==1;
  System.out.println("OK actual server tick: same stack advanced, same type replacement cancelled");
 }
}
