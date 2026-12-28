package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.TheUnseenMod;
import com.theunseen.nightfall.weapon.NightfallAmmoType;
import com.theunseen.nightfall.weapon.NightfallProjectileEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Renders fast ammo-colored glowing elongated tracer/energy bolts (zero per-frame heap allocations).
 */
@OnlyIn(Dist.CLIENT)
public class NightfallProjectileRenderer extends EntityRenderer<NightfallProjectileEntity> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/nightfall_tracer.png");

    public NightfallProjectileRenderer(EntityRendererManager mgr) {
        super(mgr);
    }

    @Override
    public void render(NightfallProjectileEntity entity, float yaw, float partialTicks,
                       MatrixStack ms, IRenderTypeBuffer buf, int packedLight) {
        Vector3d dm = entity.getDeltaMovement();
        float h = MathHelper.sqrt(dm.x * dm.x + dm.z * dm.z);
        float yRot = (float) (MathHelper.atan2(dm.x, dm.z) * 57.2957795D);
        float xRot = (float) (MathHelper.atan2(dm.y, h) * 57.2957795D);

        NightfallAmmoType at = entity.getAmmoType();
        int r = 255, g = 215, b = 120;
        switch (at) {
            case ARMOR_PIERCING: r = 255; g = 185; b = 55; break;
            case ULTRAVIOLET: r = 90; g = 230; b = 255; break;
            case SILVER: r = 235; g = 242; b = 255; break;
            case ENERGY: r = 80; g = 155; b = 255; break;
            case EMP: r = 255; g = 235; b = 75; break;
            case ANTI_PARANORMAL: r = 210; g = 95; b = 255; break;
            case VOID_ENERGY: r = 175; g = 55; b = 255; break;
            default: break;
        }

        ms.pushPose();
        ms.mulPose(Vector3f.YP.rotationDegrees(yRot));
        ms.mulPose(Vector3f.XP.rotationDegrees(-xRot));

        IVertexBuilder vb = buf.getBuffer(RenderType.entityTranslucent(TEX));
        Matrix4f mat = ms.last().pose();
        int fullBright = 0x00F000F0;

        float w = 0.052F;
        float len = 0.68F;
        quad(vb, mat, -w, 0.0F, -len, w, 0.0F, len, r, g, b, fullBright);
        quad(vb, mat, 0.0F, -w, -len, 0.0F, w, len, r, g, b, fullBright);

        ms.popPose();
        super.render(entity, yaw, partialTicks, ms, buf, packedLight);
    }

    private static void quad(IVertexBuilder vb, Matrix4f mat,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             int r, int g, int b, int light) {
        vb.vertex(mat, x0, y0, z0).color(255, 255, 245, 245).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(mat, x1, y1, z0).color(255, 255, 245, 245).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(mat, x1, y1, z1).color(r, g, b, 95).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(mat, x0, y0, z1).color(r, g, b, 95).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(NightfallProjectileEntity entity) {
        return TEX;
    }
}
