package com.theunseen.client.nightfall;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Custom 3D tactical armor geometry for MK-I .. MK-IV sets (helmet visor, comms antenna,
 * chest rig/plates, reinforced pauldrons, exo spine frame, knee guards, combat boots).
 */
@OnlyIn(Dist.CLIENT)
public class NightfallArmorModel extends BipedModel<LivingEntity> {

    private static final NightfallArmorModel[] OUTER_MODELS = new NightfallArmorModel[4];
    private static final NightfallArmorModel[] INNER_MODELS = new NightfallArmorModel[4];

    public NightfallArmorModel(int tier, float inflate, boolean outer) {
        super(inflate, 0.0F, 64, 64);

        if (outer) {
            // Helmet tactical visor, brim & side rail/comms pod
            ModelRenderer visor = new ModelRenderer(this, 32, 0);
            visor.visible = tier < 4;
            visor.addBox(-4.2F, -5.8F, -4.7F, 8.4F, 2.3F, 1.0F, inflate * 0.25F);
            this.head.addChild(visor);

            ModelRenderer helmetTop = new ModelRenderer(this, 32, 4);
            helmetTop.addBox(-4.3F, -8.5F, -4.3F, 8.6F, 1.2F, 8.6F, inflate * 0.2F);
            helmetTop.visible = tier < 4;
            this.head.addChild(helmetTop);

            if (tier >= 2 && tier < 4) {
                ModelRenderer earPod = new ModelRenderer(this, 0, 32);
                earPod.addBox(4.0F, -6.5F, -1.5F, 1.2F, 3.0F, 3.0F, 0.0F);
                this.head.addChild(earPod);

                ModelRenderer antenna = new ModelRenderer(this, 9, 32);
                antenna.addBox(4.4F, -11.5F, -0.4F, 0.6F, 5.2F, 0.6F, 0.0F);
                this.head.addChild(antenna);
            }
            if (tier == 3) {
                ModelRenderer goggleLeft = new ModelRenderer(this, 16, 32);
                goggleLeft.addBox(-3.4F, -5.6F, -5.3F, 2.4F, 1.8F, 0.9F, 0.0F);
                this.head.addChild(goggleLeft);

                ModelRenderer goggleRight = new ModelRenderer(this, 16, 35);
                goggleRight.addBox(1.0F, -5.6F, -5.3F, 2.4F, 1.8F, 0.9F, 0.0F);
                this.head.addChild(goggleRight);
            }

            // Chest armor front plate carrier & pouches
            ModelRenderer chestPlate = new ModelRenderer(this, 0, 40);
            chestPlate.addBox(-4.3F, 0.6F, -3.1F, 8.6F, 7.6F, 1.4F, inflate * 0.2F);
            chestPlate.visible=tier<4;
            this.body.addChild(chestPlate);

            ModelRenderer backPack = new ModelRenderer(this, tier==4?0:22, tier==4?16:40);
            backPack.addBox(-3.6F, 1.0F, 2.0F, 7.2F, 8.4F, 2.6F, inflate * 0.15F);
            this.body.addChild(backPack);

            if (tier >= 4) {
                // Titan: ceramic crown, sealed jaw and rear heat exchanger.
                head.texOffs(0, 34).addBox(-4,-6,-5.45F,8,2,1);
                head.texOffs(20, 34).addBox(-2,-4,-5.25F,4,4,1);
                for (int sign : new int[]{-1,1}) {
                    head.texOffs(36,34).addBox(sign<0?-5.4F:3.4F,-6,-3,2,5,5);
                    body.texOffs(0,40).addBox(sign<0?-4.6F:1.6F,.65F,-3.65F,3,6,1);
                    ModelRenderer arm=sign<0?rightArm:leftArm;
                    arm.texOffs(12,40).addBox(sign<0?-4.6F:-1.4F,-3.2F,-3,6,3,6);
                    arm.texOffs(42,52).addBox(sign<0?-4.25F:2.25F,3,-2,2,6,4);
                    for(int n=0;n<4;n++)body.texOffs(32,52).addBox(sign<0?-3.6F:2.6F,1+n*2,4,1,1,1);
                }
                // MK-IV exo-spine pistons & power core
                ModelRenderer exoCore = new ModelRenderer(this, 44, 40);
                exoCore.addBox(-2.0F, 2.4F, 4.4F, 4.0F, 4.0F, 1.2F, 0.0F);
                this.body.addChild(exoCore);

                ModelRenderer strutL = new ModelRenderer(this, 56, 40);
                strutL.addBox(-4.2F, -1.2F, 3.0F, 1.2F, 12.2F, 1.2F, 0.0F);
                this.body.addChild(strutL);

                ModelRenderer strutR = new ModelRenderer(this, 56, 40);
                strutR.addBox(3.0F, -1.2F, 3.0F, 1.2F, 12.2F, 1.2F, 0.0F);
                this.body.addChild(strutR);
            }

            // Heavy pauldrons on arms
            ModelRenderer pauldronL = new ModelRenderer(this, 0, 52);
            pauldronL.addBox(-1.4F, -2.5F, -2.6F, 5.2F, 4.0F, 5.2F, inflate * 0.2F);
            this.leftArm.addChild(pauldronL);

            ModelRenderer pauldronR = new ModelRenderer(this, 0, 52);
            pauldronR.addBox(-3.8F, -2.5F, -2.6F, 5.2F, 4.0F, 5.2F, inflate * 0.2F);
            this.rightArm.addChild(pauldronR);

            // Combat knee guards & toe caps
            ModelRenderer kneeL = new ModelRenderer(this, 24, 54);
            kneeL.addBox(-2.1F, 4.0F, -2.7F, 4.2F, 2.6F, 1.0F, 0.0F);
            this.leftLeg.addChild(kneeL);

            ModelRenderer kneeR = new ModelRenderer(this, 24, 54);
            kneeR.addBox(-2.1F, 4.0F, -2.7F, 4.2F, 2.6F, 1.0F, 0.0F);
            this.rightLeg.addChild(kneeR);

            ModelRenderer bootCapL = new ModelRenderer(this, 36, 54);
            bootCapL.addBox(-2.2F, 9.6F, -2.8F, 4.4F, 2.4F, 1.2F, 0.0F);
            this.leftLeg.addChild(bootCapL);

            ModelRenderer bootCapR = new ModelRenderer(this, 36, 54);
            bootCapR.addBox(-2.2F, 9.6F, -2.8F, 4.4F, 2.4F, 1.2F, 0.0F);
            this.rightLeg.addChild(bootCapR);
        }
    }

    public static NightfallArmorModel getFor(int tier, EquipmentSlotType slot) {
        int idx = Math.max(0, Math.min(3, tier - 1));
        boolean outer = (slot != EquipmentSlotType.LEGS);
        NightfallArmorModel[] cache = outer ? OUTER_MODELS : INNER_MODELS;
        if (cache[idx] == null) {
            cache[idx] = new NightfallArmorModel(tier, outer ? 0.85F : 0.48F, outer);
        }
        NightfallArmorModel m = cache[idx];
        m.hat.visible = false;
        m.head.visible = (slot == EquipmentSlotType.HEAD);
        m.body.visible = (slot == EquipmentSlotType.CHEST || slot == EquipmentSlotType.LEGS);
        m.leftArm.visible = (slot == EquipmentSlotType.CHEST);
        m.rightArm.visible = (slot == EquipmentSlotType.CHEST);
        m.leftLeg.visible = (slot == EquipmentSlotType.LEGS || slot == EquipmentSlotType.FEET);
        m.rightLeg.visible = (slot == EquipmentSlotType.LEGS || slot == EquipmentSlotType.FEET);
        return m;
    }
}
