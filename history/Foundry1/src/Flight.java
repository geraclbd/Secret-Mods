package com.theunseen.client.nightfall;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.init.ModItems;
import com.theunseen.nightfall.grenade.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.*;
import net.minecraft.util.math.vector.Vector3f;
public final class Flight {
 private static final ItemStack[] views=new ItemStack[7];
 private static final float[] spin={23,29,17,19,12,16,10};
 private static Item item(NightfallGrenadeType t){
  switch(t){
   case FLASHBANG:return ModItems.GRENADE_FLASHBANG.get();
   case SMOKE:return ModItems.GRENADE_SMOKE.get();
   case UV:return ModItems.GRENADE_UV.get();
   case EMP:return ModItems.GRENADE_EMP.get();
   case STASIS:return ModItems.GRENADE_STASIS.get();
   case VOID:return ModItems.GRENADE_VOID.get();
   default:return ModItems.GRENADE_FRAG.get();
  }
 }
 public static void draw(NightfallGrenadeEntity e,float f,MatrixStack stack,IRenderTypeBuffer buf,int light){
  NightfallGrenadeType t=e.getGrenadeType();
  if(t==null)t=NightfallGrenadeType.FRAG;
  int i=t.ordinal();float age=e.field_70173_aa+f;
  if(views[i]==null)views[i]=new ItemStack(item(t));
  stack.func_227860_a_();
  try{
   stack.func_227861_a_(0,.145,0);
   stack.func_227863_a_(Vector3f.field_229181_d_.func_229187_a_((i*47+age*spin[i]*.57f)%360));
   stack.func_227863_a_(Vector3f.field_229179_b_.func_229187_a_((age*spin[i]+12)%360));
   float size=i==4||i==6?.355f:.319f;
   stack.func_227862_a_(size,size,size);
   Minecraft.func_71410_x().func_175599_af().func_229110_a_(views[i],TransformType.NONE,light,OverlayTexture.field_229196_a_,stack,buf);
  }finally{stack.func_227865_b_();}
 }
}
