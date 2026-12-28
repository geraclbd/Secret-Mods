package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.HorrorGodEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Монументальная переработанная 3D-модель Бога Ужаса (97 именованных ModelRenderer, 256x256 UV, отступ 2px):
 * - 4 трёхсуставные руки: верхняя боевая пара + нижняя ритуальная пара с когтями-косами;
 * - Корона из 7 изломанных рогов (crownHorn1..7 с надломанными остриями);
 * - Раскрытая грудная клетка с 8 асимметрично дышащими рёбрами и вращающимся многогранным abyssCore внутри;
 * - 8 независимо левитирующих рунных осколков (haloShard1..8) за спиной;
 * - Рваный шлейф теней вместо ног (shadowShroudCore + 6 трёхсегментных лент = 18 костей).
 */
@OnlyIn(Dist.CLIENT)
public class HorrorGodModel extends EntityModel<HorrorGodEntity> {
    private final ModelRenderer[] relic = new ModelRenderer[7];

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer lowerSpine;
    private final ModelRenderer midSpine;
    private final ModelRenderer openRibcage;

    private final ModelRenderer ribLeft1;
    private final ModelRenderer ribLeft2;
    private final ModelRenderer ribLeft3;
    private final ModelRenderer ribLeft4;
    private final ModelRenderer ribRight1;
    private final ModelRenderer ribRight2;
    private final ModelRenderer ribRight3;
    private final ModelRenderer ribRight4;

    private final ModelRenderer spineBlade1;
    private final ModelRenderer spineBlade2;
    private final ModelRenderer spineBlade3;
    private final ModelRenderer spineBlade4;

    // Многогранное вращающееся abyssCore внутри грудной клетки
    private final ModelRenderer abyssCore;
    private final ModelRenderer abyssCoreCenter;
    private final ModelRenderer abyssCoreOctaX;
    private final ModelRenderer abyssCoreOctaY;
    private final ModelRenderer abyssCoreIris;
    private final ModelRenderer abyssCoreRingOuter;
    private final ModelRenderer abyssCoreRingInner;

    // 8 парящих осколков вокруг спины (haloShard1..8)
    private final ModelRenderer haloRing;
    private final ModelRenderer haloShard1;
    private final ModelRenderer haloShard2;
    private final ModelRenderer haloShard3;
    private final ModelRenderer haloShard4;
    private final ModelRenderer haloShard5;
    private final ModelRenderer haloShard6;
    private final ModelRenderer haloShard7;
    private final ModelRenderer haloShard8;

    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer browCrownBase;
    private final ModelRenderer cheekboneLeft;
    private final ModelRenderer cheekboneRight;
    private final ModelRenderer eye1;
    private final ModelRenderer eye2;
    private final ModelRenderer eye3;
    private final ModelRenderer eye4;
    private final ModelRenderer eye5;
    private final ModelRenderer eye6;
    private final ModelRenderer upperTeeth;
    private final ModelRenderer lowerJaw;
    private final ModelRenderer lowerTeeth;

    // Корона из 7 изломанных рогов (crownHorn1..7)
    private final ModelRenderer crownHorn1;
    private final ModelRenderer crownHorn1Tip;
    private final ModelRenderer crownHorn2;
    private final ModelRenderer crownHorn2Tip;
    private final ModelRenderer crownHorn3;
    private final ModelRenderer crownHorn3Tip;
    private final ModelRenderer crownHorn4;
    private final ModelRenderer crownHorn5;
    private final ModelRenderer crownHorn5Tip;
    private final ModelRenderer crownHorn6;
    private final ModelRenderer crownHorn6Tip;
    private final ModelRenderer crownHorn7;
    private final ModelRenderer crownHorn7Tip;

    // Верхняя боевая пара трёхсуставных рук
    private final ModelRenderer upperShoulderRight;
    private final ModelRenderer upperArmRight;
    private final ModelRenderer upperForeArmRight;
    private final ModelRenderer upperHandRight;
    private final ModelRenderer upperClawRight1;
    private final ModelRenderer upperClawRight2;
    private final ModelRenderer upperClawRight3;

    private final ModelRenderer upperShoulderLeft;
    private final ModelRenderer upperArmLeft;
    private final ModelRenderer upperForeArmLeft;
    private final ModelRenderer upperHandLeft;
    private final ModelRenderer upperClawLeft1;
    private final ModelRenderer upperClawLeft2;
    private final ModelRenderer upperClawLeft3;

    // Нижняя ритуальная пара трёхсуставных рук
    private final ModelRenderer lowerArmRight;
    private final ModelRenderer lowerForeArmRight;
    private final ModelRenderer lowerHandRight;
    private final ModelRenderer lowerClawRight1;
    private final ModelRenderer lowerClawRight2;

    private final ModelRenderer lowerArmLeft;
    private final ModelRenderer lowerForeArmLeft;
    private final ModelRenderer lowerHandLeft;
    private final ModelRenderer lowerClawLeft1;
    private final ModelRenderer lowerClawLeft2;

