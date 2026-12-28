package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.ColossusModel;
import com.theunseen.entity.ColossusEntity;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Scales The Colossus 3.0x (~38-42 blocks tall visual horizon silhouette) with extended culling.
 */
@OnlyIn(Dist.CLIENT)
public class ColossusRenderer extends MobRenderer<ColossusEntity, ColossusModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/colossus.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/colossus_eyes.png");

    public ColossusRenderer(EntityRendererManager mgr) {
        super(mgr, new ColossusModel(), 1.8F);
        this.addLayer(new AdvancedEyesLayer<ColossusEntity, ColossusModel>(this, EYES));
    }

    @Override
    protected void scale(ColossusEntity entity, MatrixStack ms, float partialTickTime) {
        ms.scale(3.0F, 3.0F, 3.0F);
    }

    @Override
    public boolean shouldRender(ColossusEntity entity, ClippingHelper camera, double camX, double camY, double camZ) {
        double dx = entity.getX() - camX;
        double dz = entity.getZ() - camZ;
        return (dx * dx + dz * dz) <= (220.0D * 220.0D);
    }

    @Override
    public ResourceLocation getTextureLocation(ColossusEntity entity) {
        return TEX;
    }
}
