package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.WatcherEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The Watcher — 44 named ModelRenderer parts (128x128 non-overlapping UV).
 * Towering gaunt trench-silhouette with arched crooked neck, pale mask-like skull,
 * recessed vertical eye slits, floating coat-tail ribbons, and impossibly long spindly fingers.
 * Zero heap allocations inside setupAnim.
 */
@OnlyIn(Dist.CLIENT)
public class WatcherModel extends EntityModel<WatcherEntity> {
    private final ModelRenderer[] relic = new ModelRenderer[2];

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer lowerTorso;
    private final ModelRenderer upperChest;
    private final ModelRenderer collar;
    private final ModelRenderer[] spineSpikes = new ModelRenderer[4];
    private final ModelRenderer[] coatTails = new ModelRenderer[4];
    private final ModelRenderer[] coatTips = new ModelRenderer[4];

    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer brow;
    private final ModelRenderer cheekL, cheekR;
    private final ModelRenderer eyeSlitL, eyeSlitR;
    private final ModelRenderer jaw;

    private final ModelRenderer shoulderR, upperArmR, foreArmR, handR;
    private final ModelRenderer fingerR1, fingerR2, fingerR3;
    private final ModelRenderer shoulderL, upperArmL, foreArmL, handL;
    private final ModelRenderer fingerL1, fingerL2, fingerL3;

    private final ModelRenderer thighR, shinR, footR;
    private final ModelRenderer thighL, shinL, footL;

    public WatcherModel() {
        this.texWidth = 128;
        this.texHeight = 128;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, -1.0F, 0.0F);

        this.pelvis = makePart(0, 0, -3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, 0.0F, false);
        this.pelvis.setPos(0.0F, 0.0F, 0.0F);
        this.root.addChild(this.pelvis);

        this.lowerTorso = makePart(22, 0, -2.5F, -7.0F, -1.5F, 5.0F, 7.0F, 3.0F, 0.0F, false);
        this.lowerTorso.setPos(0.0F, -2.0F, 0.0F);
        this.pelvis.addChild(this.lowerTorso);

        this.upperChest = makePart(40, 0, -3.5F, -10.0F, -2.0F, 7.0F, 10.0F, 4.0F, 0.0F, false);
        this.upperChest.setPos(0.0F, -7.0F, 0.0F);
        this.lowerTorso.addChild(this.upperChest);

        this.collar = makePart(64, 0, -4.0F, -2.5F, -2.5F, 8.0F, 3.0F, 5.0F, 0.05F, false);
        this.collar.setPos(0.0F, -9.8F, 0.0F);
        this.upperChest.addChild(this.collar);

        for (int i = 0; i < 4; i++) {
            ModelRenderer sp = makePart(88, 34, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, 0.0F, (i & 1) == 1);
            sp.setPos(0.0F, -8.5F + i * 2.4F, 1.9F);
            sp.xRot = -0.22F;
            this.upperChest.addChild(sp);
            this.spineSpikes[i] = sp;
        }

        // Elongated coat tails / shroud ribbons
        float[] tailX = new float[]{-2.8F, -0.9F, 0.9F, 2.8F};
        for (int i = 0; i < 4; i++) {
            ModelRenderer ct = makePart(70, 34, -1.5F, 0.0F, -0.5F, 3.0F, 10.0F, 1.0F, 0.0F, i >= 2);
            ct.setPos(tailX[i], 1.5F, 2.2F);
            this.pelvis.addChild(ct);
            this.coatTails[i] = ct;

            ModelRenderer tip = makePart(80, 34, -1.0F, 0.0F, -0.5F, 2.0F, 8.0F, 1.0F, 0.0F, i >= 2);
            tip.setPos(0.0F, 9.6F, 0.0F);
            ct.addChild(tip);
            this.coatTips[i] = tip;
        }

        this.neck = makePart(92, 0, -1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.neck.setPos(0.0F, -10.5F, -0.2F);
        this.upperChest.addChild(this.neck);

        this.skull = makePart(0, 16, -3.0F, -10.0F, -2.5F, 6.0F, 10.0F, 5.0F, 0.0F, false);
        this.skull.setPos(0.0F, -6.5F, -0.4F);
        relic[0] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 7F, 1F, 0F, false);
        relic[0].setPos(-3F, -5F, 0F);
        skull.addChild(relic[0]);
        relic[1] = makePart(0, 108, -0.5F, 0F, -0.5F, 1F, 6F, 1F, 0F, false);
        relic[1].setPos(3F, -5F, 0F);
        skull.addChild(relic[1]);