    // Рваный шлейф теней вместо ног (6 трёхсегментных лент = 18 костей)
    private final ModelRenderer shadowShroudCore;
    private final ModelRenderer[][] shroudTendrils = new ModelRenderer[6][3];

    private final ModelRenderer[] leftRibs;
    private final ModelRenderer[] rightRibs;
    private final ModelRenderer[] haloShards;
    private final float[] haloBaseAngles = new float[8];
    private final float[] haloBaseY = new float[8];

    public HorrorGodModel() {
        this.texWidth = 256;
        this.texHeight = 256;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, -11.0F, 0.0F);

        // Таз (12x10x8) — UV (138, 2)
        this.pelvis = makePart(138, 2, -6.0F, -10.0F, -4.0F, 12.0F, 10.0F, 8.0F, 0.0F, false);
        this.pelvis.setPos(0.0F, 0.0F, 0.0F);
        this.root.addChild(this.pelvis);

        // Нижний отдел позвоночника (10x10x6) — UV (2, 32)
        this.lowerSpine = makePart(2, 32, -5.0F, -10.0F, -3.0F, 10.0F, 10.0F, 6.0F, 0.0F, false);
        this.lowerSpine.setPos(0.0F, -10.0F, 0.0F);
        this.pelvis.addChild(this.lowerSpine);

        // Средний отдел позвоночника (12x10x6) — UV (212, 2)
        this.midSpine = makePart(212, 2, -6.0F, -10.0F, -3.0F, 12.0F, 10.0F, 6.0F, 0.0F, false);
        this.midSpine.setPos(0.0F, -10.0F, 0.0F);
        this.lowerSpine.addChild(this.midSpine);

        // Задняя стена раскрытой грудной клетки (16x20x5) — UV (58, 2)
        this.openRibcage = makePart(58, 2, -8.0F, -20.0F, -2.5F, 16.0F, 20.0F, 5.0F, 0.0F, false);
        this.openRibcage.setPos(0.0F, -10.0F, 2.2F);
        this.midSpine.addChild(this.openRibcage);

        // 8 шарнирных рёбер (7x2x3) — UV (184, 50)
        this.ribRight1 = makeRib(false, -7.8F, -17.6F);
        this.ribRight2 = makeRib(false, -7.8F, -13.2F);
        this.ribRight3 = makeRib(false, -7.8F, -8.8F);
        this.ribRight4 = makeRib(false, -7.8F, -4.4F);
        this.ribLeft1 = makeRib(true, 7.8F, -17.6F);
        this.ribLeft2 = makeRib(true, 7.8F, -13.2F);
        this.ribLeft3 = makeRib(true, 7.8F, -8.8F);
        this.ribLeft4 = makeRib(true, 7.8F, -4.4F);
        this.leftRibs = new ModelRenderer[]{this.ribLeft1, this.ribLeft2, this.ribLeft3, this.ribLeft4};
        this.rightRibs = new ModelRenderer[]{this.ribRight1, this.ribRight2, this.ribRight3, this.ribRight4};

        // 4 спинных обсидиановых клинка (3x3x10) — UV (202, 32)
        this.spineBlade1 = makeSpineBlade(-17.8F, 0.38F);
        this.spineBlade2 = makeSpineBlade(-13.0F, 0.30F);
        this.spineBlade3 = makeSpineBlade(-8.2F, 0.24F);
        this.spineBlade4 = makeSpineBlade(-3.4F, 0.18F);

        // Многогранное вращающееся abyssCore внутри раскрытой груди
        this.abyssCore = new ModelRenderer(this);
        this.abyssCore.setPos(0.0F, -10.5F, -4.5F);
        this.openRibcage.addChild(this.abyssCore);

        this.abyssCoreCenter = makePart(152, 32, -3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F, 0.0F, false);
        this.abyssCore.addChild(this.abyssCoreCenter);

        this.abyssCoreOctaX = makePart(88, 50, -4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, 0.03F, false);
        this.abyssCoreOctaX.zRot = 0.7854F;
        this.abyssCoreCenter.addChild(this.abyssCoreOctaX);

        this.abyssCoreOctaY = makePart(88, 50, -4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, 0.03F, true);
        this.abyssCoreOctaY.yRot = 1.5708F;
        this.abyssCoreOctaY.xRot = 0.7854F;
        this.abyssCoreCenter.addChild(this.abyssCoreOctaY);

        this.abyssCoreIris = makePart(206, 50, -2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 1.0F, 0.03F, false);
        this.abyssCoreIris.setPos(0.0F, 0.0F, -3.1F);
        this.abyssCoreCenter.addChild(this.abyssCoreIris);

        this.abyssCoreRingOuter = makePart(218, 50, -5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, 0.02F, false);
        this.abyssCore.addChild(this.abyssCoreRingOuter);

        this.abyssCoreRingInner = makePart(218, 50, -5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, 0.02F, true);
        this.abyssCoreRingInner.zRot = 1.5708F;
        this.abyssCore.addChild(this.abyssCoreRingInner);

        // 8 парящих рунных осколков за спиной (haloShard1..8) — UV (178, 32)
        this.haloRing = new ModelRenderer(this);
        this.haloRing.setPos(0.0F, -15.5F, 5.5F);
        this.openRibcage.addChild(this.haloRing);

