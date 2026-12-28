package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.FrenziedEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Pose;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Полностью переработанная хищная 3D-модель Безумца (65 именованных ModelRenderer, 128x128 UV, отступ 2px):
 * - Сгорбленный скелет: root -> pelvis -> lowerSpine -> midSpine -> tornRibcage -> neck -> skull;
 * - 8 асимметричных костяных шипов вдоль всего позвоночника (spineSpike1..8);
 * - Разорванная грудная клетка с пульсирующим открытым ядром и отдельными рёбрами (ribLeft1..4, ribRight1..4);
 * - Двойная челюсть: outerJaw (outerLowerTeeth) + выдвигающаяся хищная innerJaw (innerFangs);
 * - Массивные 3-сегментные лапы с 4 серповидными когтями и 3-сегментные ноги с обратной пяткой (hock);
 * - Сложные рваные анимации рывка (STATE_FRENZY), крика (STATE_ALERT), Pose.CROUCHING и предсмертных судорог.
 */
@OnlyIn(Dist.CLIENT)
public class FrenziedModel extends EntityModel<FrenziedEntity> {
    private final ModelRenderer[] relic = new ModelRenderer[2];

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer lowerSpine;
    private final ModelRenderer midSpine;
    private final ModelRenderer tornRibcage;
    private final ModelRenderer leftChestWall;
    private final ModelRenderer rightChestWall;
    private final ModelRenderer exposedCore;
    private final ModelRenderer scapulaSpurLeft;
    private final ModelRenderer scapulaSpurRight;

    private final ModelRenderer spineSpike1;
    private final ModelRenderer spineSpike2;
    private final ModelRenderer spineSpike3;
    private final ModelRenderer spineSpike4;
    private final ModelRenderer spineSpike5;
    private final ModelRenderer spineSpike6;
    private final ModelRenderer spineSpike7;
    private final ModelRenderer spineSpike8;

    private final ModelRenderer ribLeft1;
    private final ModelRenderer ribLeft2;
    private final ModelRenderer ribLeft3;
    private final ModelRenderer ribLeft4;
    private final ModelRenderer ribRight1;
    private final ModelRenderer ribRight2;
    private final ModelRenderer ribRight3;
    private final ModelRenderer ribRight4;

    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer browCrest;
    private final ModelRenderer cheekboneLeft;
    private final ModelRenderer cheekboneRight;
    private final ModelRenderer eyeSocketLeft;
    private final ModelRenderer eyeSocketRight;
    private final ModelRenderer upperTeeth;
    private final ModelRenderer outerJaw;
    private final ModelRenderer outerLowerTeeth;
    private final ModelRenderer innerJaw;
    private final ModelRenderer innerFangs;

    private final ModelRenderer upperArmRight;
    private final ModelRenderer foreArmRight;
    private final ModelRenderer pawRight;
    private final ModelRenderer sickleClawRight1;
    private final ModelRenderer sickleClawRight2;
    private final ModelRenderer sickleClawRight3;
    private final ModelRenderer sickleClawRight4;

    private final ModelRenderer upperArmLeft;
    private final ModelRenderer foreArmLeft;
    private final ModelRenderer pawLeft;
    private final ModelRenderer sickleClawLeft1;
    private final ModelRenderer sickleClawLeft2;
    private final ModelRenderer sickleClawLeft3;
    private final ModelRenderer sickleClawLeft4;

    private final ModelRenderer thighRight;
    private final ModelRenderer shinRight;
    private final ModelRenderer hockRight;
    private final ModelRenderer footRight;
    private final ModelRenderer toeClawRight1;
    private final ModelRenderer toeClawRight2;

    private final ModelRenderer thighLeft;
    private final ModelRenderer shinLeft;
    private final ModelRenderer hockLeft;
    private final ModelRenderer footLeft;
    private final ModelRenderer toeClawLeft1;
    private final ModelRenderer toeClawLeft2;

    private final ModelRenderer[] leftRibs;
    private final ModelRenderer[] rightRibs;
    private final ModelRenderer[] spikes;

    public FrenziedModel() {
        this.texWidth = 256;
        this.texHeight = 256;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, 0.0F, 0.0F);

        // Таз (6x4x4) — UV (26, 17)
        this.pelvis = makePart(134, 4, -3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, 0.0F, false);
        this.pelvis.setPos(0.0F, 4.8F, 0.0F);
        this.root.addChild(this.pelvis);

        // Нижний отдел позвоночника (5x4x3) — UV (72, 17)
        this.lowerSpine = makePart(212, 4, -2.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F, 0.0F, false);
        this.lowerSpine.setPos(0.0F, -2.0F, 0.25F);
        this.pelvis.addChild(this.lowerSpine);

