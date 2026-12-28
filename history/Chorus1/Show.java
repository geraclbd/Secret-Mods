import static net.minecraft.client.renderer.model.ModelRenderer.all;
import net.minecraft.client.renderer.model.*;
import net.minecraft.entity.Entity;
import java.util.*;
import java.io.*;
import java.lang.reflect.*;
public class Show{
 static String[] names="CeilingDweller Colossus Crawler Error Faceless Frenzied Hollow HorrorGod Mimic Nothing OtherYou Rootborn Sleepless SmilingOne ThousandEyes Unseen Watcher WeepingMother".split(" ");
 static final int[] wind={8,0,0,7,10,0,8,0,0,12,0,10,7,5,8,0,0,9};
 static float smooth(float u){u=Math.min(1,Math.max(0,u));return u*u*(3-2*u);}
 static String pose(Model m,Method act,Entity e,int id,int f)throws Exception{
  float speed=.39f*smooth((f-7)/9f)*(1-smooth((f-23)/9f));
  int variant=f<59?1:f<85?2:3;
  int contact=46+26*(variant-1),since=f-contact;
  float wt=smooth((since+12)/9f)*(1-smooth((since-2)/9f));
  e.style=variant;e.cast=variant;
  e.remaining=since< -wind[id]?0:Math.max(0,6-since);
  if(id==7)e.remaining=since< -12?0:Math.max(0,3-since);
  e.hit=since<0?0:Math.max(0,(id==5?10:id==15?12:14)-since);
  e.animAttackBlend=wind[id]>0?wt:since<0?0:smooth((e.hit)/9f);
  e.animRevealBlend=e.animTransformBlend=smooth((f-5)/29f);
  e.animCastBlend=wt;e.animObservedBlend=1;e.animStareBlend=wt;
  e.stare=variant==1?14:variant==2?18:26;
  e.animWalkBlend=e.animCrawlBlend=speed;
  float age=id==1?Math.max(1,(f-23)*.97f)+(variant-1)*95f:f;
  act.invoke(m,e,Math.min(f,31)*.29f,speed,age,(float)Math.sin(f*.112f)*13,3f);
  StringJoiner row=new StringJoiner(",","[","]");
  for(ModelRenderer p:all){
   float[] v={p.field_78800_c,p.field_78797_d,p.field_78798_e,p.field_78795_f,p.field_78796_g,p.field_78808_h,p.field_78806_j?1:0};
   for(float a:v)assert Float.isFinite(a)&&Math.abs(a)<350;
   row.add(Arrays.toString(v));
  }
  return row.toString();
 }
 public static void main(String[] args)throws Exception{
  for(int id=0;id<18;id++)if(id!=10){
   String n=names[id];all.clear();
   var type=Class.forName("com.theunseen.client.model."+n+"Model");
   Model m=(Model)type.getConstructor().newInstance();
   Entity e=(Entity)Class.forName("com.theunseen.entity."+n+"Entity").getConstructor().newInstance();
   var act=type.getMethod("setupAnim",e.getClass(),float.class,float.class,float.class,float.class,float.class);
   Map<ModelRenderer,String> keys=new HashMap<>();
   for(Field f:type.getDeclaredFields())if(f.getType()==ModelRenderer.class){f.setAccessible(true);keys.put((ModelRenderer)f.get(m),f.getName());}
   try(PrintWriter out=new PrintWriter("visual/"+id+".json")){
    out.print("{\"name\":\""+n+"\",\"size\":"+m.field_78090_t+",\"bones\":[");
    int i=0;
    for(ModelRenderer p:all){
     if(i>0)out.print(",");
     String nn=keys.getOrDefault(p,"detail"+i);
     out.print("[\""+nn+"\","+all.indexOf(p.parent)+","+Export.boxes(p.boxes)+"]");i++;
    }
    out.println("],\"frames\":[");Set<Integer> states=new HashSet<>();
    String first=pose(m,act,e,id,1);
    for(int f=1;f<=112;f++){String q=pose(m,act,e,id,f);if(f>1)out.println(",");out.print(q);states.add(q.hashCode());}
    assert states.size()>95&&first.equals(pose(m,act,e,id,1)):n;
    out.println("]}");System.out.println(n+" "+i+" joints; "+states.size()+" distinct poses + reset");
   }
  }
 }
}
