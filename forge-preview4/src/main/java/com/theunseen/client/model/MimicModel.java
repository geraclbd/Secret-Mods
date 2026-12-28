package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.MimicEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The Mimic — 44 named ModelRenderer parts (128x128 non-overlapping UV).
 * Appears eerily humanoid while disguised, then smoothly splits chest ribcage doors,
 * unhinges jaw with double teeth, elongates forearms, and unfurls claws when revealing.
 * Zero heap allocations inside setupAnim.
 */
@OnlyIn(Dist.CLIENT)
public class MimicModel extends EntityModel<MimicEntity> {
    private final ModelRenderer[] relic = new ModelRenderer[2];

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer torsoCore;
    private final ModelRenderer chestDoorLeft;
    private final ModelRenderer chestDoorRight;
    private final ModelRenderer mawCore;
    private final ModelRenderer[] chestTeeth = new ModelRenderer[4];
    private final ModelRenderer[] ribBars = new ModelRenderer[4];
    private final ModelRenderer[] spineNubs = new ModelRenderer[3];

    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer jaw;
    private final ModelRenderer upperTeeth;
    private final ModelRenderer lowerTeeth;
    private final ModelRenderer eyeLeft;
    private final ModelRenderer eyeRight;

    private final ModelRenderer upperArmR, foreArmR, handR, clawR1, clawR2, clawR3;
    private final ModelRenderer upperArmL, foreArmL, handL, clawL1, clawL2, clawL3;

    private final ModelRenderer thighR, shinR, footR;
    private final ModelRenderer thighL, shinL, footL;

    public MimicModel() {
        this.texWidth = 128;
        this.texHeight = 128;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, 12.0F, 0.0F);

        this.pelvis = makePart(0, 0, -4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, 0.0F, false);
        this.pelvis.setPos(0.0F, 0.0F, 0.0F);
        this.root.addChild(this.pelvis);

        this.torsoCore = makePart(26, 0, -4.0F, -10.0F, -2.0F, 8.0F, 10.0F, 4.0F, 0.0F, false);
        this.torsoCore.setPos(0.0F, -2.0F, 0.0F);
        this.pelvis.addChild(this.torsoCore);

        // Splitting chest doors (hide inner maw until revealed)
        this.chestDoorLeft = makePart(52, 0, 0.0F, -4.5F, -2.0F, 4.0F, 9.0F, 2.0F, 0.05F, true);
        this.chestDoorLeft.setPos(0.0F, -5.0F, -1.6F);
        this.torsoCore.addChild(this.chestDoorLeft);

        this.chestDoorRight = makePart(52, 0, -4.0F, -4.5F, -2.0F, 4.0F, 9.0F, 2.0F, 0.05F, false);
        this.chestDoorRight.setPos(0.0F, -5.0F, -1.6F);
        this.torsoCore.addChild(this.chestDoorRight);

        this.mawCore = makePart(66, 0, -3.0F, -3.0F, -1.5F, 6.0F, 6.0F, 3.0F, 0.0F, false);
        this.mawCore.setPos(0.0F, -5.2F, -1.2F);
        this.torsoCore.addChild(this.mawCore);

        for (int i = 0; i < 4; i++) {
            ModelRenderer ct = makePart(86, 0, -0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, (i & 1) == 1);
            ct.setPos((i - 1.5F) * 1.4F, (i % 2 == 0) ? -2.2F : 2.2F, -1.6F);
            this.mawCore.addChild(ct);
            this.chestTeeth[i] = ct;
        }

        for (int i = 0; i < 4; i++) {
            boolean left = (i >= 2);
            int row = i % 2;
            ModelRenderer rb = makePart(92, 0, left ? 0.0F : -3.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, 0.0F, left);
            rb.setPos(left ? 1.2F : -1.2F, -6.8F + row * 3.0F, -2.2F);
            this.torsoCore.addChild(rb);
            this.ribBars[i] = rb;
        }

        for (int i = 0; i < 3; i++) {
            ModelRenderer sn = makePart(100, 16, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 0.0F, (i & 1) == 1);
            sn.setPos(0.0F, -8.5F + i * 3.2F, 1.8F);
            this.torsoCore.addChild(sn);
            this.spineNubs[i] = sn;
        }

