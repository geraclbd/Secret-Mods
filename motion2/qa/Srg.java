import java.nio.file.*;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.commons.*;

// Small, closed mapping for just these sources. Never remap the input mod.
public class Srg extends Remapper {
 static final Map<String,String> names=new HashMap<>();
 static {
    String pairs="""
    load 76184_a save 189551_b setDirty 76185_a
    readBlockPos 186861_c writeBlockPos 186859_a
    getList 150295_c hasUUID 186855_b putUUID 186854_a getUUID 186857_a getLongArray 197645_o put 218657_a
    putBoolean 74757_a getBoolean 74767_n putInt 74768_a getInt 74762_e putLong 74772_a getLong 74763_f
    getFloat 74760_g putFloat 74776_a getDouble 74769_h putDouble 74780_a getString 74779_i putString 74778_a
    getCompound 74775_l valueOf 229705_a_ location 240901_a_ create 240903_a_ tryParse 208304_a
    getX 177958_n getZ 177952_p immutable 185334_h asLong 218275_a of 218283_e
    getServer 73046_m getLevel 71218_a getDataStorage 217481_x computeIfAbsent 215752_a
    getPlayerList 184103_al getPlayer 177451_a getPlayers 181057_v getGameTime 82737_E
    blockPosition 233580_cy_ dimension 234923_W_ sendMessage 145747_a isAlive 70089_S getId 145782_y hasCustomName 145818_k_ getInstance 71410_x isPaused 147113_T
    getBoundingBox 174813_aQ inflate 186662_g getEntitiesOfClass 175647_a getEntity 73045_a
    getPlayerOrException 197035_h sendSuccess 197030_a sendFailure 197021_a literal 197057_a
    """;
    String[] tokens=pairs.trim().split("\\s+");
    for(int i=0;i<tokens.length;i+=2)names.put(tokens[i],"func_"+tokens[i+1]);
 }
 public String mapMethodName(String owner,String name,String desc){
    if(owner.equals("com/theunseen/data/HorrorWorldData") && Set.of("load","save","setDirty").contains(name))return names.get(name);
    if(!owner.startsWith("net/minecraft/"))return name;
    if(name.equals("contains"))return desc.equals("(Ljava/lang/String;)Z")?"func_74764_b":"func_150297_b";
    if(owner.endsWith("/ListNBT")){
       if(name.equals("getString"))return "func_150307_f";
       if(name.equals("getCompound"))return "func_150305_b";
    }
    if(name.equals("getUUID") && desc.startsWith("()"))return "func_110124_au";
    if(name.equals("getServer")&&owner.endsWith("/ServerPlayerEntity"))return "func_184102_h";
    if(name.equals("getServer")&&owner.endsWith("/CommandSource"))return "func_197028_i";
    return names.getOrDefault(name,name);
 }
 public String mapFieldName(String owner,String name,String desc){
    if(!owner.startsWith("net/minecraft/"))return name;
    return switch(name){
    case "OVERWORLD" -> "field_234918_g_";
    case "DIMENSION_REGISTRY" -> "field_239699_ae_";
    case "level" -> "field_71441_e";
    case "player" -> "field_71439_g";
    default -> name;};
 }
 public static void main(String[] args)throws Exception{
    for(Path p:Files.walk(Path.of(args[0])).filter(p->p.toString().endsWith(".class")).toList()){
       ClassReader cr=new ClassReader(Files.readAllBytes(p)); ClassWriter cw=new ClassWriter(0);
       cr.accept(new ClassRemapper(cw,new Srg()),0);
       Files.write(p,cw.toByteArray());
    }
 }
}
