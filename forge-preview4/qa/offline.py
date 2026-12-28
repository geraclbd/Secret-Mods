"""Headless unit harness, Python 3.9+ / JDK 17+. All doubles live in a temporary directory.
Tests the actual selected source classes, not Forge linkage, networking or real NBT files.
"""
import pathlib, subprocess, sys, tempfile, shutil
P=pathlib.Path
here=P(__file__).resolve().parent
project=P(sys.argv[1]).resolve() if len(sys.argv)>1 else here.parent
src=project/'src/main/java/com/theunseen'
def stub(name, text):
    pkg,cls=name.rsplit('.',1)
    f=root/(name.replace('.','/')+'.java')
    f.parent.mkdir(parents=True,exist_ok=True)
    f.write_text('package '+pkg+';\n'+text+'\n',encoding='utf8')
def mc(name, text):stub('net.minecraft.'+name,text)
def compile_java(files,extra):
    compiler=['javac'] if shutil.which('javac') else ['java','-m','jdk.compiler/com.sun.tools.javac.Main']
    subprocess.run(compiler+['-proc:none','-encoding','UTF-8','-d',str(root)]+extra+[str(f) for f in files],check=True)
def run(main,*args):
    subprocess.run(['java','-ea','-cp',str(root),main,*args],check=True)