        this.neck = makePart(100, 34, -2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
        this.neck.setPos(0.0F, -9.8F, 0.0F);
        this.torsoCore.addChild(this.neck);

        this.skull = makePart(0, 16, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.0F, false);
        this.skull.setPos(0.0F, -2.5F, 0.0F);
        relic[0] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 3F, 1F, 0F, false);
        relic[0].setPos(-3F, -1F, -4F);
        skull.addChild(relic[0]);
        relic[1] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 3F, 1F, 0F, false);
        relic[1].setPos(3F, -1F, -4F);
        skull.addChild(relic[1]);

        this.neck.addChild(this.skull);

        this.jaw = makePart(34, 16, -3.0F, 0.0F, -6.2F, 6.0F, 3.0F, 7.0F, -0.02F, false);
        this.jaw.setPos(0.0F, -0.8F, 2.0F);
        this.skull.addChild(this.jaw);

        this.upperTeeth = makePart(62, 16, -3.0F, 0.0F, -0.5F, 6.0F, 1.0F, 1.0F, 0.0F, false);
        this.upperTeeth.setPos(0.0F, -0.9F, -3.6F);
        this.skull.addChild(this.upperTeeth);

        this.lowerTeeth = makePart(62, 20, -3.0F, -0.9F, -0.5F, 6.0F, 1.0F, 1.0F, 0.0F, true);
        this.lowerTeeth.setPos(0.0F, 0.2F, -5.6F);
        this.jaw.addChild(this.lowerTeeth);

        this.eyeRight = makePart(78, 16, -1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, 0.03F, false);
        this.eyeRight.setPos(-1.9F, -4.4F, -4.05F);
        this.skull.addChild(this.eyeRight);

        this.eyeLeft = makePart(78, 16, -1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, 0.03F, true);
        this.eyeLeft.setPos(1.9F, -4.4F, -4.05F);
        this.skull.addChild(this.eyeLeft);

        // Arms (telescoping when revealed)
        this.upperArmR = makePart(0, 34, -1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, false);
        this.upperArmR.setPos(-5.5F, -9.2F, 0.0F);
        this.torsoCore.addChild(this.upperArmR);
        this.foreArmR = makePart(14, 34, -1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, 0.0F, false);
        this.foreArmR.setPos(0.0F, 5.2F, 0.0F);
        this.upperArmR.addChild(this.foreArmR);
        this.handR = makePart(28, 34, -1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, 0.0F, false);
        this.handR.setPos(0.0F, 6.6F, 0.0F);
        this.foreArmR.addChild(this.handR);
        this.clawR1 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.clawR1.setPos(-0.9F, 2.4F, -0.8F);
        this.handR.addChild(this.clawR1);
        this.clawR2 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.clawR2.setPos(0.0F, 2.5F, -1.0F);
        this.handR.addChild(this.clawR2);
        this.clawR3 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.clawR3.setPos(0.9F, 2.4F, -0.8F);
        this.handR.addChild(this.clawR3);

        this.upperArmL = makePart(0, 34, -1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, true);
        this.upperArmL.setPos(5.5F, -9.2F, 0.0F);
        this.torsoCore.addChild(this.upperArmL);
        this.foreArmL = makePart(14, 34, -1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, 0.0F, true);
        this.foreArmL.setPos(0.0F, 5.2F, 0.0F);
        this.upperArmL.addChild(this.foreArmL);
        this.handL = makePart(28, 34, -1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, 0.0F, true);
        this.handL.setPos(0.0F, 6.6F, 0.0F);
        this.foreArmL.addChild(this.handL);
        this.clawL1 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.clawL1.setPos(-0.9F, 2.4F, -0.8F);
        this.handL.addChild(this.clawL1);
        this.clawL2 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.clawL2.setPos(0.0F, 2.5F, -1.0F);
        this.handL.addChild(this.clawL2);
        this.clawL3 = makePart(42, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.clawL3.setPos(0.9F, 2.4F, -0.8F);
        this.handL.addChild(this.clawL3);

        // Legs (base touches Y=24.0 cleanly)
        this.thighR = makePart(48, 34, -2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, 0.0F, false);
        this.thighR.setPos(-2.0F, 1.5F, 0.0F);
        this.pelvis.addChild(this.thighR);
        this.shinR = makePart(66, 34, -1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, false);
        this.shinR.setPos(0.0F, 5.6F, 0.0F);
        this.thighR.addChild(this.shinR);
        this.footR = makePart(80, 34, -2.0F, 0.0F, -3.2F, 4.0F, 2.0F, 5.0F, 0.0F, false);
        this.footR.setPos(0.0F, 5.0F, 0.0F);
        this.shinR.addChild(this.footR);

        this.thighL = makePart(48, 34, -2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, 0.0F, true);
        this.thighL.setPos(2.0F, 1.5F, 0.0F);
        this.pelvis.addChild(this.thighL);
        this.shinL = makePart(66, 34, -1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, true);
        this.shinL.setPos(0.0F, 5.6F, 0.0F);
        this.thighL.addChild(this.shinL);
        this.footL = makePart(80, 34, -2.0F, 0.0F, -3.2F, 4.0F, 2.0F, 5.0F, 0.0F, true);
        this.footL.setPos(0.0F, 5.0F, 0.0F);
        this.shinL.addChild(this.footL);
    }

    private ModelRenderer makePart(int u, int v, float x, float y, float z,
                                   float w, float h, float d, float inflate, boolean mirror) {
        ModelRenderer part = new ModelRenderer(this);
        part.mirror = mirror;
        part.texOffs(u, v).addBox(x, y, z, w, h, d, inflate, mirror);
        return part;
    }

    @Override
    public void setupAnim(MimicEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float rev = MathHelper.clamp(entity.animRevealBlend, 0.0F, 1.0F);
        float atk = entity.animAttackBlend;
        float twitch = entity.animTwitchBlend;
        float speed = MathHelper.clamp(limbSwingAmount, 0.0F, 1.3F);
        float breath = MathHelper.sin(ageInTicks * 0.12F);

        this.root.y = 12.0F + breath * 0.25F * (1.0F - rev * 0.3F);
        this.torsoCore.xRot = rev * 0.30F + breath * 0.03F;
        this.torsoCore.zRot = rev * MathHelper.sin(ageInTicks * 0.38F) * 0.05F + twitch * 0.16F;

        // Split chest doors open revealing hollow ribcage maw
        this.chestDoorLeft.yRot = -rev * 1.15F;
        this.chestDoorRight.yRot = rev * 1.15F;
        this.chestDoorLeft.x = rev * 1.6F;
        this.chestDoorRight.x = -rev * 1.6F;
        this.mawCore.z = -1.2F - rev * 0.85F;

        // Head tracking + eerie crooked tilt + unhinging jaw
        float headYawRad = MathHelper.clamp(netHeadYaw * ((float) Math.PI / 180.0F), -1.0F, 1.0F);
        float headPitchRad = MathHelper.clamp(headPitch * ((float) Math.PI / 180.0F), -0.8F, 0.8F);
        this.neck.yRot = headYawRad * 0.45F;
        this.skull.yRot = headYawRad * 0.55F;
        this.skull.xRot = headPitchRad * 0.7F;
        this.skull.zRot = rev * 0.28F + twitch * -0.35F;

        this.jaw.xRot = rev * (0.68F + Math.max(0.0F, MathHelper.sin(ageInTicks * 0.28F)) * 0.18F) + atk * 0.40F;

        // Forearm elongation & claws unfurling
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 0.9F * speed;
        this.foreArmR.y = 5.2F + rev * 2.8F;
        this.foreArmL.y = 5.2F + rev * 2.8F;

        this.upperArmR.xRot = -rev * 0.55F + swing - atk * 1.15F;
        this.upperArmR.zRot = 0.06F + rev * 0.28F;
        this.foreArmR.xRot = -rev * 0.35F + atk * 0.45F;
        this.clawR1.xRot = (1.0F - rev) * -1.4F + rev * 0.22F;
        this.clawR2.xRot = (1.0F - rev) * -1.4F + rev * 0.18F;
        this.clawR3.xRot = (1.0F - rev) * -1.4F + rev * 0.22F;

        this.upperArmL.xRot = -rev * 0.55F - swing - atk * 1.15F;
        this.upperArmL.zRot = -0.06F - rev * 0.28F;
        this.foreArmL.xRot = -rev * 0.35F + atk * 0.45F;
        this.clawL1.xRot = (1.0F - rev) * -1.4F + rev * 0.22F;
        this.clawL2.xRot = (1.0F - rev) * -1.4F + rev * 0.18F;
        this.clawL3.xRot = (1.0F - rev) * -1.4F + rev * 0.22F;

        // Hide claws visually inside hand until revealed by tucking them tightly
        this.clawR1.visible = rev > 0.08F;
        this.clawR2.visible = rev > 0.08F;
        this.clawR3.visible = rev > 0.08F;
        this.clawL1.visible = rev > 0.08F;
        this.clawL2.visible = rev > 0.08F;
        this.clawL3.visible = rev > 0.08F;

        // Legs walk cycle
        float legSwing = MathHelper.cos(limbSwing * 0.6662F) * 0.95F * speed;
        this.thighR.xRot = legSwing;
        this.shinR.xRot = Math.max(0.0F, -legSwing * 0.45F);
        this.thighL.xRot = -legSwing;
        this.shinL.xRot = Math.max(0.0F, legSwing * 0.45F);
        relic[0].zRot = 0.200F - 0.54F * rev;
        relic[0].visible = rev > 0.18F;
        relic[1].zRot = -0.200F + 0.54F * rev;
        relic[1].visible = rev > 0.18F;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