        this.neck.addChild(this.skull);

        this.brow = makePart(24, 16, -3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, 0.04F, false);
        this.brow.setPos(0.0F, -8.2F, -2.2F);
        this.skull.addChild(this.brow);

        this.cheekR = makePart(42, 16, -1.0F, -2.0F, -1.5F, 2.0F, 4.0F, 3.0F, 0.02F, false);
        this.cheekR.setPos(-2.6F, -4.2F, -1.4F);
        this.skull.addChild(this.cheekR);
        this.cheekL = makePart(42, 16, -1.0F, -2.0F, -1.5F, 2.0F, 4.0F, 3.0F, 0.02F, true);
        this.cheekL.setPos(2.6F, -4.2F, -1.4F);
        this.skull.addChild(this.cheekL);

        this.eyeSlitR = makePart(54, 16, -0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, 0.03F, false);
        this.eyeSlitR.setPos(-1.4F, -6.0F, -2.55F);
        this.skull.addChild(this.eyeSlitR);
        this.eyeSlitL = makePart(54, 16, -0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, 0.03F, true);
        this.eyeSlitL.setPos(1.4F, -6.0F, -2.55F);
        this.skull.addChild(this.eyeSlitL);

        this.jaw = makePart(60, 16, -2.0F, 0.0F, -3.5F, 4.0F, 3.0F, 4.0F, -0.02F, false);
        this.jaw.setPos(0.0F, -0.8F, 0.8F);
        this.skull.addChild(this.jaw);

