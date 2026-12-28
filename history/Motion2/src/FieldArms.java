package com.theunseen.client.nightfall.anim;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.nightfall.armor.NightfallArmorItem;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.util.*;
import net.minecraft.util.math.vector.Vector3f;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;

public final class FieldArms {
    static final ResourceLocation[] armor=new ResourceLocation[4];
    static final ModelRenderer[] glove=new ModelRenderer[2];
    static void box(ModelRenderer part,int mat,float x,float y,float z,float w,float h,float d){
        AbstractNightfallWeaponModel.addBox(part,1+(mat%4)*64,73+(mat/4)*40,x,y,z,w,h,d);
    }
    static void prepare(){
        for(int i=0;i<4;i++)armor[i]=new ResourceLocation("theunseen","textures/models/armor/nightfall_mk"+(i+1)+"_layer_1.png");
        for(int h=0;h<2;h++){
            ModelRenderer r=glove[h]=new ModelRenderer(256,256,0,0);
            box(r,7,-1.85f,-12.1f,-1.8f,3.7f,9.1f,3.6f);
            box(r,2,-2.03f,-8.65f,-1.99f,4.06f,4.24f,3.98f);
            box(r,1,-2.13f,-8.88f,-2.11f,4.26f,.65f,4.22f);
            box(r,3,-2.09f,-5.13f,-2.05f,4.18f,.42f,4.1f);
            box(r,11,-1.62f,-8.15f,-2.18f,3.24f,2.76f,.25f);
            box(r,1,-1.32f,-7.95f,-2.29f,2.64f,1.29f,.2f);
            box(r,5,-1.15f,-7.66f,-2.39f,1.76f,.27f,.15f);
            box(r,4,.82f,-7.66f,-2.39f,.29f,.27f,.15f);
            box(r,0,-1.78f,-4.45f,-1.74f,3.56f,4.25f,3.48f);
            box(r,1,-1.89f,-4.12f,-1.85f,3.78f,.61f,3.7f);
            box(r,3,-1.78f,-2.78f,-1.89f,3.56f,1.44f,.21f);
            box(r,7,h==0?-2.08f:1.32f,-2.48f,-1.54f,.76f,2.21f,2.2f);
            for(int i=0;i<4;i++)box(r,7,-1.78f+.91f*i,-1.15f,-1.82f,.83f,1.43f,3.62f);
        }
    }
    static void limb(AbstractClientPlayerEntity p,MatrixStack mat,IRenderTypeBuffer buffers,int light,boolean left){
        Item chest=p.func_184582_a(EquipmentSlotType.CHEST).func_77973_b();
        if(chest instanceof NightfallArmorItem){
            int tier=Math.min(4,Math.max(1,((NightfallArmorItem)chest).tier));
            glove[left?1:0].func_228308_a_(mat,buffers.getBuffer(RenderType.func_228640_c_(armor[tier-1])),light,OverlayTexture.field_229196_a_);
        }else{
            GrenadeView.arm(left,"slim".equals(p.func_175154_l())).func_228308_a_(mat,
                buffers.getBuffer(RenderType.func_228640_c_(p.func_110306_p())),light,OverlayTexture.field_229196_a_);
        }
    }
    public static void mirror(MatrixStack mat,AbstractClientPlayerEntity p){
        if(p.func_184591_cq()==HandSide.LEFT)mat.func_227862_a_(-1,1,1);
    }
    public static void pair(AbstractClientPlayerEntity p,AbstractNightfallWeaponModel m,MatrixStack mat,IRenderTypeBuffer buffers,int light){
        boolean left=p.func_184591_cq()==HandSide.LEFT;
        // Convert each wrist anchor from model pixels into the current weapon transform.
        for(int i=0;i<2;i++){
            boolean off=i==1;
            float x=(off?m.lHandX+POSE.lHandDx:m.rHandX+POSE.rHandDx)+(off?-1.06f:.67f);
            float y=(off?m.lHandY+POSE.lHandDy:m.rHandY+POSE.rHandDy)-.45f;
            float z=off?m.lHandZ+POSE.lHandDz:m.rHandZ+POSE.rHandDz;
            mat.func_227860_a_();
            try{
                mat.func_227861_a_(x/16,y/16,z/16);
                float yaw=(off?-43:26)-.69f*POSE.rootRy+(off?-.62f:.25f)*POSE.rootRz;
                float pitch=(off?-54:-41)-.69f*POSE.rootRx;
                mat.func_227863_a_(Vector3f.field_229181_d_.func_229187_a_(yaw));
                mat.func_227863_a_(Vector3f.field_229179_b_.func_229187_a_(pitch));
                mat.func_227863_a_(Vector3f.field_229183_f_.func_229187_a_(off?-12:9));
                mat.func_227862_a_(.83f,off?1.52f:1.31f,.83f);
                limb(p,mat,buffers,light,left!=off);
            }finally{mat.func_227865_b_();}
        }
    }
}
