import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

class Links {
 static Set<String> symbols(byte[] b) {
  var out=new TreeSet<String>();
  var c=new ClassNode();new ClassReader(b).accept(c,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
  for(var m:c.methods) for(var n:m.instructions){
    String owner, label;
    if(n instanceof MethodInsnNode x){owner=x.owner; label=x.name+x.desc;}
    else if(n instanceof FieldInsnNode x){owner=x.owner; label=x.name+":"+x.desc;}
    else continue;
    if(owner.startsWith("net/")||owner.startsWith("com/mojang/")||owner.endsWith("/NightfallArmorModel"))out.add(owner+"."+label);
  }
  return out;
 }
 public static void main(String[] args)throws Exception{
  var seen=new HashSet<String>(); var changes=new TreeSet<String>();
  try(var z=new ZipFile("base.jar")){
   for(var f:Collections.list(z.entries())) if(f.getName().endsWith(".class"))seen.addAll(symbols(z.getInputStream(f).readAllBytes()));
  }
  for(Path p:Files.walk(Path.of("build")).filter(q->q.toString().endsWith(".class")).toList())changes.addAll(symbols(Files.readAllBytes(p)));
  System.out.println("Minecraft and Forge references "+changes.size());
  changes.removeAll(seen);
  String biped="net/minecraft/client/renderer/entity/model/BipedModel.";
  String camera="net/minecraft/client/renderer/model/ItemCameraTransforms$TransformType";
  for(String s:changes){
   if(s.startsWith(biped)&&seen.contains("com/theunseen/client/nightfall/NightfallArmorModel."+s.substring(biped.length())))continue;
   if(s.equals(camera+".NONE:L"+camera+";"))continue;
   throw new AssertionError("Unexpected external reference: "+s);
  }
  System.out.println("PASS signatures (inherited BipedModel fields and NONE handled separately)");
 }
}