        // Long spindly arms
        this.shoulderR = makePart(78, 16, -2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
        this.shoulderR.setPos(-5.0F, -9.2F, 0.0F);
        this.upperChest.addChild(this.shoulderR);
        this.upperArmR = makePart(0, 34, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, false);
        this.upperArmR.setPos(-0.4F, 1.2F, 0.0F);
        this.shoulderR.addChild(this.upperArmR);
        this.foreArmR = makePart(10, 34, -1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F, 0.0F, false);
        this.foreArmR.setPos(0.0F, 11.6F, 0.0F);
        this.upperArmR.addChild(this.foreArmR);
        this.handR = makePart(20, 34, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
        this.handR.setPos(0.0F, 12.6F, 0.0F);
        this.foreArmR.addChild(this.handR);
        this.fingerR1 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.fingerR1.setPos(-0.7F, 3.6F, -0.4F);
        this.handR.addChild(this.fingerR1);
        this.fingerR2 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.fingerR2.setPos(0.0F, 3.8F, -0.6F);
        this.handR.addChild(this.fingerR2);
        this.fingerR3 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, false);
        this.fingerR3.setPos(0.7F, 3.6F, -0.4F);
        this.handR.addChild(this.fingerR3);

        this.shoulderL = makePart(78, 16, -2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, true);
        this.shoulderL.setPos(5.0F, -9.2F, 0.0F);
        this.upperChest.addChild(this.shoulderL);
        this.upperArmL = makePart(0, 34, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, true);
        this.upperArmL.setPos(0.4F, 1.2F, 0.0F);
        this.shoulderL.addChild(this.upperArmL);
        this.foreArmL = makePart(10, 34, -1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F, 0.0F, true);
        this.foreArmL.setPos(0.0F, 11.6F, 0.0F);
        this.upperArmL.addChild(this.foreArmL);
        this.handL = makePart(20, 34, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, true);
        this.handL.setPos(0.0F, 12.6F, 0.0F);
        this.foreArmL.addChild(this.handL);
        this.fingerL1 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.fingerL1.setPos(-0.7F, 3.6F, -0.4F);
        this.handL.addChild(this.fingerL1);
        this.fingerL2 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.fingerL2.setPos(0.0F, 3.8F, -0.6F);
        this.handL.addChild(this.fingerL2);
        this.fingerL3 = makePart(30, 34, -0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, 0.0F, true);
        this.fingerL3.setPos(0.7F, 3.6F, -0.4F);
        this.handL.addChild(this.fingerL3);

        // Long thin legs grounded at Y = 24.0
        this.thighR = makePart(36, 34, -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, false);
        this.thighR.setPos(-2.0F, 1.2F, 0.0F);
        this.pelvis.addChild(this.thighR);
        this.shinR = makePart(46, 34, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, false);
        this.shinR.setPos(0.0F, 10.6F, 0.0F);
        this.thighR.addChild(this.shinR);
        this.footR = makePart(56, 34, -1.0F, 0.0F, -2.5F, 2.0F, 2.0F, 4.0F, 0.0F, false);
        this.footR.setPos(0.0F, 11.2F, 0.0F);
        this.shinR.addChild(this.footR);

        this.thighL = makePart(36, 34, -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, true);
        this.thighL.setPos(2.0F, 1.2F, 0.0F);
        this.pelvis.addChild(this.thighL);
        this.shinL = makePart(46, 34, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, true);
        this.shinL.setPos(0.0F, 10.6F, 0.0F);
        this.thighL.addChild(this.shinL);
        this.footL = makePart(56, 34, -1.0F, 0.0F, -2.5F, 2.0F, 2.0F, 4.0F, 0.0F, true);
        this.footL.setPos(0.0F, 11.2F, 0.0F);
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
    public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float t = ageInTicks;
        float sway = MathHelper.sin(t * 0.055F);
        float breath = MathHelper.sin(t * 0.085F);
        float lean = entity.animLeanBlend;
        float stare = entity.animStareBlend;

        this.root.y = -1.0F + breath * 0.25F;
        this.lowerTorso.zRot = lean * 0.22F + sway * 0.03F;
        this.upperChest.xRot = 0.08F + breath * 0.025F + stare * 0.08F;
        this.upperChest.zRot = lean * 0.16F;

        // Crooked hypnotic neck & head tilt when stared at
        float yawRad = MathHelper.clamp(netHeadYaw * ((float) Math.PI / 180.0F), -1.1F, 1.1F);
        float pitchRad = MathHelper.clamp(headPitch * ((float) Math.PI / 180.0F), -0.6F, 0.6F);
        this.neck.yRot = yawRad * 0.4F;
        this.neck.zRot = lean * 0.25F + stare * 0.32F;
        this.skull.yRot = yawRad * 0.6F;
        this.skull.xRot = pitchRad * 0.65F;
        this.skull.zRot = sway * 0.08F + stare * -0.45F;

        // Silent drop of elongated jaw while locked in gaze
        this.jaw.xRot = stare * 0.52F + Math.max(0.0F, breath) * 0.05F;

        // Eerily still elongated arms with faint finger twitch
        float armDrift = MathHelper.sin(t * 0.07F) * 0.04F;
        this.upperArmR.zRot = 0.08F + armDrift;
        this.upperArmR.xRot = -0.06F - stare * 0.18F;
        this.foreArmR.xRot = -0.14F;
        this.fingerR1.xRot = 0.12F + MathHelper.sin(t * 0.28F) * 0.08F;
        this.fingerR2.xRot = 0.16F + MathHelper.cos(t * 0.24F) * 0.08F;
        this.fingerR3.xRot = 0.12F - MathHelper.sin(t * 0.31F) * 0.08F;

        this.upperArmL.zRot = -0.08F - armDrift;
        this.upperArmL.xRot = -0.06F - stare * 0.18F;
        this.foreArmL.xRot = -0.14F;
        this.fingerL1.xRot = 0.12F - MathHelper.sin(t * 0.28F) * 0.08F;
        this.fingerL2.xRot = 0.16F - MathHelper.cos(t * 0.24F) * 0.08F;
        this.fingerL3.xRot = 0.12F + MathHelper.sin(t * 0.31F) * 0.08F;

        // Drifting trench coat tails
        for (int i = 0; i < 4; i++) {
            float wave = MathHelper.sin(t * 0.09F + i * 0.85F);
            this.coatTails[i].xRot = 0.12F + wave * 0.09F;
            this.coatTips[i].xRot = 0.08F + MathHelper.cos(t * 0.09F + i * 0.85F) * 0.12F;
        }
        relic[0].zRot = -0.090F - 0.08F * MathHelper.sin(ageInTicks * 0.09F);
        relic[1].zRot = 0.090F + 0.08F * MathHelper.sin(ageInTicks * 0.09F);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
