package com.theunseen.client.nightfall.anim;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.item.EclipseBladeItem;
import com.theunseen.item.FrenziedScytheItem;
import com.theunseen.nightfall.grenade.NightfallGrenadeItem;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderHandEvent;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;

public final class HandMotion {
    private HandMotion(){}
    public static void third(ItemStack stack,TransformType type,AbstractNightfallWeaponModel m,MatrixStack mat){
        if(type!=TransformType.THIRD_PERSON_RIGHT_HAND && type!=TransformType.THIRD_PERSON_LEFT_HAND)return;
        Minecraft mc=Minecraft.func_71410_x();
        ClientPlayerEntity player=mc.field_71439_g;
        if(player==null||stack!=player.func_184614_ca())return;
        solve(player,stack,m,mc.func_184121_ak());
        mat.func_227863_a_(Vector3f.field_229179_b_.func_229187_a_(POSE.rootRx*.52f));
        mat.func_227863_a_(Vector3f.field_229183_f_.func_229187_a_(POSE.rootRz*.47f));
    }
    public static void extra(RenderHandEvent e){
        Minecraft mc=Minecraft.func_71410_x();
        ClientPlayerEntity player=mc.field_71439_g;
        if(player==null||player.func_184614_ca().func_77973_b() instanceof NightfallWeaponItem)return;
        ItemStack stack=e.getItemStack();
        if(stack==null||stack.func_190926_b())return;
        Item item=stack.func_77973_b();
        boolean scythe=item instanceof FrenziedScytheItem;
        boolean grenade=item instanceof NightfallGrenadeItem;
        if(!grenade&&!scythe&&!(item instanceof EclipseBladeItem))return;
        boolean right=(e.getHand()==Hand.MAIN_HAND)==(player.func_184591_cq()==HandSide.RIGHT);
        float side=right?1:-1;
        float t=clamp(e.getSwingProgress()),lower=clamp(e.getEquipProgress());
        float time=player.field_70173_aa+e.getPartialTicks();
        float wind=arc(t,0,.24f,.24f,.45f);
        float cut=arc(t,.215f,scythe?.56f:.41f,.59f,1);
        float recoil=arc(t,.49f,.69f,.7f,1);
        float x=.44f,y=-.36f+.007f*sin(time*.115f)-.58f*lower,z=-.73f;
        float pitch=-31*lower,yaw=0,roll=-3+sin(time*.092f)*.9f;
        if(grenade){
            int kind=((NightfallGrenadeItem)item).type.ordinal();
            float mass=kind==4||kind==6?1.17f:kind==1?.86f:1;
            float throwTime=.39f+.09f*(mass-1);
            float lift=arc(t,0,.19f,.245f,.41f);
            float fling=arc(t,.17f,throwTime,.475f,.87f);
            float loop=sin(Math.PI*t)*sin(Math.PI*t);
            x+=.073f*lift-.17f*fling+.03f*loop;
            y+=.22f*lift+.094f*fling-.074f*recoil;
            z+=.132f*lift-.31f*fling;
            pitch+=31*lift*mass-57*fling+9*recoil;
            yaw+=-19*lift+26*fling*mass;
            roll+=lift*(21+2*kind)-fling*19+recoil*9;
        }else if(scythe){
            x+=.14f*wind-.56f*cut-.11f*recoil;y+=.058f*wind-.14f*cut+.052f*recoil;
            z+=.071f*wind-.19f*cut;
            pitch+=27*wind-39*cut+10*recoil;
            yaw+=-31*wind+69*cut-11*recoil;roll+=34*wind-77*cut-9*recoil;
        }else{
            float plunge=arc(t,.29f,.426f,.45f,.69f);
            x+=.071f*wind-.38f*cut;y+=.21f*wind-.104f*cut-.058f*recoil;
            z+=.08f*wind-.16f*cut-.12f*plunge;
            pitch+=31*wind-41*cut-12*plunge+7*recoil;
            yaw+=-19*wind+32*cut;roll+=14*wind-61*cut+15*recoil;
        }
        MatrixStack mat=e.getMatrixStack();
        mat.func_227860_a_();
        try{
            mat.func_227861_a_(x*side,y,z);
            mat.func_227863_a_(Vector3f.field_229181_d_.func_229187_a_(yaw*side));
            mat.func_227863_a_(Vector3f.field_229179_b_.func_229187_a_(pitch));
            mat.func_227863_a_(Vector3f.field_229183_f_.func_229187_a_(roll*side));
            mc.func_175599_af().func_229110_a_(stack,right?TransformType.FIRST_PERSON_RIGHT_HAND:TransformType.FIRST_PERSON_LEFT_HAND,
                e.getLight(),OverlayTexture.field_229196_a_,mat,e.getBuffers());
            e.setCanceled(true);
        }finally{mat.func_227865_b_();}
    }
}
