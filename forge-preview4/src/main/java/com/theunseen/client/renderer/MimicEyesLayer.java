package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.MimicModel;
import com.theunseen.entity.MimicEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MimicEyesLayer extends AbstractEyesLayer<MimicEntity, MimicModel> {

    private static final RenderType EYES_TYPE = RenderType.eyes(
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/mimic_eyes.png")
    );

    public MimicEyesLayer(IEntityRenderer<MimicEntity, MimicModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack ms, IRenderTypeBuffer buffer, int packedLight, MimicEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity == null || !entity.isAlive() || entity.removed || entity.deathTime > 0
                || entity.isInvisible() || entity.animRevealBlend < 0.12F) {
            return;
        }
        super.render(ms, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public RenderType renderType() {
        return EYES_TYPE;
    }
}
