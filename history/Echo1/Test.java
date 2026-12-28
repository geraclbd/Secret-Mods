import java.util.*;
import java.io.*;
import java.lang.reflect.Field;
import com.theunseen.client.nightfall.model.*;
import com.theunseen.client.nightfall.anim.*;
import com.theunseen.client.nightfall.NightfallClientState;
import static com.theunseen.client.nightfall.NightfallClientState.*;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;
import com.theunseen.item.*;
import com.theunseen.nightfall.grenade.*;
import com.theunseen.nightfall.weapon.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.*;
import net.minecraftforge.client.event.RenderHandEvent;
import com.mojang.blaze3d.matrix.MatrixStack;

public class Test {
 static String[] ids={"nf9_guardian","nf12_reaper","nf74_hunter","nf416_spectre","nf90_phantom","nf308_sentinel","nf249_cerberus","nfx01_oblivion","nfx02_voidbreaker"};
 static int[] reload={30,48,42,38,36,52,72,48,46};
 static int[] fire={5,16,3,3,2,24,2,8,7};
 static int[] cues={1,2,3,4,5,6,7,8,10,11,14};
 static ClientPlayerEntity player=Minecraft.func_71410_x().field_71439_g;
 static ItemStack stack=new ItemStack(new NightfallWeaponItem());
 static float[] pose(ModelRenderer p){return new float[]{p.field_78800_c,p.field_78797_d,p.field_78798_e,p.field_78795_f,p.field_78796_g,p.field_78808_h};}
 static float[] root(){return new float[]{POSE.rootX,POSE.rootY,POSE.rootZ,POSE.rootRx,POSE.rootRy,POSE.rootRz,POSE.lHandDx,POSE.lHandDy,POSE.lHandDz,POSE.rHandDx,POSE.rHandDy,POSE.rHandDz};}
 static void check(float[] v){for(float f:v)if(!Float.isFinite(f)||Math.abs(f)>80)throw new AssertionError(Arrays.toString(v));}
 static void csv(PrintWriter out,float[] v){for(float f:v)out.print(" "+f);}
 static void set(int action,int length,float t){
    reset();triggerCue(action,action==2?1:0,length);
    int tick=(int)(length*t);
    animTicks=length-tick;if(reloading)reloadTicksLeft=animTicks;
 }
 static void hand(Item i){
    RenderHandEvent event=new RenderHandEvent();event.stack=new ItemStack(i);
    for(net.minecraft.util.Hand side:net.minecraft.util.Hand.values()){
     event.hand=side;double end=0;
     for(int k=0;k<=100;k++){
        event.mat.sum=0;event.cancel=false;event.t=k/100f;com.theunseen.client.nightfall.NightfallWeaponRenderer.onRenderHand(event);
        assert event.cancel&&event.mat.depth==0&&Double.isFinite(event.mat.sum);
        if(k==0)end=event.mat.sum;
        if(k==50)assert Math.abs(end-event.mat.sum)>1;
        if(k==100)assert Math.abs(end-event.mat.sum)<1e-4;
     }
    }
 }
 public static void main(String[] args)throws Exception{
    int samples=0;
    for(int idx=0;idx<ids.length;idx++){
      String id=ids[idx];
      AbstractNightfallWeaponModel m=NightfallWeaponModels.get(id);assert m.id.equals(id);
      Map<String,ModelRenderer> parts=new LinkedHashMap<>();
      PrintWriter boxes=new PrintWriter(id+".boxes");
      int count=0;
      for(Field f:m.getClass().getFields())if(f.getType()==ModelRenderer.class){
        ModelRenderer part=(ModelRenderer)f.get(m);
        parts.put(f.getName(),part);
        for(float[] b:part.boxes){boxes.print(f.getName());csv(boxes,b);boxes.println();count++;}
      }
      boxes.close();assert count>20;
      float maxTravel=0;
      for(int action:cues)for(int mode=0;mode<3;mode++)for(int k=0;k<=240;k++){
           float t=k/240f;
           set(action,24,t);float f=24*t-(int)(24*t);
           adsProgress=prevAdsProgress=mode==1?1:0;
           sprintBlend=prevSprintBlend=mode==2?1:0;
           player.v.field_72450_a=mode==2?.25:0;
           NightfallWeaponItem.optic=mode==1?NightfallAttachment.SCOPE:null;
           solve(player,stack,m,f);samples++;
           check(root());for(ModelRenderer part:parts.values())check(pose(part));
           if(action==3||action==4){
             if(idx!=1&&idx!=4)assert Arrays.equals(pose(m.magazine),pose(m.extMag));
             for(float a:pose(m.magazine))maxTravel=Math.max(maxTravel,Math.abs(a));
           }
           if(k==240)for(ModelRenderer part:parts.values())for(float a:pose(part))assert a==0;
      }
      assert maxTravel>1;
      player.v.field_72450_a=0;
      set(4,40,.44f);solve(player,stack,m,.5f);triggerCue(9,0,0);solve(player,stack,m,.5f);
      assert !reloading;
      for(ModelRenderer part:parts.values())for(float a:pose(part))assert a==0;
      MatrixStack mat=new MatrixStack();player.held=stack;
      set(3,40,.42f);
      HandMotion.third(stack,TransformType.GUI,m,mat);assert mat.sum==0;
      HandMotion.third(new ItemStack(new NightfallWeaponItem()),TransformType.THIRD_PERSON_RIGHT_HAND,m,mat);assert mat.sum==0;
      HandMotion.third(stack,TransformType.THIRD_PERSON_RIGHT_HAND,m,mat);assert mat.sum!=0;
      m.resetDynamicPose();for(float a:pose(m.extMag))assert a==0;
      ((NightfallWeaponItem)stack.it).spec.id=id;
      RenderHandEvent gun=new RenderHandEvent();gun.stack=stack;
      com.theunseen.client.nightfall.NightfallWeaponRenderer.onRenderHand(gun);
      assert gun.cancel && gun.mat.depth==0 && Double.isFinite(gun.mat.sum);
      com.theunseen.client.nightfall.NightfallWeaponISTER renderer=new com.theunseen.client.nightfall.NightfallWeaponISTER();
      renderer.func_239207_a_(stack,TransformType.THIRD_PERSON_RIGHT_HAND,gun.mat,gun.getBuffers(),0,0);
      assert gun.mat.depth==0&&Arrays.stream(new double[]{m.magazine.field_78797_d,m.magazine.field_78800_c}).anyMatch(v->v!=0);
      renderer.func_239207_a_(stack,TransformType.GUI,gun.mat,gun.getBuffers(),0,0);
      assert gun.mat.depth==0&&m.magazine.field_78797_d==0;
      player.held=new ItemStack(null);
      PrintWriter frames=new PrintWriter(id+".frames");
      for(int action:new int[]{1,2,3,4,8,20}) {
        int length=action==1?12:action==2?fire[idx]:(action==4||action==3)?reload[idx]:action==20?28:42;
        boolean manual=action==2&&(idx==1||idx==5);
        if(manual)length-=4;
        for(int k=0;k<=length*2;k++){
           float t=(float)k/(length*2);
           set(manual?14:action==20?0:action,length,t);
           float aim=action==20?Math.min(1,Math.min(t,1-t)*3.2f):0;
           adsProgress=prevAdsProgress=aim;
           solve(player,stack,m,k%2*.5f);
           frames.print(action+" "+k);csv(frames,root());
           for(Map.Entry<String,ModelRenderer> e:parts.entrySet()){frames.print(" "+e.getKey());csv(frames,pose(e.getValue()));}
           frames.println();
        }
      }
      frames.close();System.out.println("PASS "+id+" boxes="+count+" maxMagazineTravel="+maxTravel);
    }
    hand(new EclipseBladeItem());hand(new FrenziedScytheItem());
    for(NightfallGrenadeType type:NightfallGrenadeType.values()){NightfallGrenadeItem g=new NightfallGrenadeItem();g.type=type;hand(g);}
    RenderHandEvent normal=new RenderHandEvent();normal.stack=new ItemStack(new Item());HandMotion.extra(normal);assert !normal.cancel;
    System.out.println("PASS gun samples="+samples+"; 2 melee and 7 grenade gestures, both hands; vanilla passthrough");
 }
}
