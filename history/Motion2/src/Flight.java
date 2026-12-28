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
 public static float visibility(double squaredDistance){
  if(squaredDistance<=.55*.55)return 0;
  if(squaredDistance>=1)return 1;
  float u=(float)((Math.sqrt(squaredDistance)-.55)/.45);
  return u*u*(3-2*u);
 }
 public static void draw(NightfallGrenadeEntity e,float f,MatrixStack stack,IRenderTypeBuffer buf,int light){
  // The projectile starts at eye height and can also cross the front F5 camera.
  // Use the same render interpolation as EntityRendererManager. Physics is untouched.
  net.minecraft.util.math.vector.Vector3d camera=Minecraft.func_71410_x().field_71460_t.func_215316_n().func_216785_c();
  double dx=e.field_70142_S+(e.func_226277_ct_()-e.field_70142_S)*f-camera.field_72450_a;
  double dy=e.field_70137_T+(e.func_226278_cu_()-e.field_70137_T)*f+.145-camera.field_72448_b;
  double dz=e.field_70136_U+(e.func_226281_cx_()-e.field_70136_U)*f-camera.field_72449_c;
  double dist2=dx*dx+dy*dy+dz*dz;
  float visible=visibility(dist2);
  if(visible<=0)return;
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
   size*=visible;
   stack.func_227862_a_(size,size,size);
   Minecraft.func_71410_x().func_175599_af().func_229110_a_(views[i],TransformType.NONE,light,OverlayTexture.field_229196_a_,stack,buf);
  }finally{stack.func_227865_b_();}
 }
}
