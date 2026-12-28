package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.UnseenModel;
import com.theunseen.entity.UnseenEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UnseenRenderer extends MobRenderer<UnseenEntity, UnseenModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/unseen.png");

    public UnseenRenderer(EntityRendererManager renderManager) {
        super(renderManager, new UnseenModel(), 0.35F);
        this.addLayer(new UnseenEyesLayer(this));
    }

    @Override
    protected float getFlipDegrees(UnseenEntity entity) {
        return 0.0F;
    }

    @Override
    protected void scale(UnseenEntity entity, MatrixStack matrixStack, float partialTicks) {
        if (entity.deathTime > 0) {
            float progress = MathHelper.clamp((entity.deathTime + partialTicks) / 24.0F, 0.0F, 1.0F);
            float tremor = (1.0F - progress) * 0.09F;
            matrixStack.translate(
                    MathHelper.sin((entity.deathTime + partialTicks) * 2.9F) * tremor,
                    progress * 0.45D,
                    MathHelper.cos((entity.deathTime + partialTicks) * 3.1F) * tremor
            );
            float xz = Math.max(0.05F, 1.0F - progress * 0.72F);
            float y = Math.max(0.05F, 1.0F - progress * 0.88F);
            matrixStack.scale(xz, y, xz);
        }
    }

    @Override
    protected boolean shouldShowName(UnseenEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(UnseenEntity entity) {
        return TEXTURE;
    }
}