        this.haloShard1 = makeHaloShard(0);
        this.haloShard2 = makeHaloShard(1);
        this.haloShard3 = makeHaloShard(2);
        this.haloShard4 = makeHaloShard(3);
        this.haloShard5 = makeHaloShard(4);
        this.haloShard6 = makeHaloShard(5);
        this.haloShard7 = makeHaloShard(6);
        this.haloShard8 = makeHaloShard(7);
        this.haloShards = new ModelRenderer[]{
                this.haloShard1, this.haloShard2, this.haloShard3, this.haloShard4,
                this.haloShard5, this.haloShard6, this.haloShard7, this.haloShard8
        };

        // Шея (6x6x6) — UV (16, 50)
        this.neck = makePart(16, 50, -3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F, 0.0F, false);
        this.neck.setPos(0.0F, -20.0F, -1.0F);
        this.openRibcage.addChild(this.neck);

        // Череп (14x15x13) — UV (2, 2)
        this.skull = makePart(2, 2, -7.0F, -15.0F, -6.5F, 14.0F, 15.0F, 13.0F, 0.0F, false);
        this.skull.setPos(0.0F, -5.5F, -0.5F);
        relic[0] = makePart(0, 108, -0.5F, -8F, -1.0F, 1F, 8F, 2F, 0F, false);
        relic[0].setPos(-6F, -14F, -4F);
        skull.addChild(relic[0]);
        relic[1] = makePart(0, 108, -0.5F, -7F, -1.0F, 1F, 7F, 2F, 0F, false);
        relic[1].setPos(-4F, -14F, -4F);
        skull.addChild(relic[1]);
        relic[2] = makePart(0, 108, -0.5F, -6F, -1.0F, 1F, 6F, 2F, 0F, false);
        relic[2].setPos(-2F, -14F, -4F);
        skull.addChild(relic[2]);
        relic[3] = makePart(0, 108, -0.5F, -5F, -1.0F, 1F, 5F, 2F, 0F, false);
        relic[3].setPos(0F, -14F, -4F);
        skull.addChild(relic[3]);
        relic[4] = makePart(0, 108, -0.5F, -6F, -1.0F, 1F, 6F, 2F, 0F, false);
        relic[4].setPos(2F, -14F, -4F);
        skull.addChild(relic[4]);
        relic[5] = makePart(0, 108, -0.5F, -7F, -1.0F, 1F, 7F, 2F, 0F, false);
        relic[5].setPos(4F, -14F, -4F);
        skull.addChild(relic[5]);
        relic[6] = makePart(0, 108, -0.5F, -8F, -1.0F, 1F, 8F, 2F, 0F, false);
        relic[6].setPos(6F, -14F, -4F);
        skull.addChild(relic[6]);

        this.neck.addChild(this.skull);

        // Основание короны (15x3x4) — UV (130, 50)
        this.browCrownBase = makePart(130, 50, -7.5F, 0.0F, -4.0F, 15.0F, 3.0F, 4.0F, 0.03F, false);
        this.browCrownBase.setPos(0.0F, -14.2F, -4.6F);
        this.skull.addChild(this.browCrownBase);

        // Скулы (3x4x4) — UV (114, 50)
        this.cheekboneRight = makePart(114, 50, -1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F, 0.025F, false);
        this.cheekboneRight.setPos(-6.4F, -5.2F, -4.9F);
        this.skull.addChild(this.cheekboneRight);

        this.cheekboneLeft = makePart(114, 50, -1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F, 0.025F, true);
        this.cheekboneLeft.setPos(6.4F, -5.2F, -4.9F);
        this.skull.addChild(this.cheekboneLeft);

        // 6 глубоких светящихся глаз (3 пары, 2x2x1) — UV (42, 65)
        this.eye1 = makeEye(-3.8F, -10.5F, false);
        this.eye2 = makeEye(3.8F, -10.5F, true);
        this.eye3 = makeEye(-5.0F, -7.6F, false);
        this.eye4 = makeEye(5.0F, -7.6F, true);
        this.eye5 = makeEye(-2.7F, -5.0F, false);
        this.eye6 = makeEye(2.7F, -5.0F, true);

        // Верхние зубы (8x2x1) — UV (22, 65)
        this.upperTeeth = makePart(22, 65, -4.0F, 0.0F, -0.5F, 8.0F, 2.0F, 1.0F, 0.02F, false);
        this.upperTeeth.setPos(0.0F, -1.6F, -6.2F);
        this.skull.addChild(this.upperTeeth);

        // Раздвижная челюсть (10x5x9) — UV (60? No: packed 112, 32)
        this.lowerJaw = makePart(112, 32, -5.0F, 0.0F, -7.2F, 10.0F, 5.0F, 9.0F, -0.03F, false);
        this.lowerJaw.setPos(0.0F, -1.4F, 0.9F);
        this.skull.addChild(this.lowerJaw);

