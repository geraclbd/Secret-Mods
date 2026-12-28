package com.theunseen.horror;

import net.minecraft.item.*;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.entity.MobEntity;

// A torch-sized camera mounted on a redstone lamp. Coordinates travel with the monitor.
public class FieldMonitor extends Item {
    public FieldMonitor(Properties p){super(p);}
    public ActionResultType useOn(ItemUseContext c){
        World w=c.getLevel(); BlockPos lamp=c.getClickedPos();
        if(c.getPlayer()==null || !w.getBlockState(lamp).is(Blocks.REDSTONE_LAMP))return ActionResultType.PASS;
        if(!w.isClientSide){
            CompoundNBT t=c.getItemInHand().getOrCreateTag();
            t.putLong("Mount",lamp.asLong()); t.putString("World",w.dimension().location().toString());
            t.putInt("Face",c.getClickedFace().get3DDataValue());t.remove("Motion");
            c.getPlayer().displayClientMessage(new TranslationTextComponent("nightfall.link"),true);
        }
        return ActionResultType.SUCCESS;
    }
    public static BlockPos lens(World w,CompoundNBT t){
        if(t==null||!t.contains("Mount")||!w.dimension().location().toString().equals(t.getString("World")))return null;
        BlockPos lamp=BlockPos.of(t.getLong("Mount"));
        if(!w.isLoaded(lamp)||!w.getBlockState(lamp).is(Blocks.REDSTONE_LAMP))return null;
        BlockPos pos=lamp.relative(Direction.from3DDataValue(t.getInt("Face")));
        return w.isLoaded(pos)&&w.isEmptyBlock(pos)?pos:null;
    }
    public static void poll(ServerPlayerEntity p,long now){
        ItemStack item=p.getMainHandItem();if(!(item.getItem() instanceof FieldMonitor))item=p.getOffhandItem();
        if(!(item.getItem() instanceof FieldMonitor))return;
        CompoundNBT t=item.getTag();BlockPos a=lens(p.level,t);
        if(a==null || p.distanceToSqr(a.getX(),a.getY(),a.getZ())>4096){
            if(t!=null && t.getBoolean("Motion"))t.remove("Motion");
            return;
        }
        boolean alarm=!p.level.getEntitiesOfClass(MobEntity.class,new AxisAlignedBB(a).inflate(8),m->m.isAlive()&&!RememberDirector.profile(m).isEmpty() && m.getDeltaMovement().lengthSqr()>.002).isEmpty();
        if(alarm && (!t.getBoolean("Motion")||now%120==0))p.displayClientMessage(new TranslationTextComponent("nightfall.motion"),true);
        if(alarm!=t.getBoolean("Motion"))t.putBoolean("Motion",alarm);
    }
    public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand hand){
        ItemStack stack=p.getItemInHand(hand);
        if(w.isClientSide)net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->com.theunseen.client.FieldDisplay.capture(stack));
        return ActionResult.success(stack);
    }
}