        // Средний отдел позвоночника (5x4x3) — UV (90, 17)
        this.midSpine = makePart(232, 4, -2.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F, 0.0F, false);
        this.midSpine.setPos(0.0F, -4.0F, -0.25F);
        this.lowerSpine.addChild(this.midSpine);

        // Разорванная грудная клетка (задняя стенка 8x8x2) — UV (72, 2)
        this.tornRibcage = makePart(82, 4, -4.0F, -8.0F, 0.6F, 8.0F, 8.0F, 2.0F, 0.0F, false);
        this.tornRibcage.setPos(0.0F, -4.0F, -0.35F);
        this.midSpine.addChild(this.tornRibcage);

        // Боковые рваные стенки груди (2x8x4) — UV (58, 2)
        this.rightChestWall = makePart(66, 4, -1.0F, -8.0F, -2.0F, 2.0F, 8.0F, 4.0F, 0.02F, false);
        this.rightChestWall.setPos(-3.4F, 0.0F, -1.2F);
        this.rightChestWall.yRot = 0.22F;
        this.tornRibcage.addChild(this.rightChestWall);

        this.leftChestWall = makePart(66, 4, -1.0F, -8.0F, -2.0F, 2.0F, 8.0F, 4.0F, 0.02F, true);
        this.leftChestWall.setPos(3.4F, 0.0F, -1.2F);
        this.leftChestWall.yRot = -0.22F;
        this.tornRibcage.addChild(this.leftChestWall);

        // Пульсирующее разорванное ядро плоти (4x5x3) — UV (48, 17)
        this.exposedCore = makePart(158, 4, -2.0F, -2.5F, -1.5F, 4.0F, 5.0F, 3.0F, 0.02F, false);
        this.exposedCore.setPos(0.0F, -4.1F, -0.9F);
        this.tornRibcage.addChild(this.exposedCore);

        // 8 асимметричных костяных шипов вдоль позвоночника (2x2x4) — UV (50, 27)
        this.spineSpike1 = attachSpike(this.lowerSpine, -0.25F, -1.4F, 1.55F, 0.42F, -0.18F);
        this.spineSpike2 = attachSpike(this.lowerSpine, 0.30F, -3.2F, 1.55F, 0.36F, 0.14F);
        this.spineSpike3 = attachSpike(this.midSpine, -0.35F, -1.2F, 1.55F, 0.48F, 0.20F);
        this.spineSpike4 = attachSpike(this.midSpine, 0.20F, -3.0F, 1.55F, 0.40F, -0.16F);
        this.spineSpike5 = attachSpike(this.tornRibcage, -0.30F, -1.2F, 2.65F, 0.50F, 0.18F);
        this.spineSpike6 = attachSpike(this.tornRibcage, 0.35F, -3.3F, 2.65F, 0.44F, -0.22F);
        this.spineSpike7 = attachSpike(this.tornRibcage, -0.15F, -5.4F, 2.65F, 0.38F, 0.14F);
        this.spineSpike8 = attachSpike(this.tornRibcage, 0.28F, -7.2F, 2.65F, 0.32F, -0.12F);
        this.spikes = new ModelRenderer[]{
                this.spineSpike1, this.spineSpike2, this.spineSpike3, this.spineSpike4,
                this.spineSpike5, this.spineSpike6, this.spineSpike7, this.spineSpike8
        };

        // 8 выступающих рваных рёбер (3x1x4) — UV (74, 27)
        this.ribRight1 = makeRib(false, -3.95F, -7.0F);
        this.ribRight2 = makeRib(false, -3.95F, -5.1F);
        this.ribRight3 = makeRib(false, -3.95F, -3.2F);
        this.ribRight4 = makeRib(false, -3.95F, -1.3F);
        this.ribLeft1 = makeRib(true, 3.95F, -7.0F);
        this.ribLeft2 = makeRib(true, 3.95F, -5.1F);
        this.ribLeft3 = makeRib(true, 3.95F, -3.2F);
        this.ribLeft4 = makeRib(true, 3.95F, -1.3F);
        this.leftRibs = new ModelRenderer[]{this.ribLeft1, this.ribLeft2, this.ribLeft3, this.ribLeft4};
        this.rightRibs = new ModelRenderer[]{this.ribRight1, this.ribRight2, this.ribRight3, this.ribRight4};

        // Плечевые костяные отростки (3x3x3) — UV (36, 27)
        this.scapulaSpurRight = makePart(40, 21, -1.5F, -2.5F, -1.5F, 3.0F, 3.0F, 3.0F, 0.025F, false);
        this.scapulaSpurRight.setPos(-4.5F, -7.8F, -0.4F);
        this.scapulaSpurRight.zRot = -0.34F;
        this.tornRibcage.addChild(this.scapulaSpurRight);

