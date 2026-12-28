package com.theunseen.motion;

import com.theunseen.init.ModSounds;
import com.theunseen.nightfall.grenade.*;
import net.minecraft.entity.player.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import java.util.IdentityHashMap;
import static com.theunseen.motion.MotionPacket.*;

/** One pending throw per player, owned by the logical server. */
@Mod.EventBusSubscriber(modid="theunseen")
public final class ThrowQueue {
    public static final int WINDUP=7, RECOVERY=9;
    static final IdentityHashMap<ServerPlayerEntity,ThrowQueue> pending=new IdentityHashMap<>();
    final World world;
    final NightfallGrenadeItem item;
    final Hand hand;
    final ItemStack stack;
    final int start,slot,detail;
    ThrowQueue(ServerPlayerEntity p, Hand hand, ItemStack stack){
        this.world=p.field_70170_p; this.stack=stack; this.item=(NightfallGrenadeItem)stack.func_77973_b();
        this.hand=hand; start=p.field_70173_aa; slot=p.field_71071_by.field_70461_c;
        detail=item.type.ordinal()*2+(hand==Hand.OFF_HAND?1:0);
    }
    boolean valid(ServerPlayerEntity p){
        return p.field_70170_p==world && p.func_70089_S() && !p.func_175149_v() && !p.func_70608_bn()
                && p.func_184586_b(hand)==stack && !stack.func_190926_b() && stack.func_77973_b()==item
                && (hand==Hand.OFF_HAND||slot==p.field_71071_by.field_70461_c)
                && !p.func_184811_cZ().func_185141_a(item);
    }
    public static ActionResult<ItemStack> use(World world, PlayerEntity owner, Hand hand){
        ItemStack stack=owner.func_184586_b(hand);
        if(world.field_72995_K)return ActionResult.func_226249_b_(stack);
        if(!(owner instanceof ServerPlayerEntity) || !(stack.func_77973_b() instanceof NightfallGrenadeItem))
            return ActionResult.func_226251_d_(stack);
        ServerPlayerEntity p=(ServerPlayerEntity)owner;
        if(!pending.containsKey(p)){
            ThrowQueue q=new ThrowQueue(p,hand,stack);
            if(!q.valid(p))return ActionResult.func_226251_d_(stack);
            pending.put(p,q);
            grenade(p,WIND,q.detail);
            world.func_184148_a(null,p.func_226277_ct_(),p.func_226278_cu_()+1.4,p.func_226281_cx_(),
                ModSounds.GRENADE_PIN.get(),SoundCategory.PLAYERS,1f,1f);
        }
        return ActionResult.func_226249_b_(stack);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)event.player;
        ThrowQueue q=pending.get(p); if(q==null)return;
        int elapsed=p.field_70173_aa-q.start;
        if(elapsed<0||elapsed>WINDUP+1||!q.valid(p)){
            pending.remove(p);grenade(p,CANCEL,q.detail);return;
        }
        if(elapsed<WINDUP)return;
        pending.remove(p);
        NightfallGrenadeEntity entity=new NightfallGrenadeEntity(q.world,p,q.item.type);
        entity.func_234612_a_(p,p.field_70125_A,p.field_70177_z,0,1.15f,1);
        if(!q.world.func_217376_c(entity)){grenade(p,CANCEL,q.detail);return;}
        if(!p.func_184812_l_())q.stack.func_190918_g(1);
        p.func_184811_cZ().func_185145_a(q.item,24);
        grenade(p,RELEASE,q.detail);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getPlayer() instanceof ServerPlayerEntity)pending.remove(e.getPlayer());}
    @SubscribeEvent public static void travel(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getPlayer() instanceof ServerPlayerEntity)pending.remove(e.getPlayer());}
    @SubscribeEvent public static void respawn(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayerEntity)pending.remove(e.getOriginal());}
    @SubscribeEvent public static void stop(FMLServerStoppedEvent e){pending.clear();}
}
