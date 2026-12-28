package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.CrawlerModel;
import com.theunseen.entity.CrawlerEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CrawlerRenderer extends MobRenderer<CrawlerEntity, CrawlerModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/crawler.png");

    public CrawlerRenderer(EntityRendererManager renderManager) {
        super(renderManager, new CrawlerModel(), 0.55F);
        this.addLayer(new CrawlerEyesLayer(this));
    }

    @Override
    protected void scale(CrawlerEntity entity, MatrixStack ms, float partialTicks) {
        int face = entity.getClimbFace();
        if (face == CrawlerEntity.FACE_CEILING) {
            ms.translate(0.0D, entity.getBbHeight() + 0.05D, 0.0D);
            ms.mulPose(Vector3f.XP.rotationDegrees(180.0F));
        } else if (face >= CrawlerEntity.FACE_NORTH && face <= CrawlerEntity.FACE_EAST) {
            ms.translate(0.0D, 0.45D, 0.0D);
            ms.mulPose(Vector3f.XP.rotationDegrees(90.0F));
        }
        if (entity.deathTime > 0) {
            float progress = MathHelper.clamp((entity.deathTime + partialTicks) / 20.0F, 0.0F, 1.0F);
            float sc = Math.max(0.1F, 1.0F - progress * 0.85F);
            ms.scale(sc, sc, sc);
        }
    }

    @Override
    protected float getFlipDegrees(CrawlerEntity entity) {
        return 0.0F;
    }

    @Override
    protected boolean shouldShowName(CrawlerEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(CrawlerEntity entity) {
        return TEXTURE;
    }
}
