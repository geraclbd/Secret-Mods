package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.CrawlerEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The Crawler — 48 named ModelRenderer parts (128x128 non-overlapping UV).
 * Deformed hexapod subterranean predator with segmented spine, protruding ribs,
 * reaching clawed fore-arms, 4 splayed crawling legs, mandibles, and 4 glowing eyes.
 * Zero heap allocations inside setupAnim.
 */
@OnlyIn(Dist.CLIENT)
public class CrawlerModel extends EntityModel<CrawlerEntity> {
    private final ModelRenderer[] relic = new ModelRenderer[2];

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer abdomen;
    private final ModelRenderer tailSeg1;
    private final ModelRenderer tailSeg2;
    private final ModelRenderer thorax;
    private final ModelRenderer shoulderHump;
    private final ModelRenderer[] spineRidges = new ModelRenderer[5];
    private final ModelRenderer[] ribsLeft = new ModelRenderer[3];
    private final ModelRenderer[] ribsRight = new ModelRenderer[3];

    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer jaw;
    private final ModelRenderer upperTeeth;
    private final ModelRenderer lowerTeeth;
    private final ModelRenderer mandibleLeft;
    private final ModelRenderer mandibleRight;
    private final ModelRenderer eyeL1, eyeL2, eyeR1, eyeR2;

    // Front reaching ambush arms (3-segment + 2 claws each)
    private final ModelRenderer frontArmR, frontForeR, frontHandR, frontClawR1, frontClawR2;
    private final ModelRenderer frontArmL, frontForeL, frontHandL, frontClawL1, frontClawL2;

    // 4 splayed crawling legs (3-segment each)
    private final ModelRenderer midUpperR, midLowerR, midFootR;
    private final ModelRenderer midUpperL, midLowerL, midFootL;
    private final ModelRenderer backUpperR, backLowerR, backFootR;
    private final ModelRenderer backUpperL, backLowerL, backFootL;

    public CrawlerModel() {
        this.texWidth = 128;
        this.texHeight = 128;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, 15.0F, 0.0F);

        this.pelvis = makePart(0, 0, -4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F, 0.0F, false);
        this.pelvis.setPos(0.0F, 0.0F, 2.0F);
        this.root.addChild(this.pelvis);

        this.abdomen = makePart(30, 0, -3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 7.0F, 0.0F, false);
        this.abdomen.setPos(0.0F, -0.5F, 2.5F);
        this.pelvis.addChild(this.abdomen);

        this.tailSeg1 = makePart(96, 32, -1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 4.0F, 0.0F, false);
        this.tailSeg1.setPos(0.0F, -0.5F, 6.5F);
        this.abdomen.addChild(this.tailSeg1);

        this.tailSeg2 = makePart(96, 32, -1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 4.0F, -0.25F, true);
        this.tailSeg2.setPos(0.0F, 0.2F, 3.6F);
        this.tailSeg1.addChild(this.tailSeg2);

        this.thorax = makePart(58, 0, -4.5F, -3.0F, -8.0F, 9.0F, 5.0F, 8.0F, 0.0F, false);
        this.thorax.setPos(0.0F, -0.8F, -2.2F);
        this.pelvis.addChild(this.thorax);

        this.shoulderHump = makePart(78, 32, -2.0F, -2.5F, -2.0F, 4.0F, 3.0F, 4.0F, 0.05F, false);
        this.shoulderHump.setPos(0.0F, -2.8F, -4.5F);
        this.thorax.addChild(this.shoulderHump);

        for (int i = 0; i < 5; i++) {
            ModelRenderer sp = makePart(96, 0, -1.0F, -2.5F, -1.5F, 2.0F, 3.0F, 3.0F, 0.0F, (i & 1) == 1);
            if (i < 3) {
                sp.setPos(0.0F, -2.5F, -1.0F - i * 2.4F);
                this.thorax.addChild(sp);
            } else {
                sp.setPos(0.0F, -2.0F, 1.5F + (i - 3) * 3.0F);
                this.abdomen.addChild(sp);
            }
            sp.xRot = -0.35F;
            this.spineRidges[i] = sp;
        }