def fixtures():
    stub('javax.annotation.Nullable','public @interface Nullable {}')
    stub('net.minecraftforge.common.util.Constants','public class Constants { public static class NBT { public static final int TAG_ANY_NUMERIC=99,TAG_COMPOUND=10,TAG_LIST=9,TAG_LONG_ARRAY=12,TAG_STRING=8; }}')
    mc('world.storage.WorldSavedData','''import net.minecraft.nbt.CompoundNBT;
public abstract class WorldSavedData {
 public WorldSavedData(String name){} public void setDirty(){}
 public abstract void load(CompoundNBT t);public abstract CompoundNBT save(CompoundNBT t); }''')
    mc('util.ResourceLocation','public class ResourceLocation {final String s;public ResourceLocation(String n){s=n;} public static ResourceLocation tryParse(String s){return new ResourceLocation(s);} public String toString(){return s;}}')
    mc('util.RegistryKey','public class RegistryKey<T>{ResourceLocation s; public static <T> RegistryKey<T> create(Object o,ResourceLocation s){RegistryKey<T> r=new RegistryKey<>();r.s=s;return r;}public ResourceLocation location(){return s;}}')
    mc('util.registry.Registry','public class Registry {public static final Object DIMENSION_REGISTRY=new Object();}')
    mc('world.World','import net.minecraft.util.*; public class World {public static final RegistryKey<World> OVERWORLD=RegistryKey.create(null,new ResourceLocation("minecraft:overworld"));}')
    mc('world.server.ServerWorld','''import net.minecraft.server.MinecraftServer;public class ServerWorld extends net.minecraft.world.World {
    public MinecraftServer getServer(){throw new UnsupportedOperationException();} public ServerWorld getDataStorage(){return this;}
    public <T> T computeIfAbsent(java.util.function.Supplier<T> make,String name){return make.get();} }''')
    mc('server.MinecraftServer','''import net.minecraft.world.server.ServerWorld; import net.minecraft.entity.player.ServerPlayerEntity;
public class MinecraftServer {
 public ServerWorld getLevel(Object key){return null;} public final java.util.List<Runnable> tasks=new java.util.ArrayList<>();
 public final java.util.Map<java.util.UUID,ServerPlayerEntity> players=new java.util.HashMap<>();
 public void execute(Runnable r){tasks.add(r);} public MinecraftServer getPlayerList(){return this;}
 public ServerPlayerEntity getPlayer(java.util.UUID id){return players.get(id);}
 public void drain(){for(Runnable r:tasks)r.run();tasks.clear();}}''')
    mc('entity.player.ServerPlayerEntity','''import net.minecraft.server.MinecraftServer;public class ServerPlayerEntity {
 private final MinecraftServer server; private final java.util.UUID id=java.util.UUID.randomUUID();
 public ServerPlayerEntity(MinecraftServer s){server=s;s.players.put(id,this);} public java.util.UUID getUUID(){return id;}public MinecraftServer getServer(){return server;}}''')
    mc('util.math.BlockPos','''public class BlockPos {final int x,y,z;public BlockPos(int a,int b,int c){x=a;y=b;z=c;}
 public int getX(){return x;}public int getY(){return y;}public int getZ(){return z;}
 public BlockPos immutable(){return this;}public long asLong(){return ((long)x<<38)|(((long)z&67108863)<<12)|(y&4095);}
 public static BlockPos of(long k){return new BlockPos((int)(k>>38),(int)(k<<52>>52),(int)(k<<26>>38));}
 public boolean equals(Object o){return o instanceof BlockPos && ((BlockPos)o).asLong()==asLong();}
 public int hashCode(){return Long.hashCode(asLong());}}''')
    mc('nbt.LongArrayNBT','public class LongArrayNBT {final long[] a;public LongArrayNBT(long[] a){this.a=a.clone();}}')
    mc('nbt.ListNBT','public class ListNBT extends java.util.ArrayList<Object>{public CompoundNBT getCompound(int i){return (CompoundNBT)get(i);}public String getString(int i){return (String)get(i);}}')
    mc('nbt.StringNBT','public class StringNBT {public static String valueOf(String x){return x;}}')
    mc('nbt.NBTUtil','''import net.minecraft.util.math.BlockPos;public class NBTUtil{
 public static BlockPos readBlockPos(CompoundNBT c){return BlockPos.of(c.getLong("p"));}
 public static CompoundNBT writeBlockPos(BlockPos p){CompoundNBT c=new CompoundNBT();c.putLong("p",p.asLong());return c;}}''')
    getters=''
    for t,j,default in [('int','Int','0'),('long','Long','0L'),('float','Float','0F'),('double','Double','0D'),('boolean','Boolean','false'),('String','String','""'),('UUID','UUID','null')]:
        getters+='public void put%s(String k,%s v){m.put(k,v);} public %s get%s(String k){return (%s)m.getOrDefault(k,%s);}\n'%(j,t,t,j,t,default)
    mc('nbt.CompoundNBT','''import java.util.*; public class CompoundNBT {
 private final Map<String,Object> m=new HashMap<>();
 public void put(String k,Object v){m.put(k,v);}public boolean contains(String k){return m.containsKey(k);}
 public boolean contains(String k,int t){Object v=m.get(k);return t==99?v instanceof Number || v instanceof Boolean : t==4?v instanceof Long : v!=null;}
 public boolean hasUUID(String k){return m.get(k) instanceof UUID;}public long[] getLongArray(String k){return ((LongArrayNBT)m.get(k)).a.clone();}
 public ListNBT getList(String k,int t){return (ListNBT)m.get(k);} public CompoundNBT getCompound(String k){return (CompoundNBT)m.get(k);}
 '''+getters+'}')
    stub('com.theunseen.config.ModConfig','''public class ModConfig {
 public static boolean fast, enabled; public static boolean isFastMode(){return fast;}public static boolean isVoicechatIntegrationEnabled(){return enabled;} }''')
    stub('com.theunseen.TheUnseenMod','public class TheUnseenMod { public static final String MOD_ID="theunseen"; public static final TheUnseenMod LOGGER=new TheUnseenMod(); public void info(String m){} public void warn(String m,Object... args){} }')
    stub('com.theunseen.horror.VoiceNoiseDispatcher','''public class VoiceNoiseDispatcher {
 public static int events; public static void onPlayerVoiceDetected(net.minecraft.entity.player.ServerPlayerEntity p,double db,boolean scream){events++;} }''')
    stub('net.minecraftforge.fml.ModList','public class ModList {public static boolean loaded=true;public static ModList get(){return new ModList();}public boolean isLoaded(String id){return loaded;}}')
    def vc(n, text):stub('de.maxhenkel.voicechat.api.'+n,text)
    vc('ForgeVoicechatPlugin','public @interface ForgeVoicechatPlugin {}')
    vc('VoicechatApi','public interface VoicechatApi { de.maxhenkel.voicechat.api.opus.OpusDecoder createDecoder(); }')
    vc('VoicechatPlugin','public interface VoicechatPlugin {String getPluginId();void initialize(VoicechatApi a); void registerEvents(de.maxhenkel.voicechat.api.events.EventRegistration e);}')
    vc('VoicechatConnection','public interface VoicechatConnection { Identity getPlayer();interface Identity {Object getPlayer();} }')
    vc('opus.OpusDecoder','public interface OpusDecoder {boolean isClosed();short[] decode(byte[] a);void close();}')
    vc('packets.MicrophonePacket','public interface MicrophonePacket {boolean isWhispering();byte[] getOpusEncodedData();}')
    vc('events.MicrophonePacketEvent','public interface MicrophonePacketEvent {de.maxhenkel.voicechat.api.VoicechatConnection getSenderConnection();de.maxhenkel.voicechat.api.packets.MicrophonePacket getPacket();}')
    vc('events.PlayerDisconnectedEvent','public interface PlayerDisconnectedEvent {java.util.UUID getPlayerUuid();}')
    vc('events.VoicechatServerStoppedEvent','public interface VoicechatServerStoppedEvent {}')
    vc('events.EventRegistration','''import java.util.*;import java.util.function.*;
public class EventRegistration {
 final Map<Class<?>,Consumer<?>> map=new HashMap<>();
 public <T> void registerEvent(Class<T> c,Consumer<T> fn){map.put(c,fn);}
 @SuppressWarnings("unchecked") public <T> void fire(Class<T> type,T e){((Consumer<T>)map.get(type)).accept(e);} }''')
