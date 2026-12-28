package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.FrenziedModel;
import com.theunseen.entity.FrenziedEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FrenziedEyesLayer extends AbstractEyesLayer<FrenziedEntity, FrenziedModel> {

    private static final RenderType FRENZIED_EYES_RENDER_TYPE = RenderType.eyes(
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/frenzied_eyes.png")
    );

    public FrenziedEyesLayer(IEntityRenderer<FrenziedEntity, FrenziedModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack matrixStack, IRenderTypeBuffer buffer, int packedLight, FrenziedEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity == null || !entity.isAlive() || entity.removed || entity.deathTime > 0 || entity.isInvisible()) {
            return;
        }
        super.render(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public RenderType renderType() {
        return FRENZIED_EYES_RENDER_TYPE;
    }
}
