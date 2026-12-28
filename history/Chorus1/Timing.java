import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
class Timing{
 static String root="com/theunseen/",rig=root+"client/hunt/HuntRig",model="Lnet/minecraft/client/renderer/model/Model;",bone="Lnet/minecraft/client/renderer/model/ModelRenderer;",rt="L"+rig+";";
 static List<String> types=List.of("CeilingDweller Colossus Crawler Error Faceless Frenzied Hollow HorrorGod Mimic Nothing OtherYou Rootborn Sleepless SmilingOne ThousandEyes Unseen Watcher WeepingMother".split(" "));
 static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}
 static MethodInsnNode call(String owner,String name,String desc){return new MethodInsnNode(INVOKESTATIC,owner,name,desc,false);}
 static MethodInsnNode pose(String name,String desc){return new MethodInsnNode(INVOKEVIRTUAL,rig,name,desc,false);}
 static InsnList seq(AbstractInsnNode... all){InsnList l=new InsnList();for(var i:all)l.add(i);return l;}
 static String adv=root+"entity/ai/AbstractAdvancedHorrorEntity",monster=root+"entity/",helper=root+"hunt/Chorus",net="net/minecraft/",entity="L"+net+"entity/Entity;",sp="L"+net+"entity/player/ServerPlayerEntity;",syn=net+"network/datasync/",dm=syn+"EntityDataManager",dp="L"+syn+"DataParameter;",manager="L"+dm+";";
 static Set<Integer> fast=Set.of(2,5,8,15);
 static Map<Integer,Integer> delays=Map.of(0,8,3,7,9,12,11,10,14,8,17,9);
 static Map<Integer,Double> ranges=Map.of(0,2.1,3,2.4,9,3.1,11,2.6,14,2.4,17,2.3);
 static MethodInsnNode v(String name,String desc,String owner){return new MethodInsnNode(INVOKEVIRTUAL,owner,name,desc,false);}
 static AbstractInsnNode prev(AbstractInsnNode p){do p=p.getPrevious();while(p.getOpcode()<0);return p;}
 static AbstractInsnNode after(AbstractInsnNode p){do p=p.getNext();while(p.getOpcode()<0);return p;}
 static FieldInsnNode key(String c){return new FieldInsnNode(GETSTATIC,c,"CHORUS_MOVE",dp);}
 static FieldInsnNode data(String c){return new FieldInsnNode(GETFIELD,c,"field_70180_af",manager);}
 static MethodInsnNode integer(){return call("java/lang/Integer","valueOf","(I)Ljava/lang/Integer;");}
 static MethodInsnNode style(String c){return v("chorusStyle","()I",c);}
 static void sync(ClassNode cn,boolean shared){
  String c=cn.name;
  cn.fields.add(new FieldNode(ACC_PRIVATE|ACC_STATIC|ACC_FINAL,"CHORUS_MOVE",dp,null,null));
  int edits=0;
  for(MethodNode m:cn.methods)for(var q:m.instructions.toArray()){
   var l=m.instructions;
   if(q.getOpcode()==RETURN&&m.name.equals("<clinit>")){
    l.insertBefore(q,seq(new LdcInsnNode(Type.getObjectType(c)),new FieldInsnNode(GETSTATIC,syn+"DataSerializers","field_187192_b","L"+syn+"IDataSerializer;"),call(dm,"func_187226_a","(Ljava/lang/Class;L"+syn+"IDataSerializer;)"+dp),new FieldInsnNode(PUTSTATIC,c,"CHORUS_MOVE",dp)));edits++;
   }
   if(q.getOpcode()==RETURN&&m.name.equals("func_70088_a")){
    l.insertBefore(q,seq(a(0),data(c),key(c),new InsnNode(ICONST_0),integer(),v("func_187214_a","("+dp+"Ljava/lang/Object;)V",dm)));edits++;
   }
   if(m.name.equals(shared?"triggerActionTicks":"func_70652_k")&&q instanceof MethodInsnNode x&&x.name.equals("func_187227_b")){
    l.insert(q,seq(a(0),data(c),key(c),a(0),style(c),shared?new VarInsnNode(ILOAD,1):new LdcInsnNode(12),call(helper,"next","(II)I"),integer(),v("func_187227_b","("+dp+"Ljava/lang/Object;)V",dm)));edits++;
   }
  }
  if(edits!=3)throw new Error(c+" sync "+edits);
  MethodNode m=new MethodNode(ACC_PUBLIC|ACC_FINAL,"chorusStyle","()I",null,null);
  m.instructions.add(seq(a(0),data(c),key(c),v("func_187225_a","("+dp+")Ljava/lang/Object;",dm),new TypeInsnNode(CHECKCAST,"java/lang/Integer"),v("intValue","()I","java/lang/Integer"),new InsnNode(IRETURN)));
  cn.methods.add(m);
 }
 static void animate(ClassNode cn,int id){
  int edits=0;String e=monster+types.get(id)+"Entity";
  for(var m:cn.methods)if(m.name.equals("setupAnim"))for(var q:m.instructions.toArray())
  if(q instanceof MethodInsnNode x&&x.owner.equals(rig)&&x.name.equals("animate")){
   var l=m.instructions;
   // old remaining argument is consumed here, including the four original timed moves
   var u=seq(new InsnNode(POP),a(1));
   String getter=id==16?"getStareTicks":id==7?"getCastTicks":fast.contains(id)?id==2||id==8?"getAttackTicks":"getAttackAnimTicks":"getActionTicks";
   u.add(v(getter,"()I",e));
   if(id==1||id==16)u.add(new InsnNode(ICONST_0));else u.add(seq(a(1),id==7?v("getCastType","()I",e):style(e)));
   if(id==1)u.add(seq(a(1),new FieldInsnNode(GETFIELD,e,"animObservedBlend","F")));
   else if(id==7)u.add(seq(a(1),new FieldInsnNode(GETFIELD,e,"animCastBlend","F")));
   else if(id==8)u.add(seq(a(1),new FieldInsnNode(GETFIELD,e,"animRevealBlend","F")));
   else u.add(new InsnNode(FCONST_0));
   l.insertBefore(q,u);x.desc="(FFFFFFIIF)V";edits++;
  }
  if(edits<1)throw new Error(cn.name);
 }
 static void battle(ClassNode cn,int id){
  String c=cn.name;int edits=0;
  boolean quick=fast.contains(id),deferred=delays.containsKey(id);
  for(var m:cn.methods)if(m.name.equals(quick?"func_70652_k":"onThrottledServerTick")){
   LabelNode skip=null;var l=m.instructions;
   for(var q:l.toArray()){
    if(deferred&&q instanceof MethodInsnNode x&&q.getOpcode()==INVOKESPECIAL&&x.name.equals(m.name)){
     l.insert(q,seq(a(0),call(helper,"check","(L"+adv+";)V")));edits++;
    }
    if(deferred&&q instanceof FieldInsnNode f&&f.name.equals("ATTACKING")){
     var start=prev(q);var branch=prev(start);
     if(start.getOpcode()!=ALOAD||branch.getOpcode()!=IFGT)throw new Error(c);
     skip=((JumpInsnNode)branch).label;
     int player=id==9?5:id==0?12:3;
     l.insertBefore(start,seq(a(0),a(player),new LdcInsnNode(delays.get(id)),new LdcInsnNode(ranges.get(id)),call(helper,"ready","(L"+adv+";"+sp+"ID)Z"),new JumpInsnNode(IFEQ,skip)));
     var length=after(after(after(q)));
     if(!(length instanceof IntInsnNode len)||len.operand<14)throw new Error(c);
     len.operand=6;edits++;
    }
    if(q instanceof MethodInsnNode x&&x.name.equals("func_70097_a")&&x.owner.equals(quick?net+"entity/Entity":net+"entity/player/ServerPlayerEntity")){
     if(deferred&&skip==null)continue;
     var args=seq(a(0),new LdcInsnNode(id),a(0),style(c));
     if(id==5||id==15)args.add(seq(new LdcInsnNode(12),call(helper,"next","(II)I")));
     l.insertBefore(q,args);
     if(deferred){var pop=after(q);if(pop.getOpcode()!=POP)throw new Error(c);l.set(pop,new JumpInsnNode(IFEQ,skip));}
     l.set(q,call(helper,"contact","("+entity+"L"+net+"util/DamageSource;F"+entity+"II)Z"));edits++;
    }
   }
  }
  if(edits!=(deferred?3:1))throw new Error(c+" battle "+edits);
 }
 static ZipFile jar;
 static void change(String name,int i,int type)throws Exception{
  String path=name+".class";ClassReader r=new ClassReader(jar.getInputStream(jar.getEntry(path)));
  ClassNode cn=new ClassNode();r.accept(cn,0);
  if(type==0)animate(cn,i);
  if(type==1||fast.contains(i)&&type==2)sync(cn,type==1);
  if(type==2)battle(cn,i);
  ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);cn.accept(writer);
  Path out=Path.of("build",path);Files.createDirectories(out.getParent());Files.write(out,writer.toByteArray());
 }
 public static void main(String[] args)throws Exception{
  jar=new ZipFile("base.jar");
  change(adv,-1,1);
  for(int id=0;id<18;id++)if(id!=10){
   change(root+"client/model/"+types.get(id)+"Model",id,0);
   if(!Set.of(1,7,16).contains(id))change(monster+types.get(id)+"Entity",id,2);
  }
  int n=0,k=0;for(Path p:Files.walk(Path.of("build")).filter(q->q.toString().endsWith(".class")).toList()){
   ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);
   if(c.version!=52)throw new Error();k++;
   for(var m:c.methods){new Analyzer<>(new BasicVerifier()).analyze(c.name,m);n++;}
  }
  System.out.println("ASM verified: "+k+" classes | "+n+" methods");
 }
}