def farm_fixtures():
    stub('com.theunseen.client.ClientHorrorState','public class ClientHorrorState {static int absoluteSilenceTicks; static float absoluteSilenceStrength;}')
    mc('particles.ParticleTypes','public class ParticleTypes {public static final Object LARGE_SMOKE=new Object();}')
    mc('entity.LivingEntity','public class LivingEntity {}')
    mc('entity.passive.AnimalEntity','''public class AnimalEntity extends net.minecraft.entity.LivingEntity {
      public boolean named;final int id;public AnimalEntity(int i){id=i;}
      public boolean hasCustomName(){return named;}public boolean isAlive(){return true;}
      public double getX(){return 0;}public double getY(){return 0;}public double getZ(){return 0;}public int getId(){return id;}}''')
    mc('entity.passive.TameableEntity','public class TameableEntity extends AnimalEntity {public TameableEntity(int id){super(id);} public boolean isTame(){return true;}}')
    mc('client.Minecraft','''import net.minecraft.client.world.ClientWorld;public class Minecraft {
      static final Minecraft INSTANCE=new Minecraft(); public ClientWorld level=new ClientWorld();
      public Minecraft player=this;public boolean paused;
      public static Minecraft getInstance(){return INSTANCE;}public boolean isPaused(){return paused;}
      public Minecraft getBoundingBox(){return this;}public Object inflate(double d){return this;}}''')
    mc('client.world.ClientWorld','''import net.minecraft.entity.passive.AnimalEntity;
    public class ClientWorld {
      public int smoke; public final java.util.List<AnimalEntity> animals=new java.util.ArrayList<>();
      public java.util.List<AnimalEntity> getEntitiesOfClass(Class<AnimalEntity> cls,Object area,java.util.function.Predicate<AnimalEntity> p){
        java.util.List<AnimalEntity> found=new java.util.ArrayList<>();for(AnimalEntity a:animals)if(p.test(a))found.add(a);return found;}
      public AnimalEntity getEntity(int id){for(AnimalEntity a:animals)if(a.getId()==id)return a;return null;}
      public void addParticle(Object kind,double... params){smoke++;}}''')
with tempfile.TemporaryDirectory() as work:
    root=P(work)
    fixtures()
    compile_java([here/'ParseJava.java'],[])
    run('ParseJava',str(project/'src'))
    files=[src/'data/HorrorWorldData.java']
    after=(src/'data/CampaignRules.java').is_file()
    if after:
        farm_fixtures()
        files.extend([src/'data/CampaignRules.java',src/'client/FarmIllusion.java',here/'FarmCheck.java'])
    test='CampaignCheck' if after else 'LegacyCheck'
    files.extend((src/'compat/voicechat').glob('*.java'))
    files.extend([here/(test+'.java'),here/'FakeMic.java'])
    if after: files.extend([here/'VoiceCheck.java',here/'NoVoice.java'])
    compile_java(list(root.rglob('*.java'))+files,['-source','8','-target','8','-Xlint:-options'])
    for f in (root/'com/theunseen').rglob('*.class'):
        assert int.from_bytes(f.read_bytes()[6:8],'big')==52
    run(test)
    if after:
        run('com.theunseen.client.FarmCheck')
        run('VoiceCheck')
        shutil.rmtree(root/'de')
        run('NoVoice')
