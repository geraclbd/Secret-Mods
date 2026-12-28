package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.CeilingDwellerModel;
import com.theunseen.entity.CeilingDwellerEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tilts/inverts The Ceiling Dweller model cleanly to match its real solid-surface normal.
 */
@OnlyIn(Dist.CLIENT)
public class CeilingDwellerRenderer extends MobRenderer<CeilingDwellerEntity, CeilingDwellerModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/ceiling_dweller.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/ceiling_dweller_eyes.png");

    public CeilingDwellerRenderer(EntityRendererManager mgr) {
        super(mgr, new CeilingDwellerModel(), 0.55F);
        this.addLayer(new AdvancedEyesLayer<CeilingDwellerEntity, CeilingDwellerModel>(this, EYES));
    }

    @Override
    protected void setupRotations(CeilingDwellerEntity entity, MatrixStack ms, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entity, ms, ageInTicks, rotationYaw, partialTicks);
        int face = entity.getSurfaceFace();
        if (face == CeilingDwellerEntity.FACE_CEILING) {
            ms.translate(0.0D, entity.getBbHeight() + 0.15D, 0.0D);
            ms.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        } else if (face == CeilingDwellerEntity.FACE_NORTH) {
            ms.mulPose(Vector3f.XP.rotationDegrees(90.0F));
        } else if (face == CeilingDwellerEntity.FACE_SOUTH) {
            ms.mulPose(Vector3f.XP.rotationDegrees(-90.0F));
        } else if (face == CeilingDwellerEntity.FACE_WEST) {
            ms.mulPose(Vector3f.ZP.rotationDegrees(-90.0F));
        } else if (face == CeilingDwellerEntity.FACE_EAST) {
            ms.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CeilingDwellerEntity entity) {
        return TEX;
    }
}
