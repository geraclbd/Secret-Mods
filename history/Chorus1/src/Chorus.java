package com.theunseen.hunt;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import com.theunseen.entity.ai.*;
import com.theunseen.horror.HorrorEventHandler;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
/** Server tick thread only. The six hooks run after the entity's normal reach/cooldown tests. */
public final class Chorus {
 private Chorus(){}
 static final class Pending {
  WeakReference<ServerPlayerEntity> target;
  int started,delay,recover;
  double radius;
 }
 static final WeakHashMap<AbstractAdvancedHorrorEntity,Pending> pending=new WeakHashMap<>();
 public static int next(int old,int duration){return duration>6?old==1?2:old==2?3:1:old;}
 static boolean valid(AbstractAdvancedHorrorEntity e,ServerPlayerEntity p,double r){
  return p!=null&&p.func_70089_S()&&!p.func_175149_v()&&HorrorEventHandler.isValidHorrorTarget(p)
       &&e.func_70068_e(p)<=r*r&&e.func_70685_l(p);
 }
 static void abort(AbstractAdvancedHorrorEntity e,Pending a){
  a.target=null;a.recover=e.field_70173_aa+10;e.triggerActionTicks(0);
 }
 public static void check(AbstractAdvancedHorrorEntity e){
  Pending a=pending.get(e);
  if(a==null||a.target==null)return;
  int t=e.field_70173_aa-a.started;
  if(t>a.delay+3||t<0||!valid(e,a.target.get(),a.radius))abort(e,a);
 }
 public static boolean ready(AbstractAdvancedHorrorEntity e,ServerPlayerEntity p,int delay,double range){
  int now=e.field_70173_aa;
  Pending a=pending.get(e);
  if(a!=null&&now<a.recover)return false;
  if(!valid(e,p,range)){if(a!=null&&a.target!=null)abort(e,a);return false;}
  if(a==null){a=new Pending();pending.put(e,a);}
  if(a.target==null){
   a.started=now;a.delay=delay;a.radius=range;a.target=new WeakReference<>(p);
   e.setAIState(HorrorAIState.ATTACKING);e.triggerActionTicks(delay+6);
   return false;
  }
  int passed=now-a.started;
  if(a.target.get()!=p||passed>delay+3||passed<0){abort(e,a);return false;}
  e.setAIState(HorrorAIState.ATTACKING);
  if(passed<delay)return false;
  a.target=null;a.recover=now+10;
  return true;
 }
 public static boolean contact(Entity target,DamageSource source,float dmg,Entity self,int kind,int style){
  boolean accepted=target.func_70097_a(source,dmg);
  if(!accepted||!(target instanceof ServerPlayerEntity))return accepted;
  ServerPlayerEntity p=(ServerPlayerEntity)target;
  if(!p.func_70089_S()||p.func_175149_v())return true;
  double x=p.func_226277_ct_()-self.func_226277_ct_(),z=p.func_226281_cx_()-self.func_226281_cx_();
  double len=Math.sqrt(x*x+z*z);
  if(!(len>.2&&len<=4.25))return true;
  // A lead strike, a cross-body swipe and a two-handed finisher.
  double f=0,side=0;
  if(style==2)side=(kind%2==0?1:-1)*.18;
  if(style==3){
   boolean grasp=kind==0||kind==4||kind==8||kind==9||kind==11||kind==17;
   f=grasp?-Math.min(.37,Math.max(0,len-.95)*.32):kind==5||kind==15?.39:.27;
  }
  if(f!=0||side!=0){
   p.func_70024_g((f*x-side*z)/len,0,(f*z+side*x)/len);
   p.field_70133_I=true;
  }
  return true;
 }
}
