package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.UnseenModel;
import com.theunseen.entity.UnseenEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UnseenEyesLayer extends AbstractEyesLayer<UnseenEntity, UnseenModel> {

    private static final RenderType EYES_RENDER_TYPE = RenderType.eyes(
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/unseen_eyes.png")
    );

    public UnseenEyesLayer(IEntityRenderer<UnseenEntity, UnseenModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack matrixStack, IRenderTypeBuffer buffer, int packedLight, UnseenEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity == null || !entity.isAlive() || entity.removed || entity.deathTime > 0 || entity.isInvisible()) {
            return;
        }
        super.render(matrixStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public RenderType renderType() {
        return EYES_RENDER_TYPE;
    }
}
