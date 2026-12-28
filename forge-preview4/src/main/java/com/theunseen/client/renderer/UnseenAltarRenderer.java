package com.theunseen.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.block.entity.UnseenAltarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 3D-рендер ритуального предмета (EyeOfHorrorGod / AbyssalHeart), парящего и плавно
 * вращающегося над ядром алтаря Незримого во время 100-тикового ритуала.
 * Изолирован строго на Dist.CLIENT (Dedicated Server Safety).
 */
@OnlyIn(Dist.CLIENT)
public class UnseenAltarRenderer extends TileEntityRenderer<UnseenAltarBlockEntity> {

    public UnseenAltarRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(UnseenAltarBlockEntity tile, float partialTicks, MatrixStack matrixStack,
                       IRenderTypeBuffer buffer, int combinedLight, int combinedOverlay) {
        if (tile == null || tile.getLevel() == null) {
            return;
        }
        ItemStack stack = tile.getRitualItem();
        if (stack == null || stack.isEmpty()) {
            return;
        }

        float time = tile.getLevel().getGameTime() + partialTicks;
        float progress = MathHelper.clamp(
                (tile.getRitualTicks() + partialTicks) / (float) UnseenAltarBlockEntity.TOTAL_RITUAL_TICKS,
                0.0F, 1.0F
        );
        float bob = MathHelper.sin(time * (0.10F + progress * 0.25F)) * 0.08F;
        float liftY = 1.28F + bob + progress * 0.62F;
        float spinDeg = (time * 3.5F) + (progress * progress * 720.0F);
        float scale = 0.85F + progress * 0.28F;

        matrixStack.pushPose();
        try {
            matrixStack.translate(0.5D, liftY, 0.5D);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(spinDeg));
            matrixStack.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack,
                    ItemCameraTransforms.TransformType.GROUND,
                    15728880,
                    combinedOverlay,
                    matrixStack,
                    buffer
            );
        } finally {
            matrixStack.popPose();
        }
    }
}
