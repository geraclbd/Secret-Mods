package com.theunseen.mixin.client;
import com.theunseen.client.nightfall.anim.ClientMotion;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PlayerModel.class,priority=810,remap=false)
public abstract class MotionPlayerMixin {
    @Inject(method="func_225597_a_(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("HEAD"),remap=false)
    private void theunseen$reset(LivingEntity e,float s,float v,float age,float yaw,float pitch,CallbackInfo ci){
        ((PlayerModel<?>)(Object)this).field_78115_e.field_78808_h=0;
    }
    @Inject(method="func_225597_a_(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"),remap=false)
    private void theunseen$move(LivingEntity e,float s,float v,float age,float yaw,float pitch,CallbackInfo ci){
        ClientMotion.apply((PlayerModel<?>)(Object)this,e,s,v,age);
    }
}