        this.scapulaSpurLeft = makePart(40, 21, -1.5F, -2.5F, -1.5F, 3.0F, 3.0F, 3.0F, 0.025F, true);
        this.scapulaSpurLeft.setPos(4.5F, -7.8F, -0.4F);
        this.scapulaSpurLeft.zRot = 0.34F;
        this.tornRibcage.addChild(this.scapulaSpurLeft);

        // Шея (4x3x4) — UV (108, 17)
        this.neck = makePart(4, 21, -2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
        this.neck.setPos(0.0F, -8.0F, -1.4F);
        this.tornRibcage.addChild(this.neck);

        // Череп (8x6x7) — UV (2, 2)
        this.skull = makePart(4, 4, -4.0F, -6.0F, -3.5F, 8.0F, 6.0F, 7.0F, 0.0F, false);
        this.skull.setPos(0.0F, -2.7F, -1.4F);
        relic[0] = makePart(0, 108, -0.5F, -7F, -1.0F, 1F, 7F, 2F, 0F, false);
        relic[0].setPos(-3F, -3F, 0F);
        skull.addChild(relic[0]);
        relic[1] = makePart(0, 108, -0.5F, -5F, -1.0F, 1F, 5F, 2F, 0F, false);
        relic[1].setPos(3F, -3F, 0F);
        skull.addChild(relic[1]);

        this.neck.addChild(this.skull);

        // Надбровный гребень (8x2x2) — UV (2, 35)
        this.browCrest = makePart(152, 21, -4.0F, 0.0F, -2.0F, 8.0F, 2.0F, 2.0F, 0.03F, false);
        this.browCrest.setPos(0.0F, -5.6F, -2.85F);
        this.skull.addChild(this.browCrest);

        // Скулы (2x2x3) — UV (90, 27)
        this.cheekboneRight = makePart(124, 21, -1.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, 0.02F, false);
        this.cheekboneRight.setPos(-3.5F, -2.3F, -2.2F);
        this.skull.addChild(this.cheekboneRight);

        this.cheekboneLeft = makePart(124, 21, -1.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, 0.02F, true);
        this.cheekboneLeft.setPos(3.5F, -2.3F, -2.2F);
        this.skull.addChild(this.cheekboneLeft);

        // Асимметричные безумные глазницы (2x2x1) — UV (24, 35)
        this.eyeSocketRight = makePart(176, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.02F, false);
        this.eyeSocketRight.setPos(-2.2F, -3.7F, -3.55F);
        this.skull.addChild(this.eyeSocketRight);

        this.eyeSocketLeft = makePart(176, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.02F, true);
        this.eyeSocketLeft.setPos(1.85F, -3.4F, -3.55F);
        this.skull.addChild(this.eyeSocketLeft);

        // Верхние зубы (4x1x1) — UV (52, 35)
        this.upperTeeth = makePart(196, 21, -2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, 0.02F, false);
        this.upperTeeth.setPos(0.0F, -0.55F, -3.35F);
        this.skull.addChild(this.upperTeeth);

        // ДВОЙНАЯ ЧЕЛЮСТЬ 1: внешняя вывихивающаяся челюсть (6x3x5) — UV (2, 17)
        this.outerJaw = makePart(176, 4, -3.0F, 0.0F, -4.3F, 6.0F, 3.0F, 5.0F, -0.02F, false);
        this.outerJaw.setPos(0.0F, -0.75F, 0.85F);
        this.skull.addChild(this.outerJaw);

        // Нижние внешние зубы (4x1x1) — UV (40, 35)
        this.outerLowerTeeth = makePart(210, 21, -2.0F, -0.8F, -0.5F, 4.0F, 1.0F, 1.0F, 0.02F, false);
        this.outerLowerTeeth.setPos(0.0F, 0.05F, -4.05F);
        this.outerJaw.addChild(this.outerLowerTeeth);

        // ДВОЙНАЯ ЧЕЛЮСТЬ 2: внутренняя выдвигающаяся глоточная челюсть (4x2x4) — UV (2, 27)
        this.innerJaw = makePart(56, 21, -2.0F, -1.0F, -3.5F, 4.0F, 2.0F, 4.0F, -0.03F, false);
        this.innerJaw.setPos(0.0F, -0.45F, -0.4F);
        this.skull.addChild(this.innerJaw);

        this.innerFangs = makePart(224, 21, -1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, 0.02F, false);
        this.innerFangs.setPos(0.0F, -0.6F, -3.55F);
        this.innerJaw.addChild(this.innerFangs);

        // Массивная 3-сегментная правая лапа + 4 серповидных когтя
        this.upperArmRight = makePart(38, 4, -1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, 0.0F, false);
        this.upperArmRight.setPos(-5.4F, -7.5F, -0.6F);
        this.tornRibcage.addChild(this.upperArmRight);

        this.foreArmRight = makePart(54, 4, -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, false);
        this.foreArmRight.setPos(0.0F, 9.6F, 0.0F);
        this.upperArmRight.addChild(this.foreArmRight);

        this.pawRight = makePart(138, 21, -1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F, 0.02F, false);
        this.pawRight.setPos(0.0F, 10.6F, -0.25F);
        this.foreArmRight.addChild(this.pawRight);

        this.sickleClawRight1 = makeSickleClaw(-1.15F, 2.6F, -0.75F, -0.42F, -0.18F, false);
        this.sickleClawRight2 = makeSickleClaw(0.0F, 2.65F, -0.95F, -0.58F, 0.0F, false);
        this.sickleClawRight3 = makeSickleClaw(1.15F, 2.6F, -0.70F, -0.38F, 0.18F, false);
        this.sickleClawRight4 = makeSickleClaw(1.45F, 1.5F, -0.50F, -0.55F, 0.62F, false);
        this.pawRight.addChild(this.sickleClawRight1);
        this.pawRight.addChild(this.sickleClawRight2);
        this.pawRight.addChild(this.sickleClawRight3);
        this.pawRight.addChild(this.sickleClawRight4);

        // Массивная 3-сегментная левая лапа + 4 серповидных когтя (mirror UV)
        this.upperArmLeft = makePart(38, 4, -1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, 0.0F, true);
        this.upperArmLeft.setPos(5.4F, -7.5F, -0.6F);
        this.tornRibcage.addChild(this.upperArmLeft);

        this.foreArmLeft = makePart(54, 4, -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, true);
        this.foreArmLeft.setPos(0.0F, 9.6F, 0.0F);
        this.upperArmLeft.addChild(this.foreArmLeft);

        this.pawLeft = makePart(138, 21, -1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F, 0.02F, true);
        this.pawLeft.setPos(0.0F, 10.6F, -0.25F);
        this.foreArmLeft.addChild(this.pawLeft);

        this.sickleClawLeft1 = makeSickleClaw(-1.15F, 2.6F, -0.70F, -0.38F, -0.18F, true);
        this.sickleClawLeft2 = makeSickleClaw(0.0F, 2.65F, -0.95F, -0.58F, 0.0F, true);
        this.sickleClawLeft3 = makeSickleClaw(1.15F, 2.6F, -0.75F, -0.42F, 0.18F, true);
        this.sickleClawLeft4 = makeSickleClaw(-1.45F, 1.5F, -0.50F, -0.55F, -0.62F, true);
        this.pawLeft.addChild(this.sickleClawLeft1);
        this.pawLeft.addChild(this.sickleClawLeft2);
        this.pawLeft.addChild(this.sickleClawLeft3);
        this.pawLeft.addChild(this.sickleClawLeft4);

        // 3-сегментные пальцеходящие ноги с обратной пяткой (hock) и когтями
        this.thighRight = makePart(106, 4, -1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, 0.0F, false);
        this.thighRight.setPos(-2.4F, 1.0F, 0.0F);
        this.pelvis.addChild(this.thighRight);

        this.shinRight = makePart(122, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.shinRight.setPos(0.0F, 6.7F, 0.0F);
        this.thighRight.addChild(this.shinRight);

        this.hockRight = makePart(76, 21, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.02F, false);
        this.hockRight.setPos(0.0F, 6.7F, 0.4F);
        this.shinRight.addChild(this.hockRight);

        this.footRight = makePart(88, 21, -1.5F, 0.0F, -2.5F, 3.0F, 2.0F, 4.0F, 0.02F, false);
        this.footRight.setPos(0.0F, 3.5F, -0.6F);
        this.hockRight.addChild(this.footRight);

        this.toeClawRight1 = makeToeClaw(-0.85F, false);
        this.toeClawRight2 = makeToeClaw(0.85F, false);
        this.footRight.addChild(this.toeClawRight1);
        this.footRight.addChild(this.toeClawRight2);

        this.thighLeft = makePart(106, 4, -1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, 0.0F, true);
        this.thighLeft.setPos(2.4F, 1.0F, 0.0F);
        this.pelvis.addChild(this.thighLeft);

        this.shinLeft = makePart(122, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, true);
        this.shinLeft.setPos(0.0F, 6.7F, 0.0F);
        this.thighLeft.addChild(this.shinLeft);

        this.hockLeft = makePart(76, 21, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.02F, true);
        this.hockLeft.setPos(0.0F, 6.7F, 0.4F);
        this.shinLeft.addChild(this.hockLeft);

        this.footLeft = makePart(88, 21, -1.5F, 0.0F, -2.5F, 3.0F, 2.0F, 4.0F, 0.02F, true);
        this.footLeft.setPos(0.0F, 3.5F, -0.6F);
        this.hockLeft.addChild(this.footLeft);

        this.toeClawLeft1 = makeToeClaw(-0.85F, true);
        this.toeClawLeft2 = makeToeClaw(0.85F, true);
        this.footLeft.addChild(this.toeClawLeft1);
        this.footLeft.addChild(this.toeClawLeft2);
    }

    private ModelRenderer makePart(int u, int v, float x, float y, float z,
                                   float w, float h, float d, float def, boolean mirror) {
        ModelRenderer part = new ModelRenderer(this);
        part.texOffs(u, v).addBox(x, y, z, w, h, d, def, mirror);
        return part;
    }

    private ModelRenderer attachSpike(ModelRenderer parent, float x, float y, float z, float xRot, float zRot) {
        ModelRenderer s = makePart(24, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, 0.02F, false);
        s.setPos(x, y, z);
        s.xRot = xRot;
        s.zRot = zRot;
        parent.addChild(s);
        return s;
    }

    private ModelRenderer makeRib(boolean isLeft, float xPos, float yPos) {
        float bx = isLeft ? -1.9F : -1.1F;
        ModelRenderer r = makePart(106, 21, bx, -0.5F, -2.2F, 3.0F, 1.0F, 4.0F, 0.025F, isLeft);
        r.setPos(xPos, yPos, -1.2F);
        r.zRot = isLeft ? -0.22F : 0.22F;
        r.yRot = isLeft ? -0.18F : 0.18F;
        this.tornRibcage.addChild(r);
        return r;
    }

    private ModelRenderer makeSickleClaw(float x, float y, float z, float xRot, float zRot, boolean mirror) {
        ModelRenderer c = makePart(202, 4, -0.5F, 0.0F, -1.0F, 1.0F, 6.0F, 2.0F, 0.02F, mirror);
        c.setPos(x, y, z);
        c.xRot = xRot;
        c.zRot = zRot;
        return c;
    }

    private ModelRenderer makeToeClaw(float x, boolean mirror) {
        ModelRenderer t = makePart(186, 21, -0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, 0.02F, mirror);
        t.setPos(x, 1.15F, -2.45F);
        t.xRot = 0.10F;
        return t;
    }

    @Override
    public void setupAnim(FrenziedEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        int state = entity.getFrenzyState();
        float baseYaw = netHeadYaw * ((float) Math.PI / 180.0F);
        float basePitch = headPitch * ((float) Math.PI / 180.0F);

        float alertB = MathHelper.clamp(entity.animAlertBlend, 0.0F, 1.0F);
        float frenzyB = MathHelper.clamp(entity.animFrenzyBlend, 0.0F, 1.0F);
        float invB = MathHelper.clamp(entity.animInvestigateBlend, 0.0F, 1.0F);
        float retB = MathHelper.clamp(entity.animRetreatBlend, 0.0F, 1.0F);
        float crouchB = MathHelper.clamp(entity.animCrouchBlend, 0.0F, 1.0F);
        float atkRaw = MathHelper.clamp(entity.getAttackAnimTicks() / 10.0F, 0.0F, 1.0F);
        float atkEase = MathHelper.sin(atkRaw * (float) Math.PI);
        float hurtRaw = MathHelper.clamp(entity.hurtTime / 10.0F, 0.0F, 1.0F);
        float spawnRaw = MathHelper.clamp(entity.getSpawnAnimTicks() / 16.0F, 0.0F, 1.0F);
        float spawnEase = spawnRaw * spawnRaw;

        this.tornRibcage.zRot = 0.0F;
        this.midSpine.zRot = 0.0F;
        this.lowerSpine.zRot = 0.0F;

        // Asymmetric heavy rib breathing & exposed core pulse
        float corePulse = MathHelper.sin(ageInTicks * (state == FrenziedEntity.STATE_FRENZY ? 0.55F : 0.22F));
        this.exposedCore.z = -0.9F - corePulse * 0.45F;
        for (int i = 0; i < 4; i++) {
            float lB = MathHelper.sin(ageInTicks * 0.19F + i * 0.45F) * 0.085F;
            float rB = MathHelper.sin(ageInTicks * 0.18F + i * 0.50F + 0.3F) * 0.085F;
            this.leftRibs[i].zRot = -0.22F - lB;
            this.rightRibs[i].zRot = 0.22F + rB;
        }
        float bristle = hurtRaw * 0.28F;
        for (int i = 0; i < this.spikes.length; i++) {
            this.spikes[i].xRot = (0.36F + (i % 3) * 0.06F) + MathHelper.sin(ageInTicks * 0.24F + i * 0.7F) * 0.05F + bristle;
        }

        // 1. Base lurking / walking pose
        float breath = MathHelper.sin(ageInTicks * 0.16F) * 0.045F;
        float periodicTwitch = ((ageInTicks % 48.0F) < 6.0F)
                ? (MathHelper.sin(ageInTicks * 5.2F) * 0.56F)
                : (0.62F + MathHelper.sin(ageInTicks * 0.06F) * 0.12F);
        float walk = MathHelper.cos(limbSwing * 0.6662F) * 0.72F * MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);

        float lSpineX = 0.12F + breath * 0.4F;
        float mSpineX = 0.15F + breath * 0.4F;
        float ribX = 0.18F + breath;
        float neckX = -0.08F;
        float neckZ = ((ageInTicks % 48.0F) < 6.0F) ? MathHelper.cos(ageInTicks * 5.8F) * 0.18F : 0.0F;
        float skullY = baseYaw;
        float skullX = basePitch - 0.08F;
        float skullZ = periodicTwitch;
        float outerJawX = 0.20F + Math.max(0.0F, MathHelper.sin(ageInTicks * 0.25F) * 0.20F);
        float innerJawZ = -0.45F - Math.max(0.0F, MathHelper.sin(ageInTicks * 0.20F) * 0.55F);
        float innerJawX = 0.08F;

        float legWave = walk;
        float legBend = 0.20F;
        float rArmX = -0.28F - walk * 0.50F;
        float lArmX = -0.28F + walk * 0.50F;
        float rForeX = -0.38F;
        float lForeX = -0.38F;
        float rPawX = -0.18F;
        float lPawX = -0.18F;
        float rArmZ = 0.16F;
        float lArmZ = -0.16F;

        // 2. Smoothly blend INVESTIGATE prowl/sniff pose
        if (invB > 0.005F) {
            float scan = MathHelper.sin(ageInTicks * 0.19F);
            ribX = MathHelper.lerp(invB, ribX, 0.34F);
            neckX = MathHelper.lerp(invB, neckX, 0.16F);
            skullY = MathHelper.lerp(invB, skullY, baseYaw + scan * 0.52F);
            skullZ = MathHelper.lerp(invB, skullZ, scan * 0.32F);
            outerJawX = MathHelper.lerp(invB, outerJawX, 0.42F);
            innerJawZ = MathHelper.lerp(invB, innerJawZ, -1.05F);
            legBend = MathHelper.lerp(invB, legBend, 0.30F);
        }

        // 3. Smoothly blend ALERT shriek pose
        if (alertB > 0.005F) {
            float spasm = MathHelper.sin(ageInTicks * 5.2F) * 0.34F;
            lSpineX = MathHelper.lerp(alertB, lSpineX, -0.06F);
            mSpineX = MathHelper.lerp(alertB, mSpineX, -0.10F);
            ribX = MathHelper.lerp(alertB, ribX, -0.14F + spasm * 0.18F);
            neckX = MathHelper.lerp(alertB, neckX, -0.25F + spasm * 0.20F);
            skullY = MathHelper.lerp(alertB, skullY, baseYaw + spasm * 0.55F);
            skullX = MathHelper.lerp(alertB, skullX, -0.44F + MathHelper.cos(ageInTicks * 5.4F) * 0.14F);
            skullZ = MathHelper.lerp(alertB, skullZ, spasm);
            outerJawX = MathHelper.lerp(alertB, outerJawX, 1.05F + MathHelper.sin(ageInTicks * 4.5F) * 0.14F);
            innerJawZ = MathHelper.lerp(alertB, innerJawZ, -2.2F - MathHelper.abs(MathHelper.sin(ageInTicks * 3.8F)) * 1.1F);
            innerJawX = MathHelper.lerp(alertB, innerJawX, 0.38F);
            rArmX = MathHelper.lerp(alertB, rArmX, -1.78F);
            lArmX = MathHelper.lerp(alertB, lArmX, -1.78F);
            rForeX = MathHelper.lerp(alertB, rForeX, -0.52F);
            lForeX = MathHelper.lerp(alertB, lForeX, -0.52F);
            rPawX = MathHelper.lerp(alertB, rPawX, -0.35F + spasm * 0.35F);
            lPawX = MathHelper.lerp(alertB, lPawX, -0.35F - spasm * 0.35F);
            rArmZ = MathHelper.lerp(alertB, rArmZ, 0.74F + spasm * 0.42F);
            lArmZ = MathHelper.lerp(alertB, lArmZ, -0.74F - spasm * 0.42F);
            legWave = MathHelper.lerp(alertB, legWave, 0.0F);
            legBend = MathHelper.lerp(alertB, legBend, 0.25F);
        }

        // 4. Smoothly blend FRENZY light-speed chase pose
        if (frenzyB > 0.005F) {
            float fastCycle = limbSwing * 0.75F + ageInTicks * 0.65F;
            float twitch = MathHelper.sin(ageInTicks * 4.4F) * 0.30F;
            lSpineX = MathHelper.lerp(frenzyB, lSpineX, 0.18F);
            mSpineX = MathHelper.lerp(frenzyB, mSpineX, 0.24F);
            ribX = MathHelper.lerp(frenzyB, ribX, 0.28F);
            neckX = MathHelper.lerp(frenzyB, neckX, -0.28F);
            neckZ = MathHelper.lerp(frenzyB, neckZ, twitch * 0.45F);
            skullY = MathHelper.lerp(frenzyB, skullY, baseYaw + MathHelper.cos(ageInTicks * 3.6F) * 0.22F);
            skullX = MathHelper.lerp(frenzyB, skullX, basePitch - 0.18F);
            skullZ = MathHelper.lerp(frenzyB, skullZ, twitch);
            outerJawX = MathHelper.lerp(frenzyB, outerJawX, 0.90F + MathHelper.sin(ageInTicks * 3.1F) * 0.20F);
            innerJawZ = MathHelper.lerp(frenzyB, innerJawZ, -1.9F - MathHelper.sin(ageInTicks * 2.8F) * 0.8F);
            innerJawX = MathHelper.lerp(frenzyB, innerJawX, 0.26F);
            legWave = MathHelper.lerp(frenzyB, legWave, MathHelper.cos(fastCycle) * 1.02F);
            legBend = MathHelper.lerp(frenzyB, legBend, 0.28F);
            rArmX = MathHelper.lerp(frenzyB, rArmX, -1.55F + MathHelper.cos(fastCycle + (float) Math.PI) * 0.90F);
            lArmX = MathHelper.lerp(frenzyB, lArmX, -1.55F + MathHelper.cos(fastCycle) * 0.90F);
            rForeX = MathHelper.lerp(frenzyB, rForeX, -0.68F);
            lForeX = MathHelper.lerp(frenzyB, lForeX, -0.68F);
            rPawX = MathHelper.lerp(frenzyB, rPawX, -0.38F + MathHelper.sin(fastCycle * 1.2F) * 0.25F);
            lPawX = MathHelper.lerp(frenzyB, lPawX, -0.38F - MathHelper.sin(fastCycle * 1.2F) * 0.25F);
            rArmZ = MathHelper.lerp(frenzyB, rArmZ, 0.30F + MathHelper.sin(ageInTicks * 2.5F) * 0.18F);
            lArmZ = MathHelper.lerp(frenzyB, lArmZ, -0.30F - MathHelper.sin(ageInTicks * 2.5F) * 0.18F);
        }

        // 5. RETREAT recoil from Soul Campfire / Flashbang / Ward Totem
        if (retB > 0.005F) {
            lSpineX = MathHelper.lerp(retB, lSpineX, -0.08F);
            ribX = MathHelper.lerp(retB, ribX, -0.14F);
            skullX = MathHelper.lerp(retB, skullX, -0.22F);
            rArmX = MathHelper.lerp(retB, rArmX, -1.48F);
            lArmX = MathHelper.lerp(retB, lArmX, -1.48F);
            rForeX = MathHelper.lerp(retB, rForeX, -0.92F);
            lForeX = MathHelper.lerp(retB, lForeX, -0.92F);
            rArmZ = MathHelper.lerp(retB, rArmZ, -0.28F);
            lArmZ = MathHelper.lerp(retB, lArmZ, 0.28F);
            outerJawX = MathHelper.lerp(retB, outerJawX, 0.65F);
        }

        // 6. Synced server ATTACK cross-slash (10 ticks)
        if (atkEase > 0.005F) {
            ribX += atkEase * 0.28F;
            rArmX -= atkEase * 1.05F;
            lArmX -= atkEase * 1.05F;
            outerJawX = Math.max(outerJawX, 0.85F * atkEase);
            innerJawZ -= atkEase * 1.6F;
        }

        // 7. HURT flinch
        if (hurtRaw > 0.005F) {
            ribX -= hurtRaw * 0.26F;
            skullX -= hurtRaw * 0.24F;
            rArmZ += hurtRaw * 0.34F;
            lArmZ -= hurtRaw * 0.34F;
        }

        // 8. SPAWN uncurling emergence (16 ticks)
        if (spawnEase > 0.005F) {
            lSpineX += spawnEase * 0.30F;
            ribX += spawnEase * 0.38F;
            crouchB = Math.max(crouchB, spawnEase * 0.65F);
        }

        this.lowerSpine.xRot = lSpineX + crouchB * 0.30F;
        this.midSpine.xRot = mSpineX + crouchB * 0.34F;
        this.tornRibcage.xRot = ribX + crouchB * 0.38F;
        this.neck.xRot = neckX - crouchB * 0.64F;
        this.neck.zRot = neckZ;
        this.skull.yRot = skullY;
        this.skull.xRot = skullX - crouchB * 0.18F;
        this.skull.zRot = skullZ;
        this.outerJaw.xRot = outerJawX;
        this.innerJaw.z = innerJawZ;
        this.innerJaw.xRot = innerJawX;

        this.upperArmRight.xRot = rArmX - crouchB * 0.38F;
        this.upperArmLeft.xRot = lArmX - crouchB * 0.38F;
        this.foreArmRight.xRot = rForeX;
        this.foreArmLeft.xRot = lForeX;
        this.pawRight.xRot = rPawX;
        this.pawLeft.xRot = lPawX;
        this.upperArmRight.zRot = rArmZ;
        this.upperArmLeft.zRot = lArmZ;

        float crouchLegBend = crouchB * 0.44F;
        applyBeastLeg(this.thighRight, this.shinRight, this.hockRight, this.footRight, legWave, legBend + crouchLegBend);
        applyBeastLeg(this.thighLeft, this.shinLeft, this.hockLeft, this.footLeft, -legWave, legBend + crouchLegBend);

        // Analytical ground contact: keeps lowest planted foot EXACTLY on Y = 24.00 across ALL poses!
        float pelvisRightY = computeSupportPelvisY(this.thighRight.xRot, this.shinRight.xRot, this.hockRight.xRot, this.footRight.xRot);
        float pelvisLeftY = computeSupportPelvisY(this.thighLeft.xRot, this.shinLeft.xRot, this.hockLeft.xRot, this.footLeft.xRot);
        this.pelvis.y = Math.min(pelvisRightY, pelvisLeftY);

        // Death throes
        if (entity.deathTime > 0) {
            float spasm = MathHelper.sin(ageInTicks * 5.4F) * 0.50F;
            this.tornRibcage.zRot = spasm * 0.52F;
            this.midSpine.zRot = -spasm * 0.34F;
            this.lowerSpine.zRot = spasm * 0.22F;
            this.skull.zRot += spasm * 1.25F;
            this.skull.xRot -= 0.30F + MathHelper.abs(spasm) * 0.35F;
            this.outerJaw.xRot = 0.92F + MathHelper.abs(spasm) * 0.60F;
            this.innerJaw.z = -2.4F;
            this.upperArmRight.zRot += 0.62F + spasm * 0.80F;
            this.upperArmLeft.zRot -= 0.62F - spasm * 0.80F;
            this.upperArmRight.xRot -= 0.70F - spasm * 0.50F;
            this.upperArmLeft.xRot -= 0.70F + spasm * 0.50F;
        }
        relic[0].zRot = -0.560F - 0.06F * MathHelper.sin(ageInTicks * 0.48F);
        relic[1].zRot = 0.630F + 0.06F * MathHelper.sin(ageInTicks * 0.48F);
    }

