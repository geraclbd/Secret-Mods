import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import jdk.internal.org.objectweb.asm.tree.analysis.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

/** Hash-pinned Motion2 integration. Keep existing frames, including modded interface merges. */
public class Patch {
 static final String U="com/theunseen/", HOOK=U+"p0/CampaignHooks", DATA=U+"data/HorrorWorldData",
    SERVER="net/minecraft/server/MinecraftServer", WORLD="net/minecraft/world/server/ServerWorld",
    PLAYER="net/minecraft/entity/player/ServerPlayerEntity", BOSS=U+"entity/HorrorGodEntity",
    CFG=U+"config/ModConfig", RULE=U+"data/CampaignRules", FARM=U+"client/FarmIllusion",
    CUE=U+"network/packet/CinematicCuePacket", CH="com/mojang/brigadier/context/CommandContext";
 static ZipFile base;
 static Path out;
 static String ref(String t){return "L"+t+";";}
 static String args(String... types){String r="(";for(String t:types)r+=t.length()==1?t:ref(t);return r+")";}
 static ClassNode read(String name)throws Exception{
    ClassNode c=new ClassNode();
    new ClassReader(base.getInputStream(base.getEntry(U+name+".class"))).accept(c,ClassReader.EXPAND_FRAMES);return c;
 }
 static MethodNode method(ClassNode c,String name){
    var a=c.methods.stream().filter(m->m.name.equals(name)).toList();
    if(a.size()!=1)throw new IllegalStateException(c.name+"."+name+" count "+a.size());return a.getFirst();
 }
 static MethodInsnNode call(MethodNode m,String owner,String name){
    var a=new ArrayList<MethodInsnNode>();
    for(var i:m.instructions)if(i instanceof MethodInsnNode x && x.name.equals(name) && (owner==null||owner.equals(x.owner)))a.add(x);
    if(a.size()!=1)throw new IllegalStateException(m.name+" -> "+name+" sites "+a.size());return a.getFirst();
 }
 static void save(ClassNode c)throws Exception{
    ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);
    Path p=out.resolve(c.name+".class");Files.createDirectories(p.getParent());Files.write(p,cw.toByteArray());
    System.out.println("integrate "+c.name);
 }
 static InsnList code(AbstractInsnNode... a){var l=new InsnList();for(var i:a)l.add(i);return l;}
 static VarInsnNode a(int n){return new VarInsnNode(ALOAD,n);}
 static MethodInsnNode stat(String o,String m,String d){return new MethodInsnNode(INVOKESTATIC,o,m,d,false);}
 static MethodInsnNode virt(String o,String m,String d){return new MethodInsnNode(INVOKEVIRTUAL,o,m,d,false);}
 static MethodInsnNode hook(String m,String d){return stat(HOOK,m,d);}
 static InsnNode op(int opcode){return new InsnNode(opcode);}
 static void replace(MethodNode m,InsnList seq){
    m.tryCatchBlocks.clear();m.localVariables=null;m.instructions=seq;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
 }
 static FrameNode frame(Object[] locals,Object... stack){return new FrameNode(F_NEW,locals.length,locals,stack.length,stack);}
 static void guard(MethodNode m,InsnList test, Object... locals){
    var yes=new LabelNode();test.add(new JumpInsnNode(IFNE,yes));
    if(m.desc.endsWith("V"))test.add(op(RETURN));else{test.add(op(ICONST_0));test.add(op(IRETURN));}
    test.add(yes);test.add(frame(locals));m.instructions.insert(test);
 }
 static void config()throws Exception{
    var c=read("config/ModConfig");
    int n=0;
    for(var i:method(c,"<clinit>").instructions)if(i instanceof LdcInsnNode x && "enableVoicechatIntegration".equals(x.cst)){
        if(x.getNext().getOpcode()!=ICONST_0)throw new AssertionError();
        x.cst="enableVoicechatIntegrationV2";n++;
    }
    if(n!=1)throw new AssertionError();
    replace(method(c,"getEffectiveDay"),code(new VarInsnNode(LLOAD,0),stat(CFG,"isFastMode","()Z"),stat(RULE,"day","(JZ)I"),op(IRETURN)));
    replace(method(c,"toRawWorldDay"),code(new VarInsnNode(ILOAD,0),stat(CFG,"isFastMode","()Z"),stat(RULE,"rawDay","(IZ)I"),op(IRETURN)));
    save(c);
    c=read("client/gui/UnseenConfigScreen");n=0;
    for(var m:c.methods)for(var i:m.instructions)if(i instanceof FieldInsnNode f && f.name.equals("enableVoicechat") && f.getOpcode()==PUTFIELD && f.getPrevious().getOpcode()==ICONST_1){
        m.instructions.set(f.getPrevious(),op(ICONST_0));n++;
    }
    if(n!=1)throw new AssertionError();save(c);
 }
 static void server()throws Exception{
    var c=read("horror/HorrorEventHandler");
    replace(method(c,"getEffectiveProgressionDay"),code(a(0),hook("day",args(WORLD)+"I"),op(IRETURN)));
    var m=method(c,"onServerTick");
    var t=call(m,DATA,"advanceProgressionTime");
    m.instructions.insertBefore(t,a(2));m.instructions.set(t,hook("tick",args(DATA,"J","J",WORLD)+"V"));
    var meter=call(m,U+"hunt/Meter","tick");
    m.instructions.insertBefore(meter,stat(U+"compat/voicechat/VoicechatCompat","disableIfNeeded","()V"));
    var first=call(m,DATA,"get").getNext();
    if(!(first instanceof VarInsnNode store) || store.var!=3)throw new AssertionError();
    var start=new LabelNode();
    m.instructions.insert(first,code(a(3),virt(DATA,"needsCampaignReview","()Z"),new JumpInsnNode(IFEQ,start),op(RETURN),start,
       frame(new Object[]{"net/minecraftforge/event/TickEvent$ServerTickEvent",SERVER,WORLD,DATA})));
    m=method(c,"onPlayerLoggedIn");
    var x=call(m,DATA,"isParkourActive");
    m.instructions.insertBefore(x.getPrevious(),code(a(4),a(1),hook("login",args(DATA,PLAYER)+ref(PLAYER)),new VarInsnNode(ASTORE,1)));
    x.name="shouldRestoreArena";
    m=method(c,"onPlayerRespawn");
    var phase=call(m,DATA,"isParkourActive");
    phase.name="shouldRestoreArena";
    m.instructions.insertBefore(phase,code(a(1),virt(PLAYER,"func_110124_au","()Ljava/util/UUID;"),
          stat(U+"compat/voicechat/VoicechatCompat","onPlayerLogout","(Ljava/util/UUID;)V")));
    save(c);
    c=read("command/UnseenCommand");
    method(c,"register").instructions.insert(code(a(0),hook("commands",args("com/mojang/brigadier/CommandDispatcher")+"V")));
    guard(method(c,"executeNgPlus"),code(a(0),hook("cmdCycle",args(CH)+"Z")),CH);
    guard(method(c,"executeParkour"),code(a(0),hook("cmdParkour",args(CH)+"Z")),CH);
    guard(method(c,"executeEnding"),code(a(0),hook("cmdEnding",args(CH)+"Z")),CH,"java/lang/String");
    m=method(c,"executeSetDay");
    var old=new LabelNode();
    m.instructions.insert(code(a(0),hook("setDay",args(CH)+"I"),op(DUP),new JumpInsnNode(IFLT,old),op(IRETURN),old,frame(new Object[]{CH},INTEGER),op(POP)));
    var target=call(m,DATA,"forceProgressionDayTime");
    m.instructions.insert(target,code(a(3),hook("day",args(WORLD)+"I"),new VarInsnNode(ISTORE,4)));
    save(c);
 }
 static void finale()throws Exception{
    var c=read("horror/HorrorParkourManager");
    var m=method(c,"startParkour");
    guard(m,code(a(0),a(1),hook("canParkour",args(SERVER,PLAYER)+"Z")),SERVER,PLAYER);
    m.instructions.insertBefore(call(m,DATA,"setPlayerCheckpoint"),code(a(4),a(11),virt(PLAYER,"func_110124_au","()Ljava/util/UUID;"),virt(DATA,"markArenaReturn","(Ljava/util/UUID;)V")));
    m=method(c,"onFatalDamagePreTotem");
    var x=call(m,DATA,"isCurseCleared");
    m.instructions.insertBefore(x,a(4));m.instructions.set(x,hook("blockDeathStart",args(DATA,SERVER)+"Z"));
    guard(method(c,"cleanupParkourBlocks"),code(a(0),hook("arena",args(WORLD)+"Z")),WORLD,DATA);
    guard(method(c,"exitParkourAndCleanup"),code(a(0),hook("canExit",args(SERVER)+"Z")),SERVER);
    m=method(c,"onHorrorGodDefeated");
    guard(m,code(a(0),stat(DATA,"get",args(WORLD)+ref(DATA)),a(1),virt(BOSS,"func_110124_au","()Ljava/util/UUID;"),
          virt(DATA,"claimParkourVictory","(Ljava/util/UUID;)Z")),WORLD,BOSS);
    for(MethodNode y:List.of(m,method(c,"exitParkourAndCleanup"))){
        var ret=call(y,U+"dimension/NightmareRealmManager","returnPlayerFromSavedPosition");
        ret.owner=HOOK;ret.name="returnPlayer";
        y.instructions.set(call(y,DATA,"clearReturnPositions"),op(POP));
    }
    save(c);
    c=read("item/EyeOfHorrorGodItem");
    var use=c.methods.stream().filter(y->y.name.equals("func_77659_a")).findFirst().orElseThrow();
    call(use,DATA,"isCurseCleared").name="canReawaken";
    call(use,DATA,"setCurseCleared").name="reawaken";
    save(c);
    c=read("entity/HorrorGodEntity");
    c.fields.add(new FieldNode(ACC_PRIVATE|ACC_TRANSIENT,"unseenP0Rewarded","Z",null,null));
    m=method(c,"func_70645_a");
    var firstDeath=new LabelNode();
    m.instructions.insert(code(a(0),new FieldInsnNode(GETFIELD,BOSS,"unseenP0Rewarded","Z"),new JumpInsnNode(IFEQ,firstDeath),op(RETURN),
        firstDeath,frame(new Object[]{BOSS,"net/minecraft/util/DamageSource"}),a(0),op(ICONST_1),new FieldInsnNode(PUTFIELD,BOSS,"unseenP0Rewarded","Z")));
    save(c);
    c=read("horror/Day21EndlessDirector");
    var secretTick=method(c,"tick");
    var pos=call(secretTick,"net/minecraft/entity/Entity","func_233580_cy_");
    secretTick.instructions.set(pos,hook("position",args("net/minecraft/entity/Entity")+ref("net/minecraft/util/math/BlockPos")));
    // Clone only the existing typed, live-entity query. Same world local in both methods.
    InsnList adopt=new InsnList();
    var query=call(secretTick,WORLD,"func_217482_a"); AbstractInsnNode q=query;
    for(int k=0;k<5;k++)q=q.getPrevious();
    if(!(q instanceof VarInsnNode v) || v.var!=1 || !(q.getNext() instanceof FieldInsnNode field) || !field.name.equals("THE_NOTHING"))throw new AssertionError();
    while(q!=query.getNext()){adopt.add(q.clone(new HashMap<>()));q=q.getNext();}
    LabelNode fresh=new LabelNode();
    adopt.add(code(a(2),hook("adopt",args("java/util/List",DATA)+"Z"),new JumpInsnNode(IFEQ,fresh),op(ICONST_1),op(IRETURN),fresh,frame(new Object[]{SERVER,WORLD,DATA})));
    method(c,"summon").instructions.insert(adopt);
    guard(method(c,"activateDay21"),code(a(0),new VarInsnNode(ILOAD,1),hook("canSecret",args(SERVER,"Z")+"Z")),SERVER,INTEGER);
    guard(method(c,"onNothingDefeated"),code(a(0),a(1),hook("validSecretVictory",args(SERVER,"java/util/UUID")+"Z")),SERVER,"java/util/UUID");
    save(c);
    c=read("horror/RitualManager");
    guard(method(c,"startNewGamePlus"),code(a(0),hook("nextCycle",args(SERVER)+"Z")),SERVER);
    guard(method(c,"triggerEnding"),code(a(0),hook("ending",args(SERVER)+"Z")),SERVER,"java/lang/String");
    save(c);
 }
 static void farm()throws Exception{
    var c=read("horror/TwentyDayChronicleDirector");
    var m=method(c,"vanishNearbyWildAnimals");
    // Run alongside the existing particle/sound cue, after checking that animals were found.
    var sound=call(m,"net/minecraft/world/server/ServerWorld","func_184148_a");
    m.instructions.insert(sound,code(a(1),new IntInsnNode(BIPUSH,6),new IntInsnNode(BIPUSH,100),new LdcInsnNode(.55f),op(ICONST_2),
        stat(U+"network/ModNetworking","sendCinematicCue",args(PLAYER,"I","I","F","I")+"V")));
    save(c);
    c=read("client/ClientPacketHandlers");
    var enter=new InsnList();
    for(String f:List.of("cueType","durationTicks","auxMode"))enter.add(code(a(0),new FieldInsnNode(GETFIELD,CUE,f,"I")));
    enter.add(stat(FARM,"onCue","(III)V"));m=method(c,"handleCinematicCue");
    // Preserve the original null-packet guard, inserting just before the switch.
    for(var i:m.instructions)if(i instanceof FieldInsnNode f && f.name.equals("cueType")){
        m.instructions.insertBefore(i.getPrevious(),enter);break;
    }
    save(c);
    c=read("client/ClientHorrorEvents");
    m=method(c,"onClientTick");
    var get=call(m,"net/minecraft/client/Minecraft","func_71410_x");
    m.instructions.insert(get,code(op(DUP),stat(FARM,"tick","(Lnet/minecraft/client/Minecraft;)V")));
    method(c,"clearClientHorrorSession").instructions.insert(stat(FARM,"clearFarmIllusion","()V"));
    String desc="(Lnet/minecraftforge/client/event/RenderLivingEvent$Pre;)V";
    m=new MethodNode(ACC_PUBLIC|ACC_STATIC,"unseenP0RenderFarm",desc,null,null);
    m.visitAnnotation("Lnet/minecraftforge/eventbus/api/SubscribeEvent;",true).visitEnd();
    m.instructions.add(code(a(0),stat(FARM,"render",desc),op(RETURN)));
    c.methods.add(m);save(c);
 }
 public static void main(String[] args)throws Exception{
    out=Path.of(args[1]);
    try(ZipFile input=new ZipFile(args[0])){base=input;config();server();finale();farm();}
 }
}
