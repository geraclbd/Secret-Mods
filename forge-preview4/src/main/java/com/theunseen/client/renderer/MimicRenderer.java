package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.MimicModel;
import com.theunseen.entity.MimicEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MimicRenderer extends MobRenderer<MimicEntity, MimicModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/mimic.png");

    public MimicRenderer(EntityRendererManager renderManager) {
        super(renderManager, new MimicModel(), 0.42F);
        this.addLayer(new MimicEyesLayer(this));
    }

    @Override
    protected void scale(MimicEntity entity, MatrixStack ms, float partialTicks) {
        float rev = MathHelper.clamp(entity.animRevealBlend, 0.0F, 1.0F);
        float stretchY = 1.0F + rev * 0.14F;
        ms.scale(1.0F - rev * 0.06F, stretchY, 1.0F - rev * 0.06F);
        if (entity.deathTime > 0) {
            float progress = MathHelper.clamp((entity.deathTime + partialTicks) / 22.0F, 0.0F, 1.0F);
            ms.scale(Math.max(0.1F, 1.0F - progress * 0.7F), Math.max(0.05F, 1.0F - progress * 0.9F), Math.max(0.1F, 1.0F - progress * 0.7F));
        }
    }

    @Override
    protected float getFlipDegrees(MimicEntity entity) {
        return 0.0F;
    }

    @Override
    protected boolean shouldShowName(MimicEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(MimicEntity entity) {
        return TEXTURE;
    }
}