        // Нижние зубы (8x2x1) — UV (2, 65)
        this.lowerTeeth = makePart(2, 65, -4.0F, -1.6F, -0.5F, 8.0F, 2.0F, 1.0F, 0.02F, false);
        this.lowerTeeth.setPos(0.0F, 0.2F, -6.8F);
        this.lowerJaw.addChild(this.lowerTeeth);

        // КОРОНА ИЗ 7 ИЗЛОМАННЫХ РОГОВ (crownHorn1..7)
        this.crownHorn1 = makeHornBase(-6.8F, 0.0F, -0.68F, -0.22F, false);
        this.crownHorn1Tip = makeHornTip(this.crownHorn1, 0.45F, 0.30F, false);

        this.crownHorn2 = makeHornBase(-4.6F, -2.5F, -0.38F, 0.14F, false);
        this.crownHorn2Tip = makeHornTip(this.crownHorn2, 0.28F, -0.28F, false);

        this.crownHorn3 = makeHornBase(-2.3F, -4.2F, -0.16F, -0.12F, false);
        this.crownHorn3Tip = makeHornTip(this.crownHorn3, 0.18F, 0.25F, false);

        // Центральный высокий шпиль короны (4x14x4) — UV (180, 2)
        this.crownHorn4 = makePart(180, 2, -2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F, 0.02F, false);
        this.crownHorn4.setPos(0.0F, -14.8F, -3.0F);
        this.crownHorn4.xRot = -0.14F;
        this.skull.addChild(this.crownHorn4);

        this.crownHorn5 = makeHornBase(2.3F, -4.2F, 0.16F, -0.12F, true);
        this.crownHorn5Tip = makeHornTip(this.crownHorn5, -0.18F, 0.25F, true);

        this.crownHorn6 = makeHornBase(4.6F, -2.5F, 0.38F, 0.14F, true);
        this.crownHorn6Tip = makeHornTip(this.crownHorn6, -0.28F, -0.28F, true);

        this.crownHorn7 = makeHornBase(6.8F, 0.0F, 0.68F, -0.22F, true);
        this.crownHorn7Tip = makeHornTip(this.crownHorn7, -0.45F, 0.30F, true);

        // ВЕРХНЯЯ БОЕВАЯ ПАРА ТРЁХСУСТАВНЫХ РУК (плечо -> предплечье -> кисть -> 3 когтя)
        this.upperShoulderRight = makePart(230, 32, -3.0F, -3.5F, -3.0F, 6.0F, 7.0F, 6.0F, 0.0F, false);
        this.upperShoulderRight.setPos(-11.2F, -18.2F, -1.0F);
        this.openRibcage.addChild(this.upperShoulderRight);

        this.upperArmRight = makePart(120, 2, -2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, 0.0F, false);
        this.upperArmRight.setPos(-0.5F, 2.5F, 0.0F);
        this.upperShoulderRight.addChild(this.upperArmRight);

        this.upperForeArmRight = makePart(102, 2, -2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F, 0.0F, false);
        this.upperForeArmRight.setPos(0.0F, 17.5F, 0.0F);
        this.upperArmRight.addChild(this.upperForeArmRight);

        this.upperHandRight = makePart(62, 50, -2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, 0.02F, false);
        this.upperHandRight.setPos(0.0F, 19.5F, 0.0F);
        this.upperForeArmRight.addChild(this.upperHandRight);

        this.upperClawRight1 = makeUpperClaw(-1.6F, -0.35F, 0.16F, false);
        this.upperClawRight2 = makeUpperClaw(0.0F, -0.50F, 0.0F, false);
        this.upperClawRight3 = makeUpperClaw(1.6F, -0.35F, -0.16F, false);
        this.upperHandRight.addChild(this.upperClawRight1);
        this.upperHandRight.addChild(this.upperClawRight2);
        this.upperHandRight.addChild(this.upperClawRight3);

        this.upperShoulderLeft = makePart(230, 32, -3.0F, -3.5F, -3.0F, 6.0F, 7.0F, 6.0F, 0.0F, true);
        this.upperShoulderLeft.setPos(11.2F, -18.2F, -1.0F);
        this.openRibcage.addChild(this.upperShoulderLeft);

        this.upperArmLeft = makePart(120, 2, -2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, 0.0F, true);
        this.upperArmLeft.setPos(0.5F, 2.5F, 0.0F);
        this.upperShoulderLeft.addChild(this.upperArmLeft);

        this.upperForeArmLeft = makePart(102, 2, -2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F, 0.0F, true);
        this.upperForeArmLeft.setPos(0.0F, 17.5F, 0.0F);
        this.upperArmLeft.addChild(this.upperForeArmLeft);

        this.upperHandLeft = makePart(62, 50, -2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, 0.02F, true);
        this.upperHandLeft.setPos(0.0F, 19.5F, 0.0F);
        this.upperForeArmLeft.addChild(this.upperHandLeft);

        this.upperClawLeft1 = makeUpperClaw(-1.6F, -0.35F, 0.16F, true);
        this.upperClawLeft2 = makeUpperClaw(0.0F, -0.50F, 0.0F, true);
        this.upperClawLeft3 = makeUpperClaw(1.6F, -0.35F, -0.16F, true);
        this.upperHandLeft.addChild(this.upperClawLeft1);
        this.upperHandLeft.addChild(this.upperClawLeft2);
        this.upperHandLeft.addChild(this.upperClawLeft3);

