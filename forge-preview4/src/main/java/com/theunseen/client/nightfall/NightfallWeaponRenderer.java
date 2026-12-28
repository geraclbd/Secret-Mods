package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.client.nightfall.anim.NightfallAnimController;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.client.nightfall.model.NightfallWeaponModels;
import com.theunseen.config.ModConfig;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderHandEvent;

/**
 * Full two-handed First-Person weapon renderer for Project NIGHTFALL 2.0.
 * Uses clean skin-textured forearm ModelRenderers (Steve/Alex aware) anchored
 * directly to each weapon's grip & handguard — zero giant misaligned shoulder arms!
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallWeaponRenderer {

    private static final ModelRenderer RIGHT_ARM_WIDE = buildArm(false, false);
    private static final ModelRenderer LEFT_ARM_WIDE = buildArm(true, false);
    private static final ModelRenderer RIGHT_ARM_SLIM = buildArm(false, true);
    private static final ModelRenderer LEFT_ARM_SLIM = buildArm(true, true);

    private NightfallWeaponRenderer() {
    }

    private static ModelRenderer buildArm(boolean left, boolean slim) {
        ModelRenderer arm = new ModelRenderer(64, 64, left ? 32 : 40, left ? 48 : 16);
        int w = slim ? 3 : 4;
        // Forearm extends backward along +Z from hand at (0,0,0) toward viewer shoulder!
        arm.addBox(-w * 0.5F, -2.0F, 0.0F, w, 4.0F, 11.0F, 0.0F);
        return arm;
    }

    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayerEntity player = mc.player;
        if (player == null) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        if (main.isEmpty() || !(main.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        if (event.getHand() == Hand.OFF_HAND) {
            event.setCanceled(true);
            return;
        }
        event.setCanceled(true);

        NightfallWeaponSpec spec = ((NightfallWeaponItem) main.getItem()).spec;
        AbstractNightfallWeaponModel model = NightfallWeaponModels.get(spec.id);
        float pt = event.getPartialTicks();
        NightfallAnimController.solve(player, main, model, pt);
        NightfallAnimController.Pose pose = NightfallAnimController.POSE;

        MatrixStack ms = event.getMatrixStack();
        IRenderTypeBuffer buf = event.getBuffers();
        int light = event.getLight();
        if (NightfallClientState.muzzleLightPulseTicks > 0 && ModConfig.isNightfallVfxEnabled()
                && ModConfig.getNightfallVfxLevelIndex() <= 1) {
            light = 0x00F000F0;
        }

        // Clean AAA FPS placement: framed clearly in foreground right, well ABOVE bottom-right HUD!
        float ads = MathHelper.lerp(pt, NightfallClientState.prevAdsProgress, NightfallClientState.adsProgress);
        float baseX = MathHelper.lerp(ads, 0.24F, 0.0F);
        float baseY = MathHelper.lerp(ads, -0.09F, -0.10F);
        float baseZ = MathHelper.lerp(ads, -0.58F, -0.44F);
        float baseScale = (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.PISTOL) ? 0.72F
                : (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.SMG_TOP ? 0.62F
                : (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.SNIPER_BOLT ? 0.46F : 0.56F));

        ms.pushPose();
        float time = player.tickCount + pt;
        float tremor = com.theunseen.client.FieldDisplay.fear / 100F;
        float sprint = player.isSprinting() ? 1F - ads : 0F;
        float draw = com.theunseen.client.FieldDisplay.draw(main.getItem(), time);
        ms.translate(0, -draw * .24F - sprint * (.045F + .017F * Math.cos(time * 1.4)), 0);
        ms.mulPose(Vector3f.ZP.rotationDegrees(16 * draw + sprint * (10 + 3 * MathHelper.sin(time * .7F)) + tremor * MathHelper.sin(time * 1.9F)));
        if ("nf416_spectre".equals(spec.id)) {
            float cycle = (player.tickCount+pt)*0.13F;
            float lift = MathHelper.sin(cycle)*(1.0F-ads);
            ms.translate(0, lift*0.005, 0);
            ms.mulPose(Vector3f.ZP.rotationDegrees(lift*0.7F));
        }
        ms.translate(baseX + pose.rootX * 0.25F, baseY + pose.rootY * 0.35F, baseZ + pose.rootZ * 0.45F);
        ms.mulPose(Vector3f.YP.rotationDegrees(pose.rootRy + MathHelper.lerp(ads, 4.0F, 0.0F)));
        ms.mulPose(Vector3f.XP.rotationDegrees(pose.rootRx));
        ms.mulPose(Vector3f.ZP.rotationDegrees(pose.rootRz));
        ms.scale(baseScale, baseScale, baseScale);

        // 1. Articulated 3D weapon model + attachments + emissive layer
        model.render(ms, buf, light, OverlayTexture.NO_OVERLAY, main);

        // 2. Render BOTH sleek player skin arms anchored to grip & forend!
        boolean slim = "slim".equals(player.getModelName());
        ResourceLocation skin = player.getSkinTextureLocation();
        IVertexBuilder armVb = buf.getBuffer(RenderType.entitySolid(skin));

        // Right arm (pistol grip -> lower-right shoulder)
        ms.pushPose();
        ms.translate((model.rHandX + pose.rHandDx) * 0.0625F + 0.03F,
                (model.rHandY + pose.rHandDy) * 0.0625F - 0.02F,
                (model.rHandZ + pose.rHandDz) * 0.0625F);
        ms.mulPose(Vector3f.YP.rotationDegrees(-18.0F));
        ms.mulPose(Vector3f.XP.rotationDegrees(-14.0F));
        ms.scale(0.68F, 0.68F, 0.68F);
        (slim ? RIGHT_ARM_SLIM : RIGHT_ARM_WIDE).render(ms, armVb, light, OverlayTexture.NO_OVERLAY);
        ms.popPose();

        // Left arm (support hand on handguard/mag -> lower-left shoulder)
        ms.pushPose();
        ms.translate((model.lHandX + pose.lHandDx) * 0.0625F - 0.03F,
                (model.lHandY + pose.lHandDy) * 0.0625F - 0.02F,
                (model.lHandZ + pose.lHandDz) * 0.0625F);
        ms.mulPose(Vector3f.YP.rotationDegrees(32.0F));
        ms.mulPose(Vector3f.XP.rotationDegrees(-10.0F));
        ms.scale(0.68F, 0.68F, 0.68F);
        (slim ? LEFT_ARM_SLIM : LEFT_ARM_WIDE).render(ms, armVb, light, OverlayTexture.NO_OVERLAY);
        ms.popPose();

        // 3. Weapon-colored 3D crossed muzzle flash at exact muzzle anchor
        boolean suppressed = NightfallWeaponItem.getAttachment(main, NightfallAttachment.Slot.BARREL) == NightfallAttachment.SUPPRESSOR;
        if (NightfallClientState.muzzleFlashTicks > 0 && !suppressed
                && ModConfig.isNightfallVfxEnabled() && ModConfig.getNightfallVfxLevelIndex() <= 1) {
            float scaleMult = (ModConfig.getNightfallVfxLevelIndex() == 1) ? 0.65F : 1.0F;
            renderMuzzleFlash(ms, model.muzzleX * 0.0625F, model.muzzleY * 0.0625F, model.muzzleZ * 0.0625F,
                    spec.flashColorRgb, spec.flashScale * scaleMult);
        }

        ms.popPose();
    }

    private static void renderMuzzleFlash(MatrixStack ms, float mx, float my, float mz, int rgb, float size) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        ms.pushPose();
        ms.translate(mx, my, mz);
        ms.mulPose(Vector3f.ZP.rotationDegrees((System.currentTimeMillis() % 360L)));
        float s = 0.16F * size;
        float len = 0.28F * size;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableLighting();
        RenderSystem.disableCull();

        Matrix4f m = ms.last().pose();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        if (buf.building()) {
            buf.end();
            buf.discard();
        }
        try {
            buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
            buf.vertex(m, -s, -s, 0.0F).color(r, g, b, 225).endVertex();
            buf.vertex(m, s, -s, 0.0F).color(r, g, b, 225).endVertex();
            buf.vertex(m, s, s, 0.0F).color(255, 255, 240, 240).endVertex();
            buf.vertex(m, -s, s, 0.0F).color(r, g, b, 225).endVertex();
            buf.vertex(m, 0.0F, -s * 0.5F, 0.0F).color(255, 255, 245, 235).endVertex();
            buf.vertex(m, 0.0F, s * 0.5F, 0.0F).color(255, 255, 245, 235).endVertex();
            buf.vertex(m, 0.0F, s * 0.15F, -len).color(r, g, b, 40).endVertex();
            buf.vertex(m, 0.0F, -s * 0.15F, -len).color(r, g, b, 40).endVertex();
            buf.vertex(m, -s * 0.5F, 0.0F, 0.0F).color(255, 255, 245, 235).endVertex();
            buf.vertex(m, s * 0.5F, 0.0F, 0.0F).color(255, 255, 245, 235).endVertex();
            buf.vertex(m, s * 0.15F, 0.0F, -len).color(r, g, b, 40).endVertex();
            buf.vertex(m, -s * 0.15F, 0.0F, -len).color(r, g, b, 40).endVertex();
            tess.end();
        } finally {
            if (buf.building()) {
                buf.end();
                buf.discard();
            }
        }

        RenderSystem.enableCull();
        RenderSystem.enableLighting();
        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
        ms.popPose();
    }
}
