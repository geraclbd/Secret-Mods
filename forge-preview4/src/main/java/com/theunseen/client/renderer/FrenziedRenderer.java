package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.FrenziedModel;
import com.theunseen.entity.FrenziedEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FrenziedRenderer extends MobRenderer<FrenziedEntity, FrenziedModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/frenzied.png");

    public FrenziedRenderer(EntityRendererManager renderManager) {
        super(renderManager, new FrenziedModel(), 0.45F);
        this.addLayer(new FrenziedEyesLayer(this));
    }

    @Override
    protected float getFlipDegrees(FrenziedEntity entity) {
        return 0.0F;
    }

    @Override
    protected void scale(FrenziedEntity entity, MatrixStack matrixStack, float partialTicks) {
        if (entity.deathTime > 0) {
            float progress = MathHelper.clamp((entity.deathTime + partialTicks) / 24.0F, 0.0F, 1.0F);
            float tremor = (1.0F - progress) * 0.11F;
            matrixStack.translate(
                    MathHelper.sin((entity.deathTime + partialTicks) * 3.2F) * tremor,
                    progress * 0.45D,
                    MathHelper.cos((entity.deathTime + partialTicks) * 3.5F) * tremor
            );
            float xz = Math.max(0.05F, 1.0F - progress * 0.72F);
            float y = Math.max(0.05F, 1.0F - progress * 0.88F);
            matrixStack.scale(xz, y, xz);
        }
    }

    @Override
    protected boolean shouldShowName(FrenziedEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(FrenziedEntity entity) {
        return TEXTURE;
    }
}
