import java.nio.file.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
class Timing implements Opcodes {
 public static void main(String[] args)throws Exception{
  String name="com/theunseen/entity/OtherYouEntity.class";
  try(ZipFile jar=new ZipFile("base.jar")){
   ClassReader r=new ClassReader(jar.getInputStream(jar.getEntry(name)));
   ClassNode c=new ClassNode();r.accept(c,0);
   int edits=0;
   for(MethodNode m:c.methods)if(m.name.equals("onThrottledServerTick"))
   for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call && call.name.equals("setTransformTicks")){
    var mul=i.getPrevious().getPrevious().getPrevious();
    if(mul.getOpcode()!=IMUL||mul.getPrevious().getOpcode()!=ICONST_5)throw new Error();
    m.instructions.set(mul.getPrevious(),new InsnNode(ICONST_2));edits++;
   }
   if(edits!=1)throw new Error("changes: "+edits);
   ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(w);
   Path out=Path.of("build",name);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
  }
  int n=0;
  for(Path p:Files.walk(Path.of("build")).filter(k->k.toString().endsWith(".class")).toList()){
   ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);
   if(c.version!=52)throw new Error();
   for(MethodNode m:c.methods){new Analyzer<>(new BasicVerifier()).analyze(c.name,m);n++;}
  }
  System.out.println("Verified methods: "+n);
 }
}
