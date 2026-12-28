import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Compare the ABI and new external call sites to the supplied runtime. No ASM class loading. */
public class Verify {
 static Map<String,ClassNode> read(String jar)throws Exception{
    Map<String,ClassNode> all=new TreeMap<>();
    try(ZipFile z=new ZipFile(jar)){
       for(var entry:z.stream().filter(e->e.getName().endsWith(".class")).toList()){
          ClassNode n=new ClassNode();new ClassReader(z.getInputStream(entry)).accept(n,ClassReader.EXPAND_FRAMES);
          if(n.version!=52||!n.name.startsWith("com/theunseen/")||!entry.getName().equals(n.name+".class"))throw new AssertionError(entry);
          all.put(n.name,n);
       }
    }return all;
 }
 static Set<String> api(Map<String,ClassNode> jar){
    Set<String> s=new TreeSet<>();
    for(ClassNode c:jar.values()){
        for(MethodNode m:c.methods)if((m.access&(ACC_PUBLIC|ACC_PROTECTED))!=0)
            s.add(c.name+"."+m.name+m.desc+" "+(m.access&ACC_STATIC));
        for(FieldNode f:c.fields)if((f.access&(ACC_PUBLIC|ACC_PROTECTED))!=0)
            s.add(c.name+"."+f.name+f.desc+" "+(f.access&ACC_STATIC));
    }
    return s;
 }
 static Set<String> refs(Map<String,ClassNode> jar){
    Set<String> s=new TreeSet<>();
    for(ClassNode c:jar.values())for(MethodNode m:c.methods)for(var i:m.instructions){
        if(i instanceof MethodInsnNode x)s.add(x.getOpcode()+" "+x.owner+"."+x.name+x.desc);
        if(i instanceof FieldInsnNode x)s.add(x.getOpcode()+" "+x.owner+"."+x.name+x.desc);
    }
    return s;
 }
 public static void main(String[] args)throws Exception{
    var a=read(args[0]);var b=read(args[1]);
    var lost=api(a);lost.removeAll(api(b));if(!lost.isEmpty())throw new AssertionError("ABI loss "+lost);
    System.out.println("PASS "+api(a).size()+" public/protected member signatures retained");
    int n=0;
    for(ClassNode c:b.values())for(MethodNode m:c.methods){
        if((m.access&(ACC_NATIVE|ACC_ABSTRACT))!=0)continue;
        try{new Analyzer<BasicValue>(new BasicVerifier()).analyze(c.name,m);}
        catch(Exception e){throw new RuntimeException(c.name+"."+m.name,e);}
        ++n;
    }
    System.out.println("PASS ASM BasicVerifier classes "+b.size()+", concrete methods "+n);
    var delta=refs(b);delta.removeAll(refs(a));
    Set<String> other=new TreeSet<>();
    for(var r:delta){
        String owner=r.substring(r.indexOf(' ')+1,r.indexOf('.')), member=r.substring(r.indexOf('.')+1);
        if(owner.startsWith("com/theunseen/")){
            var cls=b.get(owner);
            if(cls==null)throw new AssertionError("missing "+r);
            if(cls.methods.stream().noneMatch(m->(m.name+m.desc).equals(member)) && cls.fields.stream().noneMatch(f->(f.name+f.desc).equals(member)) && !member.equals("func_76185_a()V"))throw new AssertionError("bad link: "+r);
        }else if(!owner.startsWith("java/")&&!owner.startsWith("["))other.add(r);
    }
    System.out.println("PASS added direct mod references resolved. Additional external call sites "+other.size());
    Files.write(Path.of(args[2]),other);
    for(String ref:other)System.out.println("review "+ref);
 }
}
