package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.client.nightfall.model.NightfallWeaponModels;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Unified ItemStackTileEntityRenderer handling every display context for all 9 NIGHTFALL weapons:
 * Inventory (GUI), Ground drop, Item Frame (FIXED), Third-Person (TP), First-Person (FP), and Workbench preview.
 */
@OnlyIn(Dist.CLIENT)
public class NightfallWeaponISTER extends ItemStackTileEntityRenderer {

    @Override
    public void renderByItem(ItemStack stack, ItemCameraTransforms.TransformType transform,
                             MatrixStack ms, IRenderTypeBuffer buf, int packedLight, int packedOverlay) {
        if (stack.isEmpty() || !(stack.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        String wid = ((NightfallWeaponItem) stack.getItem()).spec.id;
        AbstractNightfallWeaponModel model = NightfallWeaponModels.get(wid);
        model.resetDynamicPose();

        ms.pushPose();
        // builtin/entity starts at corner (0,0,0) of unit cube — center it at (0.5, 0.5, 0.5)
        ms.translate(0.5D, 0.5D, 0.5D);

        switch (transform) {
            case GUI:
                ms.translate(model.guiOffX, model.guiOffY, 0.0D);
                ms.mulPose(Vector3f.XP.rotationDegrees(10.0F));
                ms.mulPose(Vector3f.YP.rotationDegrees(90.0F));
                ms.mulPose(Vector3f.ZP.rotationDegrees(-18.0F));
                float guiS = model.guiScale * 0.52F;
                ms.scale(guiS, guiS, guiS);
                break;
            case GROUND:
                ms.translate(0.0D, -0.10D, 0.0D);
                ms.mulPose(Vector3f.YP.rotationDegrees(45.0F));
                float gndS = model.guiScale * 0.38F;
                ms.scale(gndS, gndS, gndS);
                break;
            case FIXED:
                ms.translate(0.0D, 0.02D, 0.02D);
                ms.mulPose(Vector3f.YP.rotationDegrees(90.0F));
                float fixS = model.guiScale * 0.55F;
                ms.scale(fixS, fixS, fixS);
                break;
            case THIRD_PERSON_RIGHT_HAND:
            case THIRD_PERSON_LEFT_HAND:
                ms.translate(0.0D, 0.02D, -0.06D);
                ms.mulPose(Vector3f.XP.rotationDegrees(-8.0F));
                float s = model.tpScale * 0.52F;
                ms.scale(s, s, s);
                break;
            case FIRST_PERSON_RIGHT_HAND:
            case FIRST_PERSON_LEFT_HAND:
                // First-person is driven cleanly by NightfallWeaponRenderer with full two-handed animation!
                ms.scale(model.fpScale, model.fpScale, model.fpScale);
                break;
            default:
                ms.scale(0.8F, 0.8F, 0.8F);
                break;
        }

        model.render(ms, buf, packedLight, packedOverlay, stack);
        ms.popPose();
    }

    public static void renderWorkbenchPreview(ItemStack stack, float yawDeg, MatrixStack ms,
                                              IRenderTypeBuffer buf, int packedLight, int packedOverlay) {
        if (stack.isEmpty() || !(stack.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        String wid = ((NightfallWeaponItem) stack.getItem()).spec.id;
        AbstractNightfallWeaponModel model = NightfallWeaponModels.get(wid);
        model.resetDynamicPose();
        ms.pushPose();
        // Rotate to crisp 3/4 side profile (+90 deg base so barrel runs horizontally across the preview!)
        ms.mulPose(Vector3f.XP.rotationDegrees(12.0F));
        ms.mulPose(Vector3f.YP.rotationDegrees(90.0F + yawDeg));
        float sc = model.guiScale * 0.68F;
        ms.scale(sc, sc, sc);
        model.render(ms, buf, packedLight, packedOverlay, stack);
        ms.popPose();
    }
}
