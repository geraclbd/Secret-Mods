package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Fullbright emissive eye/glow layer shared cleanly across all Advanced Entity Expansion monsters.
 */
@OnlyIn(Dist.CLIENT)
public class AdvancedEyesLayer<T extends Entity, M extends EntityModel<T>> extends LayerRenderer<T, M> {

    private final RenderType eyesRenderType;

    public AdvancedEyesLayer(IEntityRenderer<T, M> parent, ResourceLocation eyesTexture) {
        super(parent);
        this.eyesRenderType = RenderType.eyes(eyesTexture);
    }

    @Override
    public void render(MatrixStack ms, IRenderTypeBuffer buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        IVertexBuilder vb = buffer.getBuffer(this.eyesRenderType);
        this.getParentModel().renderToBuffer(ms, vb, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
