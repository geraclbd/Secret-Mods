import com.theunseen.client.nightfall.*;
import com.theunseen.client.nightfall.model.*;
import com.theunseen.nightfall.grenade.*;
import com.theunseen.nightfall.weapon.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.inventory.EquipmentSlotType;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.init.ModItems;
import net.minecraftforge.fml.RegistryObject;
import net.minecraft.item.*;
public class KitTest{
 static int boxes=0;
 static void check(ModelRenderer r){
  for(float[] v:r.boxes){
   assert v[3]>0&&v[4]>0&&v[5]>0&&v[6]+2*v[3]+2*v[5]<256&&v[7]+v[4]+v[5]<256;
   assert v[7]>=73;boxes++;
  }
 }
 public static void main(String[] args)throws Exception{
  for(int tier=1;tier<=4;tier++){
   int old=boxes;
   for(var slot:new EquipmentSlotType[]{EquipmentSlotType.HEAD,EquipmentSlotType.CHEST,EquipmentSlotType.FEET}){
    var a=NightfallArmorModel.getFor(tier,slot);
    assert a.field_78090_t==256&&a.field_78089_u==256;
    assert a.field_78116_c.field_78806_j==(slot==EquipmentSlotType.HEAD);
    assert a.field_78115_e.field_78806_j==(slot==EquipmentSlotType.CHEST);
    assert a.field_178724_i.field_78806_j==a.field_178723_h.field_78806_j&&a.field_178723_h.field_78806_j==a.field_78115_e.field_78806_j;
    assert a.field_178721_j.field_78806_j==a.field_178722_k.field_78806_j&&a.field_178722_k.field_78806_j==(slot==EquipmentSlotType.FEET);
    for(var r:new ModelRenderer[]{a.field_78116_c,a.field_78115_e,a.field_178724_i,a.field_178723_h,a.field_178721_j,a.field_178722_k})if(r.field_78806_j){assert !r.boxes.isEmpty();check(r);}
   }
   System.out.println("MK"+tier+" "+(boxes-old)+" armor cuboids, visibility PASS");
  }
  var render=new NightfallGrenadeRenderer(null);int count=0;
  for(var t:NightfallGrenadeType.values()){
   var obj=(RegistryObject<Item>)ModItems.class.getField("GRENADE_"+t.name()).get(null);
   obj.item=new Item();var e=new NightfallGrenadeEntity();e.type=t;
   var ms=new MatrixStack();
   for(int f=0;f<80;f++){int old=ItemRenderer.draws;e.field_70173_aa=f;render.render(e,0,.34f,ms,null,0);
    assert ms.depth==0&&Double.isFinite(ms.sum)&&ItemRenderer.draws==old+1&&ItemRenderer.last==obj.item;count++;}
  }
  System.out.println(count+" in-flight samples passed");
  int old=boxes;
  for(String name:Test.ids){
   var m=NightfallWeaponModels.get(name);assert m.texWidth==256&&m.texHeight==256;
   for(var f:m.getClass().getFields())if(f.getType()==ModelRenderer.class)check((ModelRenderer)f.get(m));
   for(var a:NightfallAttachment.values()){
    NightfallWeaponItem.optic=a;m.updateAttachments(Test.stack);
    var nodes=new ModelRenderer[]{m.opticScope,m.opticReflex,m.barrelSuppressor,m.barrelFlashlight,m.barrelLaser,m.extMag,m.coreEnergy,m.coreAntiP};
    int active=0;for(var r:nodes)if(r.field_78806_j){active++;assert !r.boxes.isEmpty();}
    assert active==1:name+" "+a+" "+active;
   }
  }
  System.out.println("PASS "+(boxes-old)+" weapon cuboids, 72 accessory bindings");
 }
}