    private float computeSupportPelvisY(float thighRot, float shinRot, float hockRot, float footRot) {
        float a1 = thighRot;
        float a2 = a1 + shinRot;
        float a3 = a2 + hockRot;
        float a4 = a3 + footRot;
        float dy1 = 6.7F * MathHelper.cos(a1);
        float dy2 = 6.7F * MathHelper.cos(a2) - 0.4F * MathHelper.sin(a2);
        float dy3 = 3.5F * MathHelper.cos(a3) + 0.6F * MathHelper.sin(a3);
        float cos4 = MathHelper.cos(a4);
        float sin4 = MathHelper.sin(a4);
        float soleFront = 2.02F * cos4 + 2.52F * sin4;
        float soleBack = 2.02F * cos4 - 1.52F * sin4;
        float toeTip = 1.8691F * cos4 + 4.4080F * sin4;
        float footMax = Math.max(Math.max(soleFront, soleBack), toeTip);
        float drop = 1.0F + dy1 + dy2 + dy3 + footMax;
        return 24.0F - drop;
    }

    private void applyBeastLeg(ModelRenderer thigh, ModelRenderer shin, ModelRenderer hock,
                               ModelRenderer foot, float swing, float bend) {
        thigh.xRot = swing - bend;
        shin.xRot = Math.max(0.0F, -swing * 0.65F) + bend * 2.1F;
        hock.xRot = -(bend * 1.5F) + Math.max(0.0F, swing * 0.35F);
        foot.xRot = bend * 0.4F;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
