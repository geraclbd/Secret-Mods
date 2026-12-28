package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.TheUnseenMod;
import com.theunseen.nightfall.grenade.NightfallGrenadeEntity;
import com.theunseen.nightfall.grenade.NightfallGrenadeType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Spinning 3D tactical canister renderer for thrown Nightfall grenades.
 */
@OnlyIn(Dist.CLIENT)
public class NightfallGrenadeRenderer extends EntityRenderer<NightfallGrenadeEntity> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/nightfall_tracer.png");

    public NightfallGrenadeRenderer(EntityRendererManager mgr) {
        super(mgr);
    }

    @Override
    public void render(NightfallGrenadeEntity entity, float yaw, float partialTicks,
                       MatrixStack ms, IRenderTypeBuffer buf, int packedLight) {
        NightfallGrenadeType type = entity.getGrenadeType();
        int r = 120, g = 130, b = 125;
        switch (type) {
            case FRAG: r = 90; g = 115; b = 82; break;
            case FLASHBANG: r = 215; g = 220; b = 225; break;
            case SMOKE: r = 120; g = 125; b = 132; break;
            case UV: r = 110; g = 185; b = 255; break;
            case EMP: r = 255; g = 215; b = 70; break;
            case STASIS: r = 120; g = 240; b = 235; break;
            case VOID: r = 165; g = 65; b = 235; break;
            default: break;
        }

        float spin = (entity.tickCount + partialTicks) * 18.0F;
        ms.pushPose();
        ms.translate(0.0D, 0.14D, 0.0D);
        ms.mulPose(Vector3f.YP.rotationDegrees(spin));
        ms.mulPose(Vector3f.XP.rotationDegrees(spin * 0.65F));

        IVertexBuilder vb = buf.getBuffer(RenderType.entitySolid(TEX));
        Matrix4f m = ms.last().pose();
        float s = 0.11F;
        float h = 0.16F;
        // Simple 6-face canister prism
        face(vb, m, -s, -h, s, s, -h, s, s, h, s, -s, h, s, r, g, b, packedLight);
        face(vb, m, s, -h, -s, -s, -h, -s, -s, h, -s, s, h, -s, r, g, b, packedLight);
        face(vb, m, -s, -h, -s, -s, -h, s, -s, h, s, -s, h, -s, r, g, b, packedLight);
        face(vb, m, s, -h, s, s, -h, -s, s, h, -s, s, h, s, r, g, b, packedLight);
        face(vb, m, -s, h, s, s, h, s, s, h, -s, -s, h, -s, r, g, b, packedLight);
        face(vb, m, -s, -h, -s, s, -h, -s, s, -h, s, -s, -h, s, r, g, b, packedLight);

        ms.popPose();
        super.render(entity, yaw, partialTicks, ms, buf, packedLight);
    }

    private static void face(IVertexBuilder vb, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             int r, int g, int b, int light) {
        vb.vertex(m, x0, y0, z0).color(r, g, b, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(m, x1, y1, z1).color(r, g, b, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(m, x2, y2, z2).color(r, g, b, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vb.vertex(m, x3, y3, z3).color(r, g, b, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(NightfallGrenadeEntity entity) {
        return TEX;
    }
}
