import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
class Timing {
 static final String root="com/theunseen/client/nightfall/",model=root+"model/AbstractNightfallWeaponModel",biped="net/minecraft/client/renderer/entity/model/BipedModel";
 static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}
 static void truncate(MethodNode m,AbstractInsnNode n){
  while(n.getNext()!=null)m.instructions.remove(n.getNext());
  m.localVariables=null;m.tryCatchBlocks.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
 }
 static void change(ZipFile jar,String k)throws Exception{
  String path=root+k+".class";ClassNode c=new ClassNode();new ClassReader(jar.getInputStream(jar.getEntry(path))).accept(c,0);
  int edited=0;
  for(MethodNode m:c.methods){InsnList l=m.instructions;
   if(k.startsWith("model/")&&m.name.startsWith("build_")){
    int dims=0;
    for(var n:l.toArray()){
     if(n instanceof IntInsnNode p&&(p.operand==128||p.operand==256)){p.operand=256;dims++;}
     if(n instanceof MethodInsnNode x&&x.owner.equals(model)&&x.name.equals("<init>")){
      if(dims!=2)throw new Error();truncate(m,n);
      l.add(new MethodInsnNode(INVOKESTATIC,root+"Foundry","weapon","(L"+model+";)L"+model+";",false));l.add(new InsnNode(ARETURN));edited++;break;
     }
    }
   }
   if(k.equals("NightfallArmorModel")&&m.name.equals("<init>")){
    l.clear();m.localVariables=null;m.tryCatchBlocks.clear();l.add(a(0));l.add(new VarInsnNode(FLOAD,2));l.add(new InsnNode(FCONST_0));
    l.add(new LdcInsnNode(256));l.add(new LdcInsnNode(256));l.add(new MethodInsnNode(INVOKESPECIAL,biped,"<init>","(FFII)V",false));
    l.add(a(0));l.add(new VarInsnNode(ILOAD,1));l.add(new MethodInsnNode(INVOKESTATIC,root+"Foundry","suit","(L"+biped+";I)V",false));
    l.add(new InsnNode(RETURN));edited++;
   }
   if(k.equals("NightfallGrenadeRenderer")&&m.name.equals("render")){
    l.clear();m.localVariables=null;m.tryCatchBlocks.clear();l.add(a(1));l.add(new VarInsnNode(FLOAD,3));l.add(a(4));l.add(a(5));l.add(new VarInsnNode(ILOAD,6));
    l.add(new MethodInsnNode(INVOKESTATIC,root+"Flight","draw",m.desc.replace(";FFL",";FL"),false));l.add(new InsnNode(RETURN));edited++;
   }
  }
  if(edited!=(k.startsWith("model/")?9:1))throw new Error(k);
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);
  Path out=Path.of("build",path);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
 }
 public static void main(String[] args)throws Exception{
  try(ZipFile jar=new ZipFile("base.jar")){
   for(String n:List.of("NightfallArmorModel","model/NightfallWeaponModels","NightfallGrenadeRenderer"))change(jar,n);
  }
  int n=0;for(Path p:Files.walk(Path.of("build")).filter(q->q.toString().endsWith(".class")).toList()){
   ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);
   if(c.version!=52)throw new Error();for(var m:c.methods){new Analyzer<>(new BasicVerifier()).analyze(c.name,m);n++;}
  }
  System.out.println("ASM verified "+n+" methods");
 }
}
