package com.theunseen.client.nightfall.anim;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.nightfall.grenade.*;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.registries.ForgeRegistries;
import static com.theunseen.client.nightfall.anim.NightfallAnimController.*;

public final class GrenadeView {
    private static final NightfallGrenadeType[] kinds=NightfallGrenadeType.values();
    private static final ItemStack[] models=new ItemStack[kinds.length];
    private static final ModelRenderer[] arms=new ModelRenderer[4];
    static void prepare(){
        FieldArms.prepare();
        for(int i=0;i<kinds.length;i++)models[i]=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("theunseen",kinds[i].itemId)));
        for(int i=0;i<4;i++)arm(i%2==1,i>1);
    }
    static ModelRenderer arm(boolean left,boolean slim){
        int i=(left?1:0)+(slim?2:0);
        if(arms[i]==null){
            ModelRenderer a=new ModelRenderer(64,64,left?32:40,left?48:16);
            int w=slim?3:4;
            a.func_228301_a_(-w*.5f,-12,-2,w,12,4,0);
            arms[i]=a;
        }
        return arms[i];
    }
    private static void rotate(MatrixStack mat,float x,float y,float z){
        mat.func_227863_a_(Vector3f.field_229181_d_.func_229187_a_(y));
        mat.func_227863_a_(Vector3f.field_229179_b_.func_229187_a_(x));
        mat.func_227863_a_(Vector3f.field_229183_f_.func_229187_a_(z));
    }
    private static void hand(AbstractClientPlayerEntity p, RenderHandEvent event,float side,float x,float y,float z,float pitch,float yaw,float twist){
        MatrixStack mat=event.getMatrixStack();mat.func_227860_a_();
        try{
            mat.func_227861_a_(x,y,z);
            rotate(mat,-62+pitch,yaw,twist);
            mat.func_227862_a_(.79f,1.04f,.79f);
            FieldArms.limb(p,mat,event.getBuffers(),event.getLight(),side<0);
        }finally{mat.func_227865_b_();}
    }
    static void draw(int k,MatrixStack mat,IRenderTypeBuffer buf,int light){
        Minecraft.func_71410_x().func_175599_af().func_229110_a_(models[k],TransformType.NONE,light,OverlayTexture.field_229196_a_,mat,buf);
    }
    public static boolean handle(RenderHandEvent e){
        Minecraft mc=Minecraft.func_71410_x();
        AbstractClientPlayerEntity player=mc.field_71439_g;
        if(player==null)return false;
        ClientMotion.Track a=ClientMotion.track(player);
        float f=e.getPartialTicks(),t=a.clock(player.field_70173_aa,f);
        boolean active=t>=0;
        ItemStack held=player.func_184586_b(e.getHand());
        if(!active){
            if(player.func_184614_ca().func_77973_b() instanceof NightfallWeaponItem)return false;
            if(!(held.func_77973_b() instanceof NightfallGrenadeItem))return false;
        }
        e.setCanceled(true);
        // Vanilla can skip OFF_HAND when it becomes empty. Draw both from MAIN_HAND while throwing.
        if(active&&e.getHand()!=Hand.MAIN_HAND)return true;
        Hand logical=active?a.hand:e.getHand();
        float side=(logical==Hand.MAIN_HAND)==(player.func_184591_cq()==HandSide.RIGHT)?1:-1;
        int kind=active?a.kind:((NightfallGrenadeItem)held.func_77973_b()).type.ordinal();
        BodyMotion.Throw v=a.pose.toss;v.sample(active?t:0,kind);
        BodyMotion.State s=a.state;
        float phase=(player.field_184619_aG+f*player.field_70721_aZ)*.6662f;
        float free=active?0:1,step=free*mix(s.lastStride,s.stride,f),run=free*mix(s.lastRun,s.run,f);
        float x=(v.x-.085f*run+.026f*step*sin(phase))*side;
        float y=v.y+free*(.006f*sin((player.field_70173_aa+f)*.14f)-.48f*e.getEquipProgress()-.068f*s.land)
            -.024f*step*cos(2*phase)-.085f*run;
        float z=v.z+.046f*run;
        boolean next=active&&a.released&&player.func_184586_b(logical).func_77973_b() instanceof NightfallGrenadeItem;
        float back=next?ease(t,12.3f,15.95f):1;
        if(next)y-=.235f*(1-back)*ease(t,9.3f,12.5f);
        hand(player,e,side,x+.014f*side,y-.065f,z+.009f,-6*v.coil+9*v.follow,
            side*(18+11*v.whip+6*v.follow),side*(10+9*v.reach));
        if(v.reach>0){
            float pull=arc(t,1.55f,2.7f,2.75f,4.35f);
            hand(player,e,-side,side*(-.42f+.544f*v.reach-.21f*pull),-.72f+.677f*v.reach-.07f*pull,
                -.54f-.12f*v.reach,9,-side*47,-side*12);
        }
        if(!active||!a.released||(next&&back>0)){
            MatrixStack mat=e.getMatrixStack();mat.func_227860_a_();
            try{
                mat.func_227861_a_(x,y+.055f-.29f*(1-back),z-.013f);
                rotate(mat,v.pitch,side*(v.yaw-21),side*(v.roll+5*step*sin(phase)));
                mat.func_227862_a_(.411f,.411f,.411f);
                draw(kind,mat,e.getBuffers(),e.getLight());
            }finally{mat.func_227865_b_();}
        }
        return true;
    }
}