        // НИЖНЯЯ РИТУАЛЬНАЯ ПАРА ТРЁХСУСТАВНЫХ РУК (плечо -> предплечье -> кисть -> 2 когтя-косы)
        this.lowerArmRight = makePart(36, 32, -1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, 0.0F, false);
        this.lowerArmRight.setPos(-9.4F, -6.5F, -0.8F);
        this.openRibcage.addChild(this.lowerArmRight);

        this.lowerForeArmRight = makePart(198, 2, -1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, 0.0F, false);
        this.lowerForeArmRight.setPos(0.0F, 12.5F, 0.0F);
        this.lowerArmRight.addChild(this.lowerForeArmRight);

        this.lowerHandRight = makePart(170, 50, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.02F, false);
        this.lowerHandRight.setPos(0.0F, 13.5F, 0.0F);
        this.lowerForeArmRight.addChild(this.lowerHandRight);

        this.lowerClawRight1 = makeLowerClaw(-0.9F, 0.14F, false);
        this.lowerClawRight2 = makeLowerClaw(0.9F, -0.14F, false);
        this.lowerHandRight.addChild(this.lowerClawRight1);
        this.lowerHandRight.addChild(this.lowerClawRight2);

        this.lowerArmLeft = makePart(36, 32, -1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, 0.0F, true);
        this.lowerArmLeft.setPos(9.4F, -6.5F, -0.8F);
        this.openRibcage.addChild(this.lowerArmLeft);

        this.lowerForeArmLeft = makePart(198, 2, -1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, 0.0F, true);
        this.lowerForeArmLeft.setPos(0.0F, 12.5F, 0.0F);
        this.lowerArmLeft.addChild(this.lowerForeArmLeft);

        this.lowerHandLeft = makePart(170, 50, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.02F, true);
        this.lowerHandLeft.setPos(0.0F, 13.5F, 0.0F);
        this.lowerForeArmLeft.addChild(this.lowerHandLeft);

        this.lowerClawLeft1 = makeLowerClaw(-0.9F, 0.14F, true);
        this.lowerClawLeft2 = makeLowerClaw(0.9F, -0.14F, true);
        this.lowerHandLeft.addChild(this.lowerClawLeft1);
        this.lowerHandLeft.addChild(this.lowerClawLeft2);

        // РВАНЫЙ ШЛЕЙФ ТЕНЕЙ ВМЕСТО НОГ (shadowShroudCore + 6 трёхсегментных лент = 18 костей)
        this.shadowShroudCore = makePart(64, 32, -5.0F, 0.0F, -3.5F, 10.0F, 8.0F, 7.0F, 0.02F, false);
        this.shadowShroudCore.setPos(0.0F, -0.5F, 0.5F);
        this.pelvis.addChild(this.shadowShroudCore);

