package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.OtherYouEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * THE OTHER YOU — player-skin compatible 64x64 vanilla ModelRenderer geometry
 * with unfolding horror jaw and claw extensions activated via animTransformBlend.
 */
@OnlyIn(Dist.CLIENT)
public class OtherYouModel extends EntityModel<OtherYouEntity> {

    private final ModelRenderer head, hat, body, rightArm, leftArm, rightLeg, leftLeg;
    private final ModelRenderer horrorJaw, clawL1, clawL2, clawR1, clawR2;

    public OtherYouModel() {
        this.texWidth = 64;
        this.texHeight = 64;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.head.setPos(0.0F, 0.0F, 0.0F);

        this.hat = new ModelRenderer(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.5F);
        this.head.addChild(this.hat);

        this.horrorJaw = new ModelRenderer(this, 0, 0);
        this.horrorJaw.addBox(-3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 4.0F);
        this.horrorJaw.setPos(0.0F, -1.0F, -0.5F);
        this.head.addChild(this.horrorJaw);

        this.body = new ModelRenderer(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F);
        this.body.setPos(0.0F, 0.0F, 0.0F);

        this.rightArm = new ModelRenderer(this, 40, 16);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        this.rightArm.setPos(-5.0F, 2.0F, 0.0F);

        this.leftArm = new ModelRenderer(this, 32, 48);
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        this.leftArm.setPos(5.0F, 2.0F, 0.0F);

        this.clawR1 = new ModelRenderer(this, 40, 28);
        this.clawR1.addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F);
        this.clawR1.setPos(-2.0F, 9.5F, -0.5F);
        this.rightArm.addChild(this.clawR1);
        this.clawR2 = new ModelRenderer(this, 44, 28);
        this.clawR2.addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F);
        this.clawR2.setPos(0.0F, 9.5F, -0.5F);
        this.rightArm.addChild(this.clawR2);

        this.clawL1 = new ModelRenderer(this, 32, 52);
        this.clawL1.addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F);
        this.clawL1.setPos(0.0F, 9.5F, -0.5F);
        this.leftArm.addChild(this.clawL1);
        this.clawL2 = new ModelRenderer(this, 36, 52);
        this.clawL2.addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F);
        this.clawL2.setPos(2.0F, 9.5F, -0.5F);
        this.leftArm.addChild(this.clawL2);

        this.rightLeg = new ModelRenderer(this, 0, 16);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);

        this.leftLeg = new ModelRenderer(this, 16, 48);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
    }

    @Override
    public void setupAnim(OtherYouEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float t = entity.animTransformBlend;
        float walk = MathHelper.sin(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.head.yRot = netHeadYaw * 0.017453292F;
        this.head.xRot = headPitch * 0.017453292F;
        this.head.zRot = t * 0.35F * MathHelper.sin(ageInTicks * 0.5F);
        this.head.x = t * .74F * MathHelper.sin(ageInTicks * .27F);
        this.horrorJaw.y = -1F + t * (1.5F + .48F * MathHelper.sin(ageInTicks * .31F));
        this.clawR1.zRot = this.clawL1.zRot = t * .22F;
        this.clawR2.zRot = this.clawL2.zRot = -t * .22F;
        this.horrorJaw.visible = t > 0.15F;
        this.horrorJaw.xRot = t * 0.72F;
        this.clawL1.visible = t > 0.15F;
        this.clawL2.visible = t > 0.15F;
        this.clawR1.visible = t > 0.15F;
        this.clawR2.visible = t > 0.15F;
        this.rightArm.xRot = -walk - t * 0.9F - entity.animAttackBlend * 0.6F;
        this.leftArm.xRot = walk - t * 0.9F - entity.animAttackBlend * 0.6F;
        this.rightLeg.xRot = walk;
        this.leftLeg.xRot = -walk;
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder vb, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        this.head.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
        this.body.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
        this.rightArm.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
        this.leftArm.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
        this.rightLeg.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
        this.leftLeg.render(ms, vb, packedLight, packedOverlay, r, g, b, a);
    }
}