        for (int i = 0; i < 3; i++) {
            ModelRenderer rl = makePart(68, 32, 0.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F, 0.0F, true);
            rl.setPos(4.1F, -0.4F, -6.5F + i * 2.6F);
            rl.yRot = -0.22F;
            rl.zRot = 0.55F;
            this.thorax.addChild(rl);
            this.ribsLeft[i] = rl;

            ModelRenderer rr = makePart(68, 32, -3.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F, 0.0F, false);
            rr.setPos(-4.1F, -0.4F, -6.5F + i * 2.6F);
            rr.yRot = 0.22F;
            rr.zRot = -0.55F;
            this.thorax.addChild(rr);
            this.ribsRight[i] = rr;
        }

        this.neck = makePart(108, 0, -2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
        this.neck.setPos(0.0F, -1.0F, -7.8F);
        this.thorax.addChild(this.neck);

        this.skull = makePart(0, 16, -3.5F, -3.0F, -7.0F, 7.0F, 5.0F, 7.0F, 0.0F, false);
        this.skull.setPos(0.0F, -0.5F, -3.5F);
        relic[0] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 4F, 1F, 0F, false);
        relic[0].setPos(-3F, 0F, -6F);
        skull.addChild(relic[0]);
        relic[1] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 4F, 1F, 0F, false);
        relic[1].setPos(3F, 0F, -6F);
        skull.addChild(relic[1]);

        this.neck.addChild(this.skull);

        this.jaw = makePart(30, 16, -2.5F, 0.0F, -6.0F, 5.0F, 2.0F, 6.0F, 0.0F, false);
        this.jaw.setPos(0.0F, 1.6F, -0.4F);
        this.skull.addChild(this.jaw);

        this.upperTeeth = makePart(54, 16, -2.5F, 0.0F, -0.5F, 5.0F, 1.0F, 1.0F, 0.0F, false);
        this.upperTeeth.setPos(0.0F, 1.5F, -6.4F);
        this.skull.addChild(this.upperTeeth);

        this.lowerTeeth = makePart(54, 16, -2.5F, -0.9F, -0.5F, 5.0F, 1.0F, 1.0F, 0.0F, true);
        this.lowerTeeth.setPos(0.0F, 0.1F, -5.5F);
        this.jaw.addChild(this.lowerTeeth);

        this.mandibleRight = makePart(68, 16, -0.5F, -1.0F, -4.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
        this.mandibleRight.setPos(-3.4F, 0.9F, -5.6F);
        this.skull.addChild(this.mandibleRight);

        this.mandibleLeft = makePart(68, 16, -0.5F, -1.0F, -4.0F, 1.0F, 2.0F, 4.0F, 0.0F, true);
        this.mandibleLeft.setPos(3.4F, 0.9F, -5.6F);
        this.skull.addChild(this.mandibleLeft);

        this.eyeR1 = makePart(80, 16, -0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.05F, false);
        this.eyeR1.setPos(-2.1F, -1.2F, -6.9F);
        this.skull.addChild(this.eyeR1);
        this.eyeR2 = makePart(80, 16, -0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.04F, false);
        this.eyeR2.setPos(-1.1F, -2.0F, -6.9F);
        this.skull.addChild(this.eyeR2);
        this.eyeL1 = makePart(80, 16, -0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.05F, true);
        this.eyeL1.setPos(2.1F, -1.2F, -6.9F);
        this.skull.addChild(this.eyeL1);
        this.eyeL2 = makePart(80, 16, -0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.04F, true);
        this.eyeL2.setPos(1.1F, -2.0F, -6.9F);
        this.skull.addChild(this.eyeL2);

        // Front reaching arms
        this.frontArmR = makePart(0, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, false);
        this.frontArmR.setPos(-4.6F, -0.6F, -6.2F);
        this.thorax.addChild(this.frontArmR);
        this.frontForeR = makePart(10, 32, -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
        this.frontForeR.setPos(0.0F, 7.6F, 0.0F);
        this.frontArmR.addChild(this.frontForeR);
        this.frontHandR = makePart(20, 32, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.02F, false);
        this.frontHandR.setPos(0.0F, 8.6F, 0.0F);
        this.frontForeR.addChild(this.frontHandR);
        this.frontClawR1 = makePart(30, 32, -0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, false);
        this.frontClawR1.setPos(-0.6F, 2.7F, -0.4F);
        this.frontHandR.addChild(this.frontClawR1);
        this.frontClawR2 = makePart(30, 32, -0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, false);
        this.frontClawR2.setPos(0.6F, 2.7F, -0.4F);
        this.frontHandR.addChild(this.frontClawR2);

        this.frontArmL = makePart(0, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, true);
        this.frontArmL.setPos(4.6F, -0.6F, -6.2F);
        this.thorax.addChild(this.frontArmL);
        this.frontForeL = makePart(10, 32, -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, true);
        this.frontForeL.setPos(0.0F, 7.6F, 0.0F);
        this.frontArmL.addChild(this.frontForeL);
        this.frontHandL = makePart(20, 32, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.02F, true);
        this.frontHandL.setPos(0.0F, 8.6F, 0.0F);
        this.frontForeL.addChild(this.frontHandL);
        this.frontClawL1 = makePart(30, 32, -0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, true);
        this.frontClawL1.setPos(-0.6F, 2.7F, -0.4F);
        this.frontHandL.addChild(this.frontClawL1);
        this.frontClawL2 = makePart(30, 32, -0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, true);
        this.frontClawL2.setPos(0.6F, 2.7F, -0.4F);
        this.frontHandL.addChild(this.frontClawL2);

        // Middle & rear splayed crawling legs
        this.midUpperR = makePart(36, 32, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.midUpperR.setPos(-4.4F, 0.4F, -2.0F);
        this.thorax.addChild(this.midUpperR);
        this.midLowerR = makePart(46, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, false);
        this.midLowerR.setPos(0.0F, 6.7F, 0.0F);
        this.midUpperR.addChild(this.midLowerR);
        this.midFootR = makePart(56, 32, -1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, false);
        this.midFootR.setPos(0.0F, 7.7F, 0.0F);
        this.midLowerR.addChild(this.midFootR);

        this.midUpperL = makePart(36, 32, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, true);
        this.midUpperL.setPos(4.4F, 0.4F, -2.0F);
        this.thorax.addChild(this.midUpperL);
        this.midLowerL = makePart(46, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, true);
        this.midLowerL.setPos(0.0F, 6.7F, 0.0F);
        this.midUpperL.addChild(this.midLowerL);
        this.midFootL = makePart(56, 32, -1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, true);
        this.midFootL.setPos(0.0F, 7.7F, 0.0F);
        this.midLowerL.addChild(this.midFootL);

        this.backUpperR = makePart(36, 32, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.backUpperR.setPos(-3.8F, 0.8F, 1.8F);
        this.pelvis.addChild(this.backUpperR);
        this.backLowerR = makePart(46, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, false);
        this.backLowerR.setPos(0.0F, 6.7F, 0.0F);
        this.backUpperR.addChild(this.backLowerR);
        this.backFootR = makePart(56, 32, -1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, false);
        this.backFootR.setPos(0.0F, 7.7F, 0.0F);
        this.backLowerR.addChild(this.backFootR);

        this.backUpperL = makePart(36, 32, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, true);
        this.backUpperL.setPos(3.8F, 0.8F, 1.8F);
        this.pelvis.addChild(this.backUpperL);
        this.backLowerL = makePart(46, 32, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.0F, true);
        this.backLowerL.setPos(0.0F, 6.7F, 0.0F);
        this.backUpperL.addChild(this.backLowerL);
        this.backFootL = makePart(56, 32, -1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, true);
        this.backFootL.setPos(0.0F, 7.7F, 0.0F);
        this.backLowerL.addChild(this.backFootL);
    }

    private ModelRenderer makePart(int u, int v, float x, float y, float z,
                                   float w, float h, float d, float inflate, boolean mirror) {
        ModelRenderer part = new ModelRenderer(this);
        part.mirror = mirror;
        part.texOffs(u, v).addBox(x, y, z, w, h, d, inflate, mirror);
        return part;
    }

    @Override
    public void setupAnim(CrawlerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float t = ageInTicks;
        float speed = MathHelper.clamp(limbSwingAmount, 0.0F, 1.4F);
        float breath = MathHelper.sin(t * 0.14F);
        float skitter = t * 0.55F + limbSwing * 1.45F;

        float crawlW = entity.animCrawlBlend;
        float ambushW = entity.animAmbushBlend;
        float attackW = entity.animAttackBlend;

        // Low pulsing pelvis
        this.root.y = 14.8F + breath * 0.35F - ambushW * 2.0F;
        this.pelvis.yRot = MathHelper.sin(skitter * 0.5F) * 0.12F * speed;
        this.thorax.xRot = 0.08F + breath * 0.04F - ambushW * 0.25F;
        this.thorax.yRot = -this.pelvis.yRot * 0.85F;

        // Asymmetric rib breathing
        for (int i = 0; i < 3; i++) {
            float rb = MathHelper.sin(t * 0.18F + i * 0.9F) * 0.08F;
            this.ribsLeft[i].zRot = 0.52F + rb;
            this.ribsRight[i].zRot = -0.52F - rb;
        }
        for (int i = 0; i < 5; i++) {
            this.spineRidges[i].xRot = -0.35F + MathHelper.sin(t * 0.22F + i * 0.7F) * 0.06F;
        }

        // Segmented tail sway
        this.tailSeg1.xRot = -0.18F + MathHelper.sin(t * 0.16F) * 0.10F;
        this.tailSeg1.yRot = MathHelper.sin(t * 0.22F) * 0.22F;
        this.tailSeg2.yRot = MathHelper.cos(t * 0.22F) * 0.26F;

        // Head tracking + mandibular clicking
        this.neck.yRot = MathHelper.clamp(netHeadYaw * ((float) Math.PI / 180.0F), -0.8F, 0.8F) * 0.5F;
        this.skull.yRot = MathHelper.clamp(netHeadYaw * ((float) Math.PI / 180.0F), -0.8F, 0.8F) * 0.5F;
        this.skull.xRot = MathHelper.clamp(headPitch * ((float) Math.PI / 180.0F), -0.6F, 0.6F) * 0.7F - 0.12F;
        this.skull.zRot = MathHelper.sin(t * 0.31F) * 0.08F + (attackW * 0.18F);

        float jawOpen = 0.12F + Math.max(0.0F, MathHelper.sin(t * 0.25F)) * 0.16F + attackW * 0.55F + ambushW * 0.42F;
        this.jaw.xRot = jawOpen;
        float mandWave = MathHelper.sin(t * 0.48F) * 0.18F + attackW * 0.35F;
        this.mandibleRight.yRot = -0.22F - mandWave;
        this.mandibleLeft.yRot = 0.22F + mandWave;

        // Front reaching ambush arms
        float armSwing = MathHelper.sin(skitter) * 0.52F * speed;
        float reach = -0.88F - ambushW * 0.55F - attackW * 0.75F;
        this.frontArmR.xRot = reach + armSwing;
        this.frontArmR.zRot = -0.58F - breath * 0.05F;
        this.frontForeR.xRot = -0.55F + Math.abs(armSwing) * 0.25F + attackW * 0.45F;
        this.frontHandR.xRot = 0.25F + attackW * 0.35F;
        this.frontClawR1.xRot = 0.25F + attackW * 0.30F;
        this.frontClawR2.xRot = 0.20F + attackW * 0.30F;

        this.frontArmL.xRot = reach - armSwing;
        this.frontArmL.zRot = 0.58F + breath * 0.05F;
        this.frontForeL.xRot = -0.55F + Math.abs(armSwing) * 0.25F + attackW * 0.45F;
        this.frontHandL.xRot = 0.25F + attackW * 0.35F;
        this.frontClawL1.xRot = 0.25F + attackW * 0.30F;
        this.frontClawL2.xRot = 0.20F + attackW * 0.30F;

        // Splayed insectoid crawling gait (alternating tripod wave)
        float midWave = MathHelper.sin(skitter + 1.57F) * 0.46F * Math.max(speed, crawlW * 0.4F);
        float backWave = MathHelper.sin(skitter + 3.14F) * 0.46F * Math.max(speed, crawlW * 0.4F);

        this.midUpperR.zRot = 0.85F;
        this.midUpperR.xRot = -0.15F + midWave;
        this.midLowerR.zRot = -1.18F;
        this.midFootR.zRot = 0.32F;

        this.midUpperL.zRot = -0.85F;
        this.midUpperL.xRot = -0.15F - midWave;
        this.midLowerL.zRot = 1.18F;
        this.midFootL.zRot = -0.32F;

        this.backUpperR.zRot = 0.78F;
        this.backUpperR.xRot = 0.35F + backWave;
        this.backLowerR.zRot = -1.12F;
        this.backFootR.zRot = 0.30F;

        this.backUpperL.zRot = -0.78F;
        this.backUpperL.xRot = 0.35F - backWave;
        this.backLowerL.zRot = 1.12F;
        this.backFootL.zRot = -0.30F;
        relic[0].zRot = 0.450F - 0.23F * MathHelper.sin(ageInTicks * 0.29F);
        relic[1].zRot = -0.450F + 0.23F * MathHelper.sin(ageInTicks * 0.29F);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
