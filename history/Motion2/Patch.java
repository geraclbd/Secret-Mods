import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
class Patch {
 static String base="com/theunseen/",screen=base+"client/nightfall/",network=base+"network/",motion=base+"motion/",arms=screen+"anim/GrenadeView",grenade=base+"nightfall/grenade/";
 static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}
 static MethodInsnNode call(String owner,String name,String desc){return new MethodInsnNode(INVOKESTATIC,owner,name,desc,false);}
 static void reset(MethodNode m){
    m.tryCatchBlocks.clear();m.localVariables=null;m.instructions.clear();
    m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
 }
 public static void main(String[] args)throws Exception{
    try(ZipFile jar=new ZipFile("base.jar")){
      for(String id:List.of("nightfall/grenade/NightfallGrenadeItem","client/nightfall/NightfallWeaponRenderer","client/nightfall/NightfallClientEvents","network/ModNetworking","nightfall/weapon/NightfallWeaponServerHandler")){
        String path=base+id+".class";
        ClassReader cr=new ClassReader(jar.getInputStream(jar.getEntry(path)));
        ClassNode cn=new ClassNode();cr.accept(cn,ClassReader.EXPAND_FRAMES);
        int n=0;
        for(MethodNode m:new ArrayList<>(cn.methods)){
          InsnList l=m.instructions;
          if(m.name.equals("func_77659_a")){
            reset(m);l.add(a(1));l.add(a(2));l.add(a(3));l.add(call(motion+"ThrowQueue","use",m.desc));l.add(new InsnNode(ARETURN));n++;
          }
          if(m.name.equals("onRenderHand")&&id.endsWith("ClientEvents")){
             for(AnnotationNode anno:m.visibleAnnotations)if(anno.desc.endsWith("/SubscribeEvent;")){
                anno.visitEnum("priority","Lnet/minecraftforge/eventbus/api/EventPriority;","HIGHEST");n++;
             }
          }else if(m.name.equals("onRenderHand")){
             LabelNode allow=new LabelNode();InsnList start=new InsnList();
             start.add(a(0));start.add(call(arms,"handle",m.desc.replace(")V",")Z")));
             start.add(new JumpInsnNode(IFEQ,allow));start.add(new InsnNode(RETURN));start.add(allow);start.add(new FrameNode(F_NEW,1,new Object[]{"net/minecraftforge/client/event/RenderHandEvent"},0,null));
             l.insert(start);n++;
             String ac="Lnet/minecraft/client/entity/player/AbstractClientPlayerEntity;",ms="Lcom/mojang/blaze3d/matrix/MatrixStack;";
             String rig=screen+"anim/FieldArms";
             AbstractInsnNode from=null,to=null;boolean mirrored=false;
             for(var q:l.toArray()){
                if(q instanceof MethodInsnNode x && x.name.equals("func_227860_a_")&&!mirrored){
                   InsnList mir=new InsnList();mir.add(a(8));mir.add(a(2));mir.add(call(rig,"mirror","("+ms+ac+")V"));l.insert(q,mir);mirrored=true;
                }
                if(q instanceof LdcInsnNode x && "slim".equals(x.cst))from=q;
                if(q instanceof FieldInsnNode x && x.name.equals("BARREL"))to=q.getPrevious();
             }
             if(!mirrored||from==null||!(to instanceof VarInsnNode v)||v.var!=3)throw new AssertionError("arm anchors");
             m.localVariables=null;
             for(var q=from;q!=to;){var next=q.getNext();l.remove(q);q=next;}
             InsnList limbs=new InsnList();
             for(int i:new int[]{2,5,8,9})limbs.add(a(i));limbs.add(new VarInsnNode(ILOAD,10));
             limbs.add(call(rig,"pair","("+ac+"L"+screen+"model/AbstractNightfallWeaponModel;"+ms+"Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V"));
             // Old frame map reserves these three now-unused scratch slots before the flash branch.
             for(int i=20;i<=22;i++){limbs.add(new InsnNode(i==20?ICONST_0:ACONST_NULL));limbs.add(new VarInsnNode(i==20?ISTORE:ASTORE,i));}
             l.insertBefore(to,limbs);
          }
          if(id.equals("network/ModNetworking")){
             for(AbstractInsnNode op:l.toArray()){
                if(op instanceof LdcInsnNode x&&"7".equals(x.cst)){x.cst="8-motion";n++;}
                if(m.name.equals("register")&&op.getOpcode()==RETURN){
                   l.insertBefore(op,new VarInsnNode(ILOAD,0));
                   l.insertBefore(op,call(motion+"MotionPacket","register","(I)V"));n++;
                }
             }
             for(FieldNode field:cn.fields)if(field.name.equals("PROTOCOL_VERSION"))field.value="8-motion";
          }
          if(id.endsWith("ServerHandler"))for(AbstractInsnNode op:l.toArray())
            if(op instanceof MethodInsnNode x&&x.owner.equals(network+"ModNetworking")&&x.name.equals("sendToPlayer")){
                x.owner=motion+"MotionPacket";x.name="cue";n++;
            }
        }
        if(n!=(id.endsWith("ServerHandler")?14:id.endsWith("ModNetworking")?4:1))throw new Error(path+" mutations="+n);
        ClassWriter writer=new ClassWriter(cr,ClassWriter.COMPUTE_MAXS);cn.accept(writer);
        Path file=Paths.get("build",path);Files.createDirectories(file.getParent());Files.write(file,writer.toByteArray());
        System.out.println("PATCH "+path+" "+n);
      }
    }
    try(var files=Files.walk(Paths.get("build"))){
      for(Path file:files.filter(x->x.toString().endsWith(".class")).toList()){
        ClassNode cn=new ClassNode();new ClassReader(Files.readAllBytes(file)).accept(cn,0);
        if(cn.version!=52)throw new Error(cn.name);
        for(MethodNode m:cn.methods)if((m.access&(ACC_ABSTRACT|ACC_NATIVE))==0)
            new Analyzer<>(new BasicVerifier()).analyze(cn.name,m);
        System.out.println("VERIFIED "+cn.name);
      }
    }
 }
}
