def stub(name, text):
    pkg,cls=name.rsplit('.',1)
    f=root/(name.replace('.','/')+'.java')
    f.parent.mkdir(parents=True,exist_ok=True)
    f.write_text('package '+pkg+';\n'+text+'\n',encoding='utf8')
def mc(name, text):stub('net.minecraft.'+name,text)
def create(folder):
    global root
    root=folder
    stub('javax.annotation.Nullable','public @interface Nullable {}')
    stub('net.minecraftforge.common.util.Constants','public class Constants { public static class NBT { public static final int TAG_ANY_NUMERIC=99,TAG_COMPOUND=10,TAG_LIST=9,TAG_LONG_ARRAY=12,TAG_STRING=8; }}')
    mc('world.storage.WorldSavedData','''import net.minecraft.nbt.CompoundNBT;
public abstract class WorldSavedData {
 public WorldSavedData(String name){} public void setDirty(){}
 public abstract void load(CompoundNBT t);public abstract CompoundNBT save(CompoundNBT t); }''')
    mc('util.ResourceLocation','public class ResourceLocation {final String s;public ResourceLocation(String n){s=n;} public static ResourceLocation tryParse(String s){return new ResourceLocation(s);} public String toString(){return s;}}')
    mc('util.RegistryKey','public class RegistryKey<T>{ResourceLocation s; public static <T> RegistryKey<T> create(RegistryKey<?> o,ResourceLocation s){RegistryKey<T> r=new RegistryKey<>();r.s=s;return r;}public ResourceLocation location(){return s;}}')
    mc('util.registry.Registry','public class Registry {public static final net.minecraft.util.RegistryKey<?> DIMENSION_REGISTRY=new net.minecraft.util.RegistryKey<>();}')
    mc('world.World','import net.minecraft.util.*; public class World {public static final RegistryKey<World> OVERWORLD=RegistryKey.create(null,new ResourceLocation("minecraft:overworld"));}')
    mc('world.server.ServerWorld','''import net.minecraft.server.MinecraftServer;public class ServerWorld extends net.minecraft.world.World {
    public MinecraftServer server; public MinecraftServer getServer(){return server;} public net.minecraft.world.storage.DimensionSavedDataManager getDataStorage(){return storage;} public final net.minecraft.world.storage.DimensionSavedDataManager storage=new net.minecraft.world.storage.DimensionSavedDataManager(); public net.minecraft.util.RegistryKey<net.minecraft.world.World> dimension(){return OVERWORLD;}public long time; public long getGameTime(){return time;}
    public <T> T computeIfAbsent(java.util.function.Supplier<T> make,String name){return make.get();} }''')
    mc('server.MinecraftServer','''import net.minecraft.world.server.ServerWorld; import net.minecraft.entity.player.ServerPlayerEntity;
public class MinecraftServer {
 public final ServerWorld world=new ServerWorld(); public MinecraftServer(){world.server=this;}public ServerWorld getLevel(net.minecraft.util.RegistryKey key){return world;} public final java.util.List<Runnable> tasks=new java.util.ArrayList<>();
 public final java.util.Map<java.util.UUID,ServerPlayerEntity> players=new java.util.HashMap<>();
 public void execute(Runnable r){tasks.add(r);} public net.minecraft.server.management.PlayerList getPlayerList(){return new net.minecraft.server.management.PlayerList(this);}
 public ServerPlayerEntity getPlayer(java.util.UUID id){return players.get(id);}
 public void drain(){for(Runnable r:tasks)r.run();tasks.clear();}}''')
    mc('entity.player.ServerPlayerEntity','''import net.minecraft.server.MinecraftServer;public class ServerPlayerEntity extends net.minecraft.entity.LivingEntity { public boolean isAlive(){return true;} public net.minecraft.nbt.CompoundNBT getPersistentData(){return new net.minecraft.nbt.CompoundNBT();} public void sendMessage(net.minecraft.util.text.ITextComponent msg,java.util.UUID id){}
 private final MinecraftServer server; private final java.util.UUID id=java.util.UUID.randomUUID();
 public ServerPlayerEntity(MinecraftServer s){server=s;s.players.put(id,this);} public java.util.UUID getUUID(){return id;}public MinecraftServer getServer(){return server;}}''')
    mc('util.math.BlockPos','''public class BlockPos {final int x,y,z;public BlockPos(int a,int b,int c){x=a;y=b;z=c;}
 public int getX(){return x;}public int getY(){return y;}public int getZ(){return z;}
 public BlockPos immutable(){return this;}public long asLong(){return ((long)x<<38)|(((long)z&67108863)<<12)|(y&4095);}
 public static BlockPos of(long k){return new BlockPos((int)(k>>38),(int)(k<<52>>52),(int)(k<<26>>38));}
 public boolean equals(Object o){return o instanceof BlockPos && ((BlockPos)o).asLong()==asLong();}
 public int hashCode(){return Long.hashCode(asLong());}}''')
    mc('nbt.LongArrayNBT','public class LongArrayNBT implements INBT {final long[] a;public LongArrayNBT(long[] a){this.a=a.clone();}}')
    mc('nbt.ListNBT','public class ListNBT extends java.util.ArrayList<Object> implements INBT {public CompoundNBT getCompound(int i){return (CompoundNBT)get(i);}public String getString(int i){return get(i).toString();}}')
    mc('nbt.StringNBT','public class StringNBT implements INBT {String s; public String toString(){return s;}public static StringNBT valueOf(String x){StringNBT a=new StringNBT();a.s=x;return a;}}')
    mc('nbt.NBTUtil','''import net.minecraft.util.math.BlockPos;public class NBTUtil{
 public static BlockPos readBlockPos(CompoundNBT c){return BlockPos.of(c.getLong("p"));}
 public static CompoundNBT writeBlockPos(BlockPos p){CompoundNBT c=new CompoundNBT();c.putLong("p",p.asLong());return c;}}''')
    getters=''
    for t,j,default in [('int','Int','0'),('long','Long','0L'),('float','Float','0F'),('double','Double','0D'),('boolean','Boolean','false'),('String','String','""'),('UUID','UUID','null')]:
        getters+='public void put%s(String k,%s v){m.put(k,v);} public %s get%s(String k){return (%s)m.getOrDefault(k,%s);}\n'%(j,t,t,j,t,default)
    mc('nbt.CompoundNBT','''import java.util.*; public class CompoundNBT implements INBT {
 private final Map<String,Object> m=new HashMap<>();
 public INBT put(String k,INBT v){return (INBT)m.put(k,v);}public boolean contains(String k){return m.containsKey(k);}
 public boolean contains(String k,int t){Object v=m.get(k);return t==99?v instanceof Number || v instanceof Boolean : t==4?v instanceof Long : v!=null;}
 public boolean hasUUID(String k){return m.get(k) instanceof UUID;}public long[] getLongArray(String k){return ((LongArrayNBT)m.get(k)).a.clone();}
 public ListNBT getList(String k,int t){return (ListNBT)m.get(k);} public CompoundNBT getCompound(String k){return (CompoundNBT)m.get(k);}
 '''+getters+'}')
    stub('com.theunseen.config.ModConfig','''public class ModConfig {
 public static boolean fast, enabled; public static boolean isFastMode(){return fast;}public static boolean isVoicechatIntegrationEnabled(){return enabled;} }''')
    stub('com.theunseen.TheUnseenMod','public class TheUnseenMod { public static final String MOD_ID="theunseen"; public static final org.apache.logging.log4j.Logger LOGGER=new org.apache.logging.log4j.Logger(){}; }')
    stub('com.theunseen.horror.VoiceNoiseDispatcher','''public class VoiceNoiseDispatcher {
 public static int events; public static void onPlayerVoiceDetected(net.minecraft.entity.player.ServerPlayerEntity p,double db,boolean scream){events++;} }''')
    stub('net.minecraftforge.fml.ModList','public class ModList {public static boolean loaded=true;public static ModList get(){return new ModList();}public boolean isLoaded(String id){return loaded;}}')
    def vc(n, text):stub('de.maxhenkel.voicechat.api.'+n,text)
    vc('ForgeVoicechatPlugin','@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) public @interface ForgeVoicechatPlugin {}')
    vc('VoicechatApi','public interface VoicechatApi { de.maxhenkel.voicechat.api.opus.OpusDecoder createDecoder(); }')
    vc('VoicechatPlugin','public interface VoicechatPlugin {String getPluginId();void initialize(VoicechatApi a); void registerEvents(de.maxhenkel.voicechat.api.events.EventRegistration e);}')
    vc('VoicechatConnection','public interface VoicechatConnection { ServerPlayer getPlayer(); }')
    vc('opus.OpusDecoder','public interface OpusDecoder {boolean isClosed();short[] decode(byte[] a);void close();}')
    vc('packets.MicrophonePacket','public interface MicrophonePacket extends Packet {boolean isWhispering();byte[] getOpusEncodedData();}')
    vc('events.MicrophonePacketEvent','public interface MicrophonePacketEvent {de.maxhenkel.voicechat.api.VoicechatConnection getSenderConnection();de.maxhenkel.voicechat.api.packets.Packet getPacket();}')
    vc('events.PlayerDisconnectedEvent','public interface PlayerDisconnectedEvent {java.util.UUID getPlayerUuid();}')
    vc('events.VoicechatServerStoppedEvent','public interface VoicechatServerStoppedEvent {}')
    vc('events.EventBus','''import java.util.*;import java.util.function.*;
public class EventBus implements EventRegistration {
 final Map<Class<?>,Consumer<?>> map=new HashMap<>();
 public <T> void registerEvent(Class<T> c,Consumer<T> fn){map.put(c,fn);}
 @SuppressWarnings("unchecked") public <T> void fire(Class<T> type,T e){((Consumer<T>)map.get(type)).accept(e);} }''')
    vc('events.EventRegistration','public interface EventRegistration {<T> void registerEvent(Class<T> c,java.util.function.Consumer<T> fn);}')
    vc('ServerPlayer','public interface ServerPlayer {Object getPlayer();}')
    vc('packets.Packet','public interface Packet {}')
    stub('org.apache.logging.log4j.Logger','public interface Logger {default void info(String m){} default void warn(String m,Object a,Object b){}}')
    mc('server.management.PlayerList','import net.minecraft.entity.player.ServerPlayerEntity;public class PlayerList {net.minecraft.server.MinecraftServer s; public PlayerList(net.minecraft.server.MinecraftServer s){this.s=s;}public ServerPlayerEntity getPlayer(java.util.UUID id){return s.players.get(id);} public java.util.List<ServerPlayerEntity> getPlayers(){return new java.util.ArrayList<>(s.players.values());}}')
    mc('nbt.INBT','public interface INBT{}')
    mc('world.storage.DimensionSavedDataManager','public class DimensionSavedDataManager { WorldSavedData data; public <T extends WorldSavedData> T computeIfAbsent(java.util.function.Supplier<T> make,String name){if(data==null)data=make.get();return (T)data;}}')
    mc("entity.Entity","public class Entity {public boolean nightmare;private final java.util.UUID id=java.util.UUID.randomUUID();public java.util.UUID getUUID(){return id;} public net.minecraft.util.math.BlockPos blockPosition(){return new net.minecraft.util.math.BlockPos(44,72,48);}}")
    mc("item.ItemStack","public class ItemStack{}")
    mc("util.IItemProvider","public interface IItemProvider{}")
    mc("item.Item","public class Item implements net.minecraft.util.IItemProvider{}")
    mc("util.Hand","public enum Hand {MAIN_HAND,OFF_HAND}")
    stub("net.minecraftforge.api.distmarker.Dist","public enum Dist {CLIENT, DEDICATED_SERVER}")
    mc("entity.LivingEntity","public class LivingEntity extends Entity{}")
    mc("entity.passive.AnimalEntity","""public class AnimalEntity extends net.minecraft.entity.LivingEntity {
        public boolean named;final int id;public AnimalEntity(int i){id=i;}
        public boolean hasCustomName(){return named;}public boolean isAlive(){return true;}
        public int getId(){return id;}}""")
    mc("entity.passive.TameableEntity","public class TameableEntity extends AnimalEntity {public TameableEntity(int id){super(id);}}")
    mc("entity.passive.horse.AbstractHorseEntity","public class AbstractHorseEntity extends net.minecraft.entity.passive.AnimalEntity {public AbstractHorseEntity(int id){super(id);}}")
    mc("util.math.AxisAlignedBB","public class AxisAlignedBB {public AxisAlignedBB inflate(double d){return this;}}")
    mc("client.entity.player.ClientPlayerEntity","import net.minecraft.util.math.AxisAlignedBB;public class ClientPlayerEntity{public AxisAlignedBB getBoundingBox(){return new AxisAlignedBB();}}")
    mc("client.Minecraft","""import net.minecraft.client.world.ClientWorld;import net.minecraft.client.entity.player.ClientPlayerEntity;
        public class Minecraft {static final Minecraft INSTANCE=new Minecraft();public ClientWorld level=new ClientWorld();
        public ClientPlayerEntity player=new ClientPlayerEntity();public boolean paused;
        public static Minecraft getInstance(){return INSTANCE;}public boolean isPaused(){return paused;}}""")
    mc("client.world.ClientWorld","""import net.minecraft.entity.passive.AnimalEntity;
        public class ClientWorld {
        public final java.util.List<AnimalEntity> animals=new java.util.ArrayList<>();
        public java.util.List<AnimalEntity> getEntitiesOfClass(Class<AnimalEntity> cls,net.minecraft.util.math.AxisAlignedBB area,java.util.function.Predicate<AnimalEntity> p){
        java.util.List<AnimalEntity> found=new java.util.ArrayList<>();for(AnimalEntity a:animals)if(p.test(a))found.add(a);return found;}
        public net.minecraft.entity.Entity getEntity(int id){for(AnimalEntity a:animals)if(a.getId()==id)return a;return null;}}""")
    stub('net.minecraftforge.client.event.RenderLivingEvent','''import net.minecraft.entity.LivingEntity;public class RenderLivingEvent<T extends LivingEntity,M> {
        public T entity; public boolean canceled; public T getEntity(){return entity;}public void setCanceled(boolean b){canceled=b;}
        public static class Pre<T extends LivingEntity,M> extends RenderLivingEvent<T,M>{}}''')
    stub('com.theunseen.client.ClientHorrorState','public class ClientHorrorState {static int absoluteSilenceTicks; static float absoluteSilenceStrength;}')
    stub('com.theunseen.init.ModGameRules','public class ModGameRules { public static boolean running; public static boolean isCountdownEnabled(net.minecraft.world.World w){return running;}}')
    stub('com.theunseen.horror.HorrorEventHandler','public class HorrorEventHandler { public static void syncAllPlayers(net.minecraft.server.MinecraftServer s){} }')
    stub('com.theunseen.dimension.NightmareRealmManager','''import net.minecraft.world.World;
    import net.minecraft.entity.player.ServerPlayerEntity;
    public class NightmareRealmManager {
     public static boolean fail;
     public static final net.minecraft.util.RegistryKey<World> NIGHTMARE_REALM=new net.minecraft.util.RegistryKey<>();
     public static boolean isInNightmareRealm(net.minecraft.entity.Entity p){return p.nightmare;}
     public static ServerPlayerEntity returnPlayerFromSavedPosition(net.minecraft.server.MinecraftServer s,ServerPlayerEntity p, com.theunseen.data.HorrorWorldData.SavedReturnPosition pos){
         if(fail)return null;p.nightmare=false;return p;}
    }''')
    mc('util.text.ITextComponent','public interface ITextComponent{}')
    mc('util.text.TranslationTextComponent','public class TranslationTextComponent implements ITextComponent {public TranslationTextComponent(String k,Object...v){} public TranslationTextComponent(String k){}}')
    mc('command.CommandSource','''import net.minecraft.entity.player.ServerPlayerEntity;import net.minecraft.util.text.ITextComponent;
       public class CommandSource {public ServerPlayerEntity p;public net.minecraft.server.MinecraftServer getServer(){return p.getServer();}
       public ServerPlayerEntity getPlayerOrException(){return p;}
       public void sendSuccess(ITextComponent msg,boolean b){} public void sendFailure(ITextComponent msg){} }''')
    mc('command.Commands','import com.mojang.brigadier.builder.LiteralArgumentBuilder;public class Commands {public static LiteralArgumentBuilder<CommandSource> literal(String name){return new LiteralArgumentBuilder<>();}}')
    def br(n,s):stub("com.mojang.brigadier."+n,s)
    br("Command","public interface Command<S>{int run(com.mojang.brigadier.context.CommandContext<S> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException;}")
    br("context.CommandContext","public class CommandContext<S>{public S source; public int day;public S getSource(){return source;}}")
    br("builder.ArgumentBuilder","""public class ArgumentBuilder<S,T extends ArgumentBuilder<S,T>>{
        public T executes(com.mojang.brigadier.Command<S> a){return (T)this;}public T then(ArgumentBuilder<S,?> a){return (T)this;} }""")
    br("builder.LiteralArgumentBuilder","public class LiteralArgumentBuilder<S> extends ArgumentBuilder<S,LiteralArgumentBuilder<S>>{}")
    br("tree.LiteralCommandNode","public class LiteralCommandNode<S>{}")
    br("exceptions.CommandSyntaxException","public class CommandSyntaxException extends Exception{}")
    br("arguments.IntegerArgumentType","public class IntegerArgumentType{ public static int getInteger(com.mojang.brigadier.context.CommandContext<?> c,String name){return c.day;} }")
    br("CommandDispatcher","""public class CommandDispatcher<S> {public com.mojang.brigadier.tree.LiteralCommandNode<S> register(com.mojang.brigadier.builder.LiteralArgumentBuilder<S> a){return null;}}""")
