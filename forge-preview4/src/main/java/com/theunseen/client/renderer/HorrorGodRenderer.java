package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.HorrorGodModel;
import com.theunseen.entity.HorrorGodEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HorrorGodRenderer extends MobRenderer<HorrorGodEntity, HorrorGodModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/horror_god.png");

    public HorrorGodRenderer(EntityRendererManager renderManager) {
        super(renderManager, new HorrorGodModel(), 1.2F);
        this.addLayer(new HorrorGodEyesLayer(this));
    }

    @Override
    protected float getFlipDegrees(HorrorGodEntity entity) {
        return 0.0F;
    }

    @Override
    protected void scale(HorrorGodEntity entity, MatrixStack matrixStack, float partialTicks) {
        if (entity.deathTime > 0) {
            float progress = MathHelper.clamp((entity.deathTime + partialTicks) / 34.0F, 0.0F, 1.0F);
            float tremor = (1.0F - progress) * 0.16F;
            matrixStack.translate(
                    MathHelper.sin((entity.deathTime + partialTicks) * 2.8F) * tremor,
                    progress * 0.55D,
                    MathHelper.cos((entity.deathTime + partialTicks) * 3.3F) * tremor
            );
            float xz = Math.max(0.05F, 1.0F - progress * 0.72F);
            float y = Math.max(0.05F, 1.0F - progress * 0.88F);
            matrixStack.scale(xz, y, xz);
        }
    }

    @Override
    protected boolean shouldShowName(HorrorGodEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(HorrorGodEntity entity) {
        return TEXTURE;
    }
}
