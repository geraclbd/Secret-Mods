package com.theunseen.mixin.client;
import com.theunseen.client.nightfall.anim.ClientMotion;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HandSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=HeldItemLayer.class,priority=820,remap=false)
public abstract class MotionHeldMixin {
    @Inject(method="func_229135_a_",at=@At("HEAD"),cancellable=true,remap=false)
    private void theunseen$release(LivingEntity e,ItemStack stack,TransformType type,HandSide h,MatrixStack ms,IRenderTypeBuffer buffer,int light,CallbackInfo ci){
        if(ClientMotion.hide(e,stack,h))ci.cancel();
    }
}