        float[][] ribbonOffsets = new float[][]{
                {-5.2F, 3.5F, 1.8F, -0.45F},
                {-2.8F, 5.2F, 2.8F, -0.22F},
                {-0.6F, 6.0F, -1.8F, -0.06F},
                { 0.8F, 6.0F, 2.9F,  0.08F},
                { 2.9F, 5.2F, -1.5F, 0.24F},
                { 5.2F, 3.5F, 1.9F,  0.46F}
        };
        for (int i = 0; i < 6; i++) {
            ModelRenderer seg1 = makePart(50, 32, -2.0F, 0.0F, -1.0F, 4.0F, 14.0F, 2.0F, 0.0F, (i % 2) == 1);
            seg1.setPos(ribbonOffsets[i][0], ribbonOffsets[i][1], ribbonOffsets[i][2]);
            seg1.yRot = ribbonOffsets[i][3];
            this.shadowShroudCore.addChild(seg1);

            ModelRenderer seg2 = makePart(100, 32, -1.5F, 0.0F, -1.0F, 3.0F, 13.0F, 2.0F, 0.0F, (i % 2) == 1);
            seg2.setPos(0.0F, 13.2F, 0.0F);
            seg1.addChild(seg2);

            ModelRenderer seg3 = makePart(192, 32, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, (i % 2) == 1);
            seg3.setPos(0.0F, 12.2F, 0.0F);
            seg2.addChild(seg3);

            this.shroudTendrils[i][0] = seg1;
            this.shroudTendrils[i][1] = seg2;
            this.shroudTendrils[i][2] = seg3;
        }
    }

    private ModelRenderer makePart(int u, int v, float x, float y, float z,
                                   float w, float h, float d, float def, boolean mirror) {
        ModelRenderer part = new ModelRenderer(this);
        part.texOffs(u, v).addBox(x, y, z, w, h, d, def, mirror);
        return part;
    }

    private ModelRenderer makeRib(boolean isLeft, float xPos, float yPos) {
        float bx = isLeft ? -7.0F : 0.0F;
        ModelRenderer r = makePart(184, 50, bx, -1.0F, -3.0F, 7.0F, 2.0F, 3.0F, 0.025F, isLeft);
        r.setPos(xPos, yPos, -2.3F);
        r.yRot = isLeft ? -0.25F : 0.25F;
        r.zRot = isLeft ? -0.14F : 0.14F;
        this.openRibcage.addChild(r);
        return r;
    }

    private ModelRenderer makeSpineBlade(float yPos, float pitch) {
        ModelRenderer sb = makePart(202, 32, -1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F, 0.02F, false);
        sb.setPos(0.0F, yPos, 2.55F);
        sb.xRot = pitch;
        this.openRibcage.addChild(sb);
        return sb;
    }

    private ModelRenderer makeHaloShard(int index) {
        float angle = (float) (index * Math.PI * 2.0D / 8.0D);
        float radius = (index % 2 == 0) ? 20.5F : 16.0F;
        float baseY = (index % 2 == 0) ? -4.0F : 2.5F;
        this.haloBaseAngles[index] = angle;
        this.haloBaseY[index] = baseY;
        ModelRenderer shard = makePart(178, 32, -1.5F, -5.5F, -1.5F, 3.0F, 11.0F, 3.0F, 0.02F, (index % 2) == 1);
        shard.setPos(MathHelper.cos(angle) * radius, baseY, MathHelper.sin(angle) * 6.5F);
        shard.zRot = 0.28F + (index % 3) * 0.08F;
        shard.yRot = -angle;
        this.haloRing.addChild(shard);
        return shard;
    }

    private ModelRenderer makeEye(float x, float y, boolean mirror) {
        ModelRenderer eye = makePart(42, 65, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.02F, mirror);
        eye.setPos(x, y, -6.55F);
        this.skull.addChild(eye);
        return eye;
    }

    private ModelRenderer makeHornBase(float x, float z, float zRot, float xRot, boolean mirror) {
        ModelRenderer b = makePart(2, 50, -1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F, 0.02F, mirror);
        b.setPos(x, -14.6F, z);
        b.zRot = zRot;
        b.xRot = xRot;
        this.skull.addChild(b);
        return b;
    }

    private ModelRenderer makeHornTip(ModelRenderer base, float zRot, float xRot, boolean mirror) {
        ModelRenderer tip = makePart(52, 50, -1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0.02F, mirror);
        tip.setPos(0.0F, -9.6F, 0.0F);
        tip.zRot = zRot;
        tip.xRot = xRot;
        base.addChild(tip);
        return tip;
    }

    private ModelRenderer makeUpperClaw(float x, float xRot, float zRot, boolean mirror) {
        ModelRenderer c = makePart(42, 50, -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 0.02F, mirror);
        c.setPos(x, 4.4F, -0.8F);
        c.xRot = xRot;
        c.zRot = zRot;
        return c;
    }

    private ModelRenderer makeLowerClaw(float x, float zRot, boolean mirror) {
        ModelRenderer c = makePart(80, 50, -0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F, 0.02F, mirror);
        c.setPos(x, 3.5F, -0.5F);
        c.xRot = -0.44F;
        c.zRot = zRot;
        return c;
    }

    @Override
    public void setupAnim(HorrorGodEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float t = ageInTicks;
        float roar = MathHelper.clamp(Math.max(entity.animRoarBlend, entity.hurtTime / 10.0F), 0.0F, 1.0F);
        float castB = MathHelper.clamp(entity.animCastBlend, 0.0F, 1.0F);
        int castType = entity.getCastType();
        float castProg = (HorrorGodEntity.CAST_WINDUP_TICKS > 0)
                ? (1.0F - MathHelper.clamp(entity.getCastTicks() / (float) HorrorGodEntity.CAST_WINDUP_TICKS, 0.0F, 1.0F))
                : 0.0F;
        float atkRaw = MathHelper.clamp(entity.getAttackAnimTicks() / 14.0F, 0.0F, 1.0F);
        float atkEase = MathHelper.sin(atkRaw * (float) Math.PI);
        float hurtRaw = MathHelper.clamp(entity.hurtTime / 10.0F, 0.0F, 1.0F);
        float spawnRaw = MathHelper.clamp(entity.getSpawnAnimTicks() / 30.0F, 0.0F, 1.0F);
        float spawnEase = spawnRaw * spawnRaw;

        int phase = entity.getBossPhase();
        float rage = (phase >= 4) ? 2.15F : ((phase >= 3) ? 1.70F : ((phase >= 2) ? 1.32F : 1.0F));
        float introRaw = MathHelper.clamp(entity.getIntroTicks() / 55.0F, 0.0F, 1.0F);
        float finalForm = (phase >= 4) ? 1.0F : 0.0F;

        this.openRibcage.zRot = 0.0F;
        this.midSpine.zRot = 0.0F;
        this.lowerSpine.zRot = 0.0F;

        // Зловещая левитация колосса (+ кинематографическое пробуждение)
        this.root.y = -11.0F + MathHelper.sin(t * 0.065F * rage) * (2.4F + finalForm * 0.9F) - spawnEase * 12.0F - introRaw * 16.0F;
        this.lowerSpine.xRot = 0.04F + MathHelper.sin(t * 0.05F) * 0.03F;
        this.midSpine.xRot = 0.03F - roar * 0.08F - hurtRaw * 0.10F;
        this.openRibcage.xRot = 0.05F - roar * 0.16F + MathHelper.sin(t * 0.05F) * 0.04F - hurtRaw * 0.14F + spawnEase * 0.35F + introRaw * 0.42F;

        // Асимметричное дыхание и распахивание всех 8 рёбер при god_roar / cast / Phase 4
        float ribFlare = Math.max(Math.max(roar, finalForm * 0.55F),
                (castType == HorrorGodEntity.CAST_SHOCKWAVE || castType == HorrorGodEntity.CAST_ARENA_SHATTER || castType == HorrorGodEntity.CAST_CATACLYSM)
                        ? castB * (0.4F + castProg * 0.6F) : 0.0F) - spawnEase * 0.5F;
        for (int i = 0; i < 4; i++) {
            float lBreath = MathHelper.sin(t * 0.095F + i * 0.55F) * 0.065F;
            float rBreath = MathHelper.sin(t * 0.090F + i * 0.60F + 0.35F) * 0.065F;
            this.leftRibs[i].yRot = -0.25F - lBreath - ribFlare * (0.60F + i * 0.05F);
            this.rightRibs[i].yRot = 0.25F + rBreath + ribFlare * (0.60F + i * 0.05F);
            this.leftRibs[i].zRot = -0.14F - roar * 0.22F;
            this.rightRibs[i].zRot = 0.14F + roar * 0.22F;
        }

        // Многоосевое вращение многогранного abyssCore внутри грудной клетки
        float coreSpin = 1.0F + castB * 2.2F;
        this.abyssCore.z = -4.5F - MathHelper.sin(t * (0.20F + roar * 0.25F)) * 0.9F - roar * 1.2F - castB * 1.1F;
        this.abyssCoreCenter.yRot = t * 0.055F * rage * coreSpin;
        this.abyssCoreOctaX.xRot = t * (0.09F + roar * 0.24F) * coreSpin;
        this.abyssCoreOctaY.zRot = -t * (0.11F + roar * 0.22F) * coreSpin;
        this.abyssCoreRingOuter.zRot = t * (0.075F + roar * 0.25F) * coreSpin;
        this.abyssCoreRingOuter.xRot = MathHelper.sin(t * 0.07F) * 0.42F;
        this.abyssCoreRingInner.yRot = -t * (0.12F + roar * 0.28F) * coreSpin;

        // Независимая левитация, наклон и покачивание каждого из haloShard1..8
        this.haloRing.yRot = t * (0.022F * rage + roar * 0.045F + (castType == HorrorGodEntity.CAST_SUMMON ? castB * 0.10F : 0.0F));
        for (int i = 0; i < 8; i++) {
            float p = t * (0.07F + i * 0.008F) * rage + i * 0.9F;
            float rad = ((i % 2 == 0) ? 20.5F : 16.0F) + MathHelper.sin(p) * 1.8F + roar * 3.0F + castB * 2.4F;
            float ang = this.haloBaseAngles[i];
            this.haloShards[i].x = MathHelper.cos(ang) * rad;
            this.haloShards[i].y = this.haloBaseY[i] + MathHelper.sin(p * 1.3F) * 2.8F;
            this.haloShards[i].xRot = MathHelper.cos(p) * 0.28F;
            this.haloShards[i].zRot = 0.25F + MathHelper.sin(p * 0.8F) * 0.26F;
        }

        // Нервные космические тики шеи, наклон головы и крик челюсти
        float twitchWin = t % 57.0F;
        float twitch = (twitchWin < 4.5F && phase >= 2) ? MathHelper.sin(t * 5.2F) * 0.22F : 0.0F;
        this.neck.xRot = -roar * 0.14F - hurtRaw * 0.16F;
        this.neck.zRot = twitch * 0.4F;
        this.skull.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.skull.xRot = headPitch * ((float) Math.PI / 180.0F) - roar * 0.18F - hurtRaw * 0.22F;
        this.skull.zRot = MathHelper.sin(t * 0.045F) * 0.14F + twitch;
        this.lowerJaw.xRot = 0.20F + Math.max(0.0F, MathHelper.sin(t * 0.14F) * 0.26F) + roar * 0.72F + atkEase * 0.35F;

        // Верхняя боевая пара рук (+ телеграф каста и ближняя атака)
        float armWave = MathHelper.sin(t * 0.075F * rage);
        float upperCastRaise = (castType == HorrorGodEntity.CAST_GAZE_LIGHTNING || castType == HorrorGodEntity.CAST_CATACLYSM) ? castB * 1.25F
                : ((castType == HorrorGodEntity.CAST_SHOCKWAVE || castType == HorrorGodEntity.CAST_SPACE_WARP || castType == HorrorGodEntity.CAST_ARENA_SHATTER) ? castB * 0.85F : 0.0F);
        float upperCastSpread = (castType == HorrorGodEntity.CAST_SHOCKWAVE || castType == HorrorGodEntity.CAST_SPACE_WARP || castType == HorrorGodEntity.CAST_CATACLYSM)
                ? castB * (0.58F + castProg * 0.38F) : (finalForm * 0.22F);
        this.upperShoulderRight.zRot = 0.28F + roar * 0.44F + upperCastSpread + MathHelper.cos(t * 0.055F) * 0.09F;
        this.upperShoulderLeft.zRot = -0.28F - roar * 0.44F - upperCastSpread - MathHelper.cos(t * 0.055F) * 0.09F;
        this.upperArmRight.xRot = -0.36F - roar * 0.56F - upperCastRaise - atkEase * 0.95F + armWave * 0.18F;
        this.upperArmLeft.xRot = -0.36F - roar * 0.56F - upperCastRaise - atkEase * 0.75F - armWave * 0.18F;
        this.upperForeArmRight.xRot = -0.52F - atkEase * 0.35F - MathHelper.sin(t * 0.08F + 0.8F) * 0.15F;
        this.upperForeArmLeft.xRot = -0.52F - atkEase * 0.35F + MathHelper.sin(t * 0.08F + 0.8F) * 0.15F;
        this.upperHandRight.xRot = -0.22F + armWave * 0.14F;
        this.upperHandLeft.xRot = -0.22F - armWave * 0.14F;

        // Нижняя ритуальная пара рук (+ призыв прислужников CAST_SUMMON)
        float lowWave = MathHelper.cos(t * 0.085F * rage);
        float summonDip = (castType == HorrorGodEntity.CAST_SUMMON) ? castB * 0.72F : 0.0F;
        this.lowerArmRight.zRot = 0.40F + roar * 0.34F + summonDip * 0.45F + lowWave * 0.11F;
        this.lowerArmLeft.zRot = -0.40F - roar * 0.34F - summonDip * 0.45F - lowWave * 0.11F;
        this.lowerArmRight.xRot = -0.50F - roar * 0.38F + summonDip - lowWave * 0.15F;
        this.lowerArmLeft.xRot = -0.50F - roar * 0.38F + summonDip + lowWave * 0.15F;
        this.lowerForeArmRight.xRot = -0.68F + MathHelper.sin(t * 0.095F) * 0.16F;
        this.lowerForeArmLeft.xRot = -0.68F - MathHelper.sin(t * 0.095F) * 0.16F;
        this.lowerHandRight.xRot = -0.26F - lowWave * 0.14F;
        this.lowerHandLeft.xRot = -0.26F + lowWave * 0.14F;

        // Тригонометрические волны по всем 6 трёхсегментным теневым лентам шлейфа
        for (int i = 0; i < 6; i++) {
            float p = i * 1.05F;
            this.shroudTendrils[i][0].xRot = 0.22F + roar * 0.18F + MathHelper.sin(t * 0.095F * rage + p) * 0.22F;
            this.shroudTendrils[i][1].xRot = 0.18F + MathHelper.cos(t * 0.115F * rage + p + 0.7F) * 0.28F;
            this.shroudTendrils[i][2].xRot = 0.16F + MathHelper.sin(t * 0.135F * rage + p + 1.4F) * 0.34F;
            this.shroudTendrils[i][1].zRot = MathHelper.cos(t * 0.085F + p) * 0.16F;
            this.shroudTendrils[i][2].zRot = MathHelper.sin(t * 0.105F + p) * 0.20F;
        }

        // Предсмертная имплозия Бога Ужаса
        if (entity.deathTime > 0) {
            float spasm = MathHelper.sin(t * 4.6F) * 0.44F;
            this.openRibcage.zRot = spasm * 0.38F;
            this.midSpine.zRot = -spasm * 0.26F;
            this.lowerSpine.zRot = spasm * 0.20F;
            this.skull.zRot += spasm * 0.85F;
            this.lowerJaw.xRot = 0.90F + MathHelper.abs(spasm) * 0.55F;
            this.haloRing.yRot += entity.deathTime * 0.48F;
            this.abyssCoreRingOuter.zRot += entity.deathTime * 0.65F;
            this.abyssCoreRingInner.yRot -= entity.deathTime * 0.75F;
            for (int i = 0; i < 4; i++) {
                this.leftRibs[i].yRot = -0.95F;
                this.rightRibs[i].yRot = 0.95F;
            }
            this.upperShoulderRight.zRot += 0.58F + spasm * 0.45F;
            this.upperShoulderLeft.zRot -= 0.58F - spasm * 0.45F;
        }
        relic[0].zRot = -0.660F - 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[0].visible = phase >= 4;
        relic[1].zRot = -0.440F - 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[1].visible = phase >= 3;
        relic[2].zRot = -0.220F - 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[2].visible = phase >= 2;
        relic[3].zRot = 0.000F - 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[3].visible = phase >= 1;
        relic[4].zRot = 0.220F + 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[4].visible = phase >= 2;
        relic[5].zRot = 0.440F + 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[5].visible = phase >= 3;
        relic[6].zRot = 0.660F + 0.06F * phase * MathHelper.sin(ageInTicks * 0.08F);
        relic[6].visible = phase >= 4;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
