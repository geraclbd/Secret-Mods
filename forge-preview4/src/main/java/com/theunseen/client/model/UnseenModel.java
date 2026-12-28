package com.theunseen.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.entity.UnseenEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Pose;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Полностью переработанная анатомическая 3D-модель Незримого (57 именованных ModelRenderer, 256x256 UV, отступ 2px):
 * Иерархия: root -> pelvis -> lowerSpine -> midSpine -> upperChest -> neck -> skull -> lowerJaw.
 * - Отдельные рёбра (ribLeft1..4, ribRight1..4), лопатки, ключицы, грудина и позвонки;
 * - Череп с надбровными дугами, скулами, глазницами, верхними и нижними зубами на подвижной lowerJaw;
 * - 3-сегментные руки с 3 длинными когтями на каждой кисти;
 * - 3-сегментные звериные ноги с обратной пяткой (hock) и когтями;
 * - Асимметричное дыхание каждого ребра, нервные тики шеи, скручивание головы 35–45°, Pose.CROUCHING и отвисание челюсти.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenModel extends EntityModel<UnseenEntity> {

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer lowerSpine;
    private final ModelRenderer lumbarVert1;
    private final ModelRenderer lumbarVert2;
    private final ModelRenderer midSpine;
    private final ModelRenderer upperChest;
    private final ModelRenderer sternum;
    private final ModelRenderer scapulaLeft;
    private final ModelRenderer scapulaRight;
    private final ModelRenderer clavicleLeft;
    private final ModelRenderer clavicleRight;
    private final ModelRenderer thoracicSpine1;
    private final ModelRenderer thoracicSpine2;
    private final ModelRenderer thoracicSpine3;
    private final ModelRenderer thoracicSpine4;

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
    private final ModelRenderer browLeft;
    private final ModelRenderer browRight;
    private final ModelRenderer cheekboneLeft;
    private final ModelRenderer cheekboneRight;
    private final ModelRenderer eyeSocketLeft;
    private final ModelRenderer eyeSocketRight;
    private final ModelRenderer upperTeeth;
    private final ModelRenderer lowerJaw;
    private final ModelRenderer lowerTeeth;

    private final ModelRenderer upperArmRight;
    private final ModelRenderer foreArmRight;
    private final ModelRenderer handRight;
    private final ModelRenderer clawRight1;
    private final ModelRenderer clawRight2;
    private final ModelRenderer clawRight3;

    private final ModelRenderer upperArmLeft;
    private final ModelRenderer foreArmLeft;
    private final ModelRenderer handLeft;
    private final ModelRenderer clawLeft1;
    private final ModelRenderer clawLeft2;
    private final ModelRenderer clawLeft3;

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

    public UnseenModel() {
        this.texWidth = 256;
        this.texHeight = 256;

        this.root = new ModelRenderer(this);
        this.root.setPos(0.0F, 0.0F, 0.0F);

        // Таз (6x4x4) — UV (92, 2)
        this.pelvis = new ModelRenderer(this);
        this.pelvis.setPos(0.0F, 4.4F, 0.0F);
        this.pelvis.texOffs(106, 4).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, 0.0F, false);
        this.root.addChild(this.pelvis);

        // Нижняя часть позвоночника (4x4x3) — UV (40, 17)
        this.lowerSpine = new ModelRenderer(this);
        this.lowerSpine.setPos(0.0F, -2.0F, 0.25F);
        this.lowerSpine.texOffs(140, 4).addBox(-2.0F, -4.0F, -1.5F, 4.0F, 4.0F, 3.0F, 0.0F, false);
        this.pelvis.addChild(this.lowerSpine);

        // Поясничные позвонки (2x2x2) — UV (68, 26)
        this.lumbarVert1 = makePart(80, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 0.02F, false);
        this.lumbarVert1.setPos(0.0F, -3.0F, 1.55F);
        this.lumbarVert1.xRot = 0.24F;
        this.lowerSpine.addChild(this.lumbarVert1);

        this.lumbarVert2 = makePart(80, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 0.02F, false);
        this.lumbarVert2.setPos(0.0F, -0.9F, 1.55F);
        this.lumbarVert2.xRot = 0.20F;
        this.lowerSpine.addChild(this.lumbarVert2);

        // Средняя часть позвоночника (5x4x3) — UV (22, 17)
        this.midSpine = new ModelRenderer(this);
        this.midSpine.setPos(0.0F, -4.0F, -0.15F);
        this.midSpine.texOffs(158, 4).addBox(-2.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F, 0.0F, false);
        this.lowerSpine.addChild(this.midSpine);

        // Верхняя грудная клетка (7x8x4) — UV (28, 2)
        this.upperChest = new ModelRenderer(this);
        this.upperChest.setPos(0.0F, -4.0F, -0.2F);
        this.upperChest.texOffs(32, 4).addBox(-3.5F, -8.0F, -2.0F, 7.0F, 8.0F, 4.0F, 0.0F, false);
        this.midSpine.addChild(this.upperChest);

        // Грудина (2x7x1) — UV (114, 2)
        this.sternum = makePart(130, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 1.0F, 0.025F, false);
        this.sternum.setPos(0.0F, -7.4F, -2.04F);
        this.upperChest.addChild(this.sternum);

        // Лопатки (3x5x1) — UV (112, 17)
        this.scapulaRight = makePart(216, 4, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 1.0F, 0.02F, false);
        this.scapulaRight.setPos(-2.2F, -7.2F, 2.04F);
        this.scapulaRight.yRot = -0.16F;
        this.scapulaRight.zRot = 0.08F;
        this.upperChest.addChild(this.scapulaRight);

        this.scapulaLeft = makePart(216, 4, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 1.0F, 0.02F, true);
        this.scapulaLeft.setPos(2.2F, -7.2F, 2.04F);
        this.scapulaLeft.yRot = 0.16F;
        this.scapulaLeft.zRot = -0.08F;
        this.upperChest.addChild(this.scapulaLeft);

        // Ключицы (4x2x2) — UV (42, 26)
        this.clavicleRight = makePart(92, 21, -2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 0.025F, false);
        this.clavicleRight.setPos(-3.9F, -7.9F, -0.35F);
        this.clavicleRight.zRot = -0.22F;
        this.upperChest.addChild(this.clavicleRight);

        this.clavicleLeft = makePart(92, 21, -2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 0.025F, true);
        this.clavicleLeft.setPos(3.9F, -7.9F, -0.35F);
        this.clavicleLeft.zRot = 0.22F;
        this.upperChest.addChild(this.clavicleLeft);

        // Грудные позвонки (2x2x3) — UV (14, 26)
        this.thoracicSpine1 = makeThoracicSpine(-7.4F, 0.30F);
        this.thoracicSpine2 = makeThoracicSpine(-5.5F, 0.26F);
        this.thoracicSpine3 = makeThoracicSpine(-3.6F, 0.24F);
        this.thoracicSpine4 = makeThoracicSpine(-1.7F, 0.22F);

        // Выпирающие рёбра: 4 отдельные пары (ribLeft1..4, ribRight1..4) — UV (70, 17)
        this.ribRight1 = makeRib(false, -3.56F, -6.9F);
        this.ribRight2 = makeRib(false, -3.56F, -5.0F);
        this.ribRight3 = makeRib(false, -3.56F, -3.1F);
        this.ribRight4 = makeRib(false, -3.56F, -1.2F);
        this.ribLeft1 = makeRib(true, 3.56F, -6.9F);
        this.ribLeft2 = makeRib(true, 3.56F, -5.0F);
        this.ribLeft3 = makeRib(true, 3.56F, -3.1F);
        this.ribLeft4 = makeRib(true, 3.56F, -1.2F);
        this.leftRibs = new ModelRenderer[]{this.ribLeft1, this.ribLeft2, this.ribLeft3, this.ribLeft4};
        this.rightRibs = new ModelRenderer[]{this.ribRight1, this.ribRight2, this.ribRight3, this.ribRight4};

        // Шея (3x4x3) — UV (56, 17)
        this.neck = new ModelRenderer(this);
        this.neck.setPos(0.0F, -8.0F, -0.6F);
        this.neck.texOffs(178, 4).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.0F, false);
        this.upperChest.addChild(this.neck);

        // Череп (6x7x6) — UV (2, 2)
        this.skull = new ModelRenderer(this);
        this.skull.setPos(0.0F, -3.8F, -0.35F);
        this.skull.texOffs(4, 4).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F, 0.0F, false);
        this.neck.addChild(this.skull);
        // Broken ridges follow the skull, not the camera.
        for (int side : new int[]{-1, 1}) {
            ModelRenderer splinter = makePart(8, 44, -0.5F, -3, -1, 1, 4, 2, -0.08F, false);
            splinter.setPos(side * 2.65F, side < 0 ? -5.9F : -4.5F, 1.2F);
            splinter.zRot = side * 0.39F;
            splinter.xRot = -0.51F;
            this.skull.addChild(splinter);
            for (int i=0;i<3;i++) {
                ModelRenderer barb = makePart(18,44,-0.5F,-2,-0.5F,1,3,1,-0.09F,false);
                barb.setPos(side*(3.0F+i*0.75F), -7.5F+i*0.22F, 0.5F);
                barb.zRot=side*(0.41F+i*0.32F);
                this.upperChest.addChild(barb);
            }
        }

        // Надбровные дуги (3x2x2) — UV (56, 26)
        this.browRight = makePart(108, 21, -1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.03F, false);
        this.browRight.setPos(-1.6F, -5.8F, -2.55F);
        this.browRight.zRot = 0.14F;
        this.skull.addChild(this.browRight);

        this.browLeft = makePart(108, 21, -1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.03F, true);
        this.browLeft.setPos(1.6F, -5.8F, -2.55F);
        this.browLeft.zRot = -0.14F;
        this.skull.addChild(this.browLeft);

        // Выпирающие скулы (2x2x3) — UV (2, 26)
        this.cheekboneRight = makePart(46, 21, -1.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, 0.02F, false);
        this.cheekboneRight.setPos(-2.55F, -2.8F, -1.85F);
        this.skull.addChild(this.cheekboneRight);

        this.cheekboneLeft = makePart(46, 21, -1.0F, -1.0F, -1.5F, 2.0F, 2.0F, 3.0F, 0.02F, true);
        this.cheekboneLeft.setPos(2.55F, -2.8F, -1.85F);
        this.skull.addChild(this.cheekboneLeft);

        // Глубокие глазницы (2x2x1) — UV (78, 26), маска свечения unseen_eyes.png
        this.eyeSocketRight = makePart(122, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.02F, false);
        this.eyeSocketRight.setPos(-1.6F, -4.2F, -3.05F);
        this.skull.addChild(this.eyeSocketRight);

        this.eyeSocketLeft = makePart(122, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.02F, true);
        this.eyeSocketLeft.setPos(1.6F, -4.2F, -3.05F);
        this.skull.addChild(this.eyeSocketLeft);

        // Верхний ряд зубов (4x1x1) — UV (106, 26)
        this.upperTeeth = makePart(142, 21, -2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F, 0.02F, false);
        this.upperTeeth.setPos(0.0F, -0.95F, -2.65F);
        this.skull.addChild(this.upperTeeth);

        // Подвижная нижняя челюсть (4x2x5) — UV (2, 17)
        this.lowerJaw = new ModelRenderer(this);
        this.lowerJaw.setPos(0.0F, -0.65F, 0.55F);
        this.lowerJaw.texOffs(194, 4).addBox(-2.0F, 0.0F, -3.55F, 4.0F, 2.0F, 5.0F, -0.02F, false);
        this.skull.addChild(this.lowerJaw);

        // Нижний ряд зубов (4x1x1) — UV (94, 26)
        this.lowerTeeth = makePart(156, 21, -2.0F, -0.9F, -0.5F, 4.0F, 1.0F, 1.0F, 0.02F, false);
        this.lowerTeeth.setPos(0.0F, 0.1F, -3.1F);
        this.lowerJaw.addChild(this.lowerTeeth);

        // Трёхсегментная правая рука + кисть + 3 когтя
        this.upperArmRight = makePart(58, 4, -1.0F, -0.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
        this.upperArmRight.setPos(-4.95F, -7.5F, 0.0F);
        this.upperChest.addChild(this.upperArmRight);

        this.foreArmRight = makePart(70, 4, -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
        this.foreArmRight.setPos(0.0F, 8.7F, 0.0F);
        this.upperArmRight.addChild(this.foreArmRight);

        this.handRight = makePart(60, 21, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.02F, false);
        this.handRight.setPos(0.0F, 8.7F, 0.0F);
        this.foreArmRight.addChild(this.handRight);

        this.clawRight1 = makeClaw(-0.85F, -0.65F, -0.32F, 0.15F, false);
        this.clawRight2 = makeClaw(0.0F, -0.98F, -0.48F, 0.0F, false);
        this.clawRight3 = makeClaw(0.85F, -0.55F, -0.26F, -0.15F, false);
        this.handRight.addChild(this.clawRight1);
        this.handRight.addChild(this.clawRight2);
        this.handRight.addChild(this.clawRight3);

        // Трёхсегментная левая рука + кисть + 3 когтя (mirror UV)
        this.upperArmLeft = makePart(58, 4, -1.0F, -0.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, true);
        this.upperArmLeft.setPos(4.95F, -7.5F, 0.0F);
        this.upperChest.addChild(this.upperArmLeft);

        this.foreArmLeft = makePart(70, 4, -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, true);
        this.foreArmLeft.setPos(0.0F, 8.7F, 0.0F);
        this.upperArmLeft.addChild(this.foreArmLeft);

        this.handLeft = makePart(60, 21, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.02F, true);
        this.handLeft.setPos(0.0F, 8.7F, 0.0F);
        this.foreArmLeft.addChild(this.handLeft);

        this.clawLeft1 = makeClaw(-0.85F, -0.55F, -0.26F, 0.15F, true);
        this.clawLeft2 = makeClaw(0.0F, -0.98F, -0.48F, 0.0F, true);
        this.clawLeft3 = makeClaw(0.85F, -0.65F, -0.32F, -0.15F, true);
        this.handLeft.addChild(this.clawLeft1);
        this.handLeft.addChild(this.clawLeft2);
        this.handLeft.addChild(this.clawLeft3);

        // 3-сегментные звериные ноги с обратной пяткой (hock) и когтями (дно стоп ~ Y = 24.0)
        this.thighRight = makePart(82, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.thighRight.setPos(-2.0F, 1.0F, 0.0F);
        this.pelvis.addChild(this.thighRight);

        this.shinRight = makePart(94, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
        this.shinRight.setPos(0.0F, 6.8F, 0.0F);
        this.thighRight.addChild(this.shinRight);

        this.hockRight = makePart(4, 21, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.02F, false);
        this.hockRight.setPos(0.0F, 6.8F, 0.4F);
        this.shinRight.addChild(this.hockRight);

        this.footRight = makePart(16, 21, -1.0F, 0.0F, -2.6F, 2.0F, 2.0F, 4.0F, 0.02F, false);
        this.footRight.setPos(0.0F, 3.6F, -0.6F);
        this.hockRight.addChild(this.footRight);

        this.toeClawRight1 = makeToeClaw(-0.58F, false);
        this.toeClawRight2 = makeToeClaw(0.58F, false);
        this.footRight.addChild(this.toeClawRight1);
        this.footRight.addChild(this.toeClawRight2);

        this.thighLeft = makePart(82, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, true);
        this.thighLeft.setPos(2.0F, 1.0F, 0.0F);
        this.pelvis.addChild(this.thighLeft);

        this.shinLeft = makePart(94, 4, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, true);
        this.shinLeft.setPos(0.0F, 6.8F, 0.0F);
        this.thighLeft.addChild(this.shinLeft);

        this.hockLeft = makePart(4, 21, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.02F, true);
        this.hockLeft.setPos(0.0F, 6.8F, 0.4F);
        this.shinLeft.addChild(this.hockLeft);

        this.footLeft = makePart(16, 21, -1.0F, 0.0F, -2.6F, 2.0F, 2.0F, 4.0F, 0.02F, true);
        this.footLeft.setPos(0.0F, 3.6F, -0.6F);
        this.hockLeft.addChild(this.footLeft);

        this.toeClawLeft1 = makeToeClaw(-0.58F, true);
        this.toeClawLeft2 = makeToeClaw(0.58F, true);
        this.footLeft.addChild(this.toeClawLeft1);
        this.footLeft.addChild(this.toeClawLeft2);
    }

    private ModelRenderer makePart(int u, int v, float x, float y, float z,
                                   float w, float h, float d, float def, boolean mirror) {
        ModelRenderer part = new ModelRenderer(this);
        part.texOffs(u, v).addBox(x, y, z, w, h, d, def, mirror);
        return part;
    }

    private ModelRenderer makeThoracicSpine(float yPos, float pitch) {
        ModelRenderer v = makePart(32, 21, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, 0.02F, false);
        v.setPos(0.0F, yPos, 2.05F);
        v.xRot = pitch;
        this.upperChest.addChild(v);
        return v;
    }

    private ModelRenderer makeRib(boolean isLeft, float xPos, float yPos) {
        float boxX = isLeft ? -1.9F : -1.1F;
        ModelRenderer rib = makePart(228, 4, boxX, -0.5F, -2.5F, 3.0F, 1.0F, 5.0F, 0.025F, isLeft);
        rib.setPos(xPos, yPos, 0.0F);
        rib.zRot = isLeft ? -0.16F : 0.16F;
        this.upperChest.addChild(rib);
        return rib;
    }

    private ModelRenderer makeClaw(float x, float z, float xRot, float zRot, boolean mirror) {
        ModelRenderer c = makePart(72, 21, -0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.02F, mirror);
        c.setPos(x, 2.75F, z);
        c.xRot = xRot;
        c.zRot = zRot;
        return c;
    }

    private ModelRenderer makeToeClaw(float x, boolean mirror) {
        ModelRenderer t = makePart(132, 21, -0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, 0.02F, mirror);
        t.setPos(x, 1.15F, -2.55F);
        t.xRot = 0.10F;
        return t;
    }

    @Override
    public void setupAnim(UnseenEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float yawRad = netHeadYaw * ((float) Math.PI / 180.0F);
        float pitchRad = headPitch * ((float) Math.PI / 180.0F);

        float sprintB = MathHelper.clamp(entity.animSprintBlend, 0.0F, 1.0F);
        float creepB = MathHelper.clamp(entity.animCreepBlend, 0.0F, 1.0F) * (1.0F - sprintB);
        float invB = MathHelper.clamp(entity.animInvestigateBlend, 0.0F, 1.0F) * (1.0F - sprintB);
        float retB = MathHelper.clamp(entity.animRetreatBlend, 0.0F, 1.0F);
        float crouchB = MathHelper.clamp(entity.animCrouchBlend, 0.0F, 1.0F);
        float atkRaw = MathHelper.clamp(entity.getAttackAnimTicks() / 12.0F, 0.0F, 1.0F);
        float atkEase = MathHelper.sin(atkRaw * (float) Math.PI);
        float hurtRaw = MathHelper.clamp(entity.hurtTime / 10.0F, 0.0F, 1.0F);
        float spawnRaw = MathHelper.clamp(entity.getSpawnAnimTicks() / 20.0F, 0.0F, 1.0F);
        float spawnEase = spawnRaw * spawnRaw;

        this.upperChest.zRot = 0.0F;
        this.midSpine.zRot = 0.0F;
        this.lowerSpine.zRot = 0.0F;

        // Asymmetric breathing of each rib & scapula
        for (int i = 0; i < 4; i++) {
            float lPhase = ageInTicks * 0.115F + i * 0.42F;
            float rPhase = ageInTicks * 0.110F + i * 0.48F + 0.25F;
            float lExpand = MathHelper.sin(lPhase) * (0.065F + i * 0.012F);
            float rExpand = MathHelper.sin(rPhase) * (0.060F + i * 0.014F);
            this.leftRibs[i].zRot = -0.16F - lExpand;
            this.rightRibs[i].zRot = 0.16F + rExpand;
            this.leftRibs[i].yRot = lExpand * 0.5F;
            this.rightRibs[i].yRot = -rExpand * 0.5F;
        }
        float breath = MathHelper.sin(ageInTicks * 0.11F) * 0.045F;
        this.scapulaLeft.xRot = breath * 0.7F;
        this.scapulaRight.xRot = breath * 0.7F;

        // Nervous neck micro-twitching
        float twitchWindow = ageInTicks % 61.0F;
        float twitch = (twitchWindow < 5.0F) ? (MathHelper.sin(ageInTicks * 5.6F) * 0.38F) : 0.0F;
        float neckTwitch = (twitchWindow < 5.0F) ? (MathHelper.cos(ageInTicks * 6.3F) * 0.18F) : 0.0F;

        // 1. Base idle / observe pose
        float lSpineX = 0.06F + breath * 0.4F;
        float mSpineX = 0.08F + breath * 0.4F;
        float uChestX = 0.10F + breath;
        float neckX = 0.10F + neckTwitch * 0.5F;
        float neckZ = MathHelper.sin(ageInTicks * 0.04F) * 0.05F + twitch * 0.4F;
        float skullY = yawRad;
        float skullX = pitchRad - 0.06F;
        float skullZ = 0.64F + MathHelper.sin(ageInTicks * 0.045F) * 0.11F + twitch;
        float jawX = 0.10F + Math.max(0.0F, MathHelper.sin(ageInTicks * 0.12F) * 0.12F);

        float sway = MathHelper.sin(ageInTicks * 0.055F) * 0.05F;
        float rArmX = sway - 0.08F;
        float lArmX = -sway - 0.08F;
        float rForeX = -0.22F;
        float lForeX = -0.22F;
        float rHandX = -0.14F + sway;
        float lHandX = -0.14F - sway;
        float rArmZ = 0.08F;
        float lArmZ = -0.08F;

        float walkSwing = MathHelper.cos(limbSwing * 0.6662F) * 0.45F * MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float legWave = walkSwing;
        float legBend = 0.14F;

        // 2. Smoothly blend CREEPING / STALK pose
        if (creepB > 0.005F) {
            float cw = MathHelper.cos(limbSwing * 0.62F) * 0.54F * MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
            boolean moving = limbSwingAmount > 0.03F;
            lSpineX = MathHelper.lerp(creepB, lSpineX, 0.12F + breath * 0.5F);
            mSpineX = MathHelper.lerp(creepB, mSpineX, 0.15F);
            uChestX = MathHelper.lerp(creepB, uChestX, 0.20F + breath);
            neckX = MathHelper.lerp(creepB, neckX, -0.18F + neckTwitch * 0.6F);
            neckZ = MathHelper.lerp(creepB, neckZ, twitch * 0.4F);
            skullZ = MathHelper.lerp(creepB, skullZ, moving
                    ? (0.42F + MathHelper.sin(ageInTicks * 0.09F) * 0.10F + twitch * 0.5F)
                    : (0.73F + twitch * 0.45F));
            jawX = MathHelper.lerp(creepB, jawX, moving
                    ? (0.28F + Math.max(0.0F, MathHelper.sin(ageInTicks * 0.22F) * 0.14F))
                    : 0.32F);
            legWave = MathHelper.lerp(creepB, legWave, moving ? cw : 0.0F);
            legBend = MathHelper.lerp(creepB, legBend, moving ? 0.28F : 0.24F);
            rArmX = MathHelper.lerp(creepB, rArmX, moving ? (-0.60F - cw * 0.35F) : -0.38F);
            lArmX = MathHelper.lerp(creepB, lArmX, moving ? (-0.60F + cw * 0.35F) : -0.38F);
            rForeX = MathHelper.lerp(creepB, rForeX, moving ? -0.62F : -0.48F);
            lForeX = MathHelper.lerp(creepB, lForeX, moving ? -0.62F : -0.48F);
            rHandX = MathHelper.lerp(creepB, rHandX, moving ? -0.32F : -0.24F);
            lHandX = MathHelper.lerp(creepB, lHandX, moving ? -0.32F : -0.24F);
            rArmZ = MathHelper.lerp(creepB, rArmZ, 0.14F);
            lArmZ = MathHelper.lerp(creepB, lArmZ, -0.14F);
        }

        // 3. Smoothly blend SPRINT / CHASE pose
        if (sprintB > 0.005F) {
            float stride = Math.max(limbSwingAmount, entity.isISeeYouChaseMode() ? 0.98F : 0.0F);
            float t = entity.isISeeYouChaseMode() ? ageInTicks * 0.85F : limbSwing * 0.6662F;
            float runWave = MathHelper.cos(t) * 0.92F * stride;
            lSpineX = MathHelper.lerp(sprintB, lSpineX, 0.16F + breath * 0.6F);
            mSpineX = MathHelper.lerp(sprintB, mSpineX, 0.20F + breath * 0.5F);
            uChestX = MathHelper.lerp(sprintB, uChestX, 0.24F + breath);
            neckX = MathHelper.lerp(sprintB, neckX, -0.32F + neckTwitch);
            neckZ = MathHelper.lerp(sprintB, neckZ, MathHelper.sin(ageInTicks * 3.1F) * 0.12F);
            skullX = MathHelper.lerp(sprintB, skullX, pitchRad - 0.10F);
            skullZ = MathHelper.lerp(sprintB, skullZ, MathHelper.sin(ageInTicks * 2.9F) * 0.20F + twitch * 0.6F);
            jawX = MathHelper.lerp(sprintB, jawX, 0.68F + MathHelper.sin(ageInTicks * 2.1F) * 0.16F);
            legWave = MathHelper.lerp(sprintB, legWave, runWave);
            legBend = MathHelper.lerp(sprintB, legBend, 0.22F);
            rArmX = MathHelper.lerp(sprintB, rArmX, -1.35F + MathHelper.cos(t + (float) Math.PI) * 0.52F * stride);
            lArmX = MathHelper.lerp(sprintB, lArmX, -1.35F + MathHelper.cos(t) * 0.52F * stride);
            rForeX = MathHelper.lerp(sprintB, rForeX, -0.48F);
            lForeX = MathHelper.lerp(sprintB, lForeX, -0.48F);
            rHandX = MathHelper.lerp(sprintB, rHandX, -0.25F + MathHelper.sin(ageInTicks * 1.9F) * 0.18F);
            lHandX = MathHelper.lerp(sprintB, lHandX, -0.25F - MathHelper.sin(ageInTicks * 1.9F) * 0.18F);
            rArmZ = MathHelper.lerp(sprintB, rArmZ, 0.20F + MathHelper.sin(ageInTicks * 1.4F) * 0.10F);
            lArmZ = MathHelper.lerp(sprintB, lArmZ, -0.20F - MathHelper.sin(ageInTicks * 1.4F) * 0.10F);
        }

        // 4. INVESTIGATE head-scan & curious listening pose
        if (invB > 0.005F) {
            float scan = MathHelper.sin(ageInTicks * 0.13F);
            uChestX = MathHelper.lerp(invB, uChestX, 0.22F);
            neckX = MathHelper.lerp(invB, neckX, 0.18F);
            skullY = MathHelper.lerp(invB, skullY, yawRad + scan * 0.42F);
            skullZ = MathHelper.lerp(invB, skullZ, scan * 0.26F);
            rArmX = MathHelper.lerp(invB, rArmX, -0.82F);
            rForeX = MathHelper.lerp(invB, rForeX, -0.78F);
            jawX = MathHelper.lerp(invB, jawX, 0.22F);
        }

        // 5. RETREAT recoil pose (shielding eyes from Flashbang / Ward Totem)
        if (retB > 0.005F) {
            lSpineX = MathHelper.lerp(retB, lSpineX, -0.10F);
            uChestX = MathHelper.lerp(retB, uChestX, -0.16F);
            neckX = MathHelper.lerp(retB, neckX, -0.22F);
            skullX = MathHelper.lerp(retB, skullX, -0.18F);
            skullZ = MathHelper.lerp(retB, skullZ, MathHelper.sin(ageInTicks * 2.4F) * 0.25F);
            rArmX = MathHelper.lerp(retB, rArmX, -1.62F);
            lArmX = MathHelper.lerp(retB, lArmX, -1.55F);
            rForeX = MathHelper.lerp(retB, rForeX, -0.95F);
            lForeX = MathHelper.lerp(retB, lForeX, -0.95F);
            rArmZ = MathHelper.lerp(retB, rArmZ, -0.28F);
            lArmZ = MathHelper.lerp(retB, lArmZ, 0.28F);
            jawX = MathHelper.lerp(retB, jawX, 0.56F);
        }

        // 6. Synced server ATTACK claw slash (12 ticks)
        if (atkEase > 0.005F) {
            uChestX += atkEase * 0.24F;
            rArmX -= atkEase * 1.15F;
            lArmX -= atkEase * 0.95F;
            rForeX -= atkEase * 0.35F;
            lForeX -= atkEase * 0.30F;
            jawX = Math.max(jawX, 0.25F + atkEase * 0.65F);
        }

        // 7. HURT flinch
        if (hurtRaw > 0.005F) {
            uChestX -= hurtRaw * 0.24F;
            skullX -= hurtRaw * 0.26F;
            skullZ += MathHelper.sin(ageInTicks * 4.2F) * hurtRaw * 0.22F;
            rArmZ += hurtRaw * 0.28F;
            lArmZ -= hurtRaw * 0.28F;
        }

        // 8. SPAWN emergence (20 ticks)
        if (spawnEase > 0.005F) {
            lSpineX += spawnEase * 0.32F;
            uChestX += spawnEase * 0.36F;
            rArmX -= spawnEase * 0.55F;
            lArmX -= spawnEase * 0.55F;
            crouchB = Math.max(crouchB, spawnEase * 0.72F);
        }

        // Apply upper body
        this.lowerSpine.xRot = lSpineX + crouchB * 0.30F;
        this.midSpine.xRot = mSpineX + crouchB * 0.34F;
        this.upperChest.xRot = uChestX + crouchB * 0.38F;
        this.neck.xRot = neckX - crouchB * 0.68F;
        this.neck.zRot = neckZ;
        this.skull.yRot = skullY;
        this.skull.xRot = skullX - crouchB * 0.20F;
        this.skull.zRot = skullZ;
        float curl = 0.12F * MathHelper.sin(ageInTicks * 0.16F) - 0.18F * sprintB;
        clawLeft1.xRot = clawRight3.xRot = -0.26F+curl;
        clawLeft2.xRot = clawRight2.xRot = -0.48F+curl*0.66F;
        clawLeft3.xRot = clawRight1.xRot = -0.32F-curl*0.42F;
        this.lowerJaw.xRot = jawX;

        this.upperArmRight.xRot = rArmX - crouchB * 0.42F;
        this.upperArmLeft.xRot = lArmX - crouchB * 0.42F;
        this.foreArmRight.xRot = rForeX;
        this.foreArmLeft.xRot = lForeX;
        this.handRight.xRot = rHandX;
        this.handLeft.xRot = lHandX;
        this.upperArmRight.zRot = rArmZ;
        this.upperArmLeft.zRot = lArmZ;

        // Apply beast legs (with smooth crouching bend)
        float crouchLegBend = crouchB * 0.46F;
        applyBeastLeg(this.thighRight, this.shinRight, this.hockRight, this.footRight, legWave, legBend + crouchLegBend);
        applyBeastLeg(this.thighLeft, this.shinLeft, this.hockLeft, this.footLeft, -legWave, legBend + crouchLegBend);

        // Analytical ground contact: keeps lowest planted foot EXACTLY on Y = 24.00 in ALL poses (zero floor sink!)
        float pelvisRightY = computeSupportPelvisY(this.thighRight.xRot, this.shinRight.xRot, this.hockRight.xRot, this.footRight.xRot);
        float pelvisLeftY = computeSupportPelvisY(this.thighLeft.xRot, this.shinLeft.xRot, this.hockLeft.xRot, this.footLeft.xRot);
        this.pelvis.y = Math.min(pelvisRightY, pelvisLeftY);

        // Death convulsions without tipping on side
        if (entity.deathTime > 0) {
            float spasm = MathHelper.sin(ageInTicks * 5.0F) * 0.46F;
            this.upperChest.zRot = spasm * 0.45F;
            this.midSpine.zRot = -spasm * 0.30F;
            this.lowerSpine.zRot = spasm * 0.22F;
            this.skull.zRot += spasm * 1.15F;
            this.skull.xRot -= 0.28F + MathHelper.abs(spasm) * 0.35F;
            this.lowerJaw.xRot = 0.85F + MathHelper.abs(spasm) * 0.65F;
            this.upperArmRight.zRot += 0.58F + spasm * 0.75F;
            this.upperArmLeft.zRot -= 0.58F - spasm * 0.75F;
            this.upperArmRight.xRot -= 0.65F - spasm * 0.45F;
            this.upperArmLeft.xRot -= 0.65F + spasm * 0.45F;
        }
    }

    private float computeSupportPelvisY(float thighRot, float shinRot, float hockRot, float footRot) {
        float a1 = thighRot;
        float a2 = a1 + shinRot;
        float a3 = a2 + hockRot;
        float a4 = a3 + footRot;
        float dy1 = 6.8F * MathHelper.cos(a1);
        float dy2 = 6.8F * MathHelper.cos(a2) - 0.4F * MathHelper.sin(a2);
        float dy3 = 3.6F * MathHelper.cos(a3) + 0.6F * MathHelper.sin(a3);
        float cos4 = MathHelper.cos(a4);
        float sin4 = MathHelper.sin(a4);
        float soleFront = 2.02F * cos4 + 2.62F * sin4;
        float soleBack = 2.02F * cos4 - 1.42F * sin4;
        float toeTip = 1.8691F * cos4 + 4.5080F * sin4;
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
