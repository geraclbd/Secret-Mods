package com.theunseen.client.nightfall.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Base articulated 3D weapon model built from pure vanilla ModelRenderer groups.
 * Every weapon has independent moving parts (bolt/slide, magazine, trigger, feed cover, energy core)
 * plus 8 toggleable 3D attachment modules and an emissive full-bright glow layer.
 */
@OnlyIn(Dist.CLIENT)
public class AbstractNightfallWeaponModel {

    public enum AnimArchetype {
        PISTOL,
        SHOTGUN,
        ASSAULT_AK,
        ASSAULT_M4,
        SMG_TOP,
        SNIPER_BOLT,
        LMG_BELT,
        ENERGY_PULSE,
        VOID_RIFLE
    }

    public final String id;
    public final int texWidth;
    public final int texHeight;
    public final ResourceLocation baseTexture;
    public final ResourceLocation emissiveTexture;
    public final AnimArchetype archetype;

    // Anchor coordinates in voxel units (1/16 block), +Y up, -Z forward (muzzle), +X right
    public final float muzzleX, muzzleY, muzzleZ;
    public final float ejectX, ejectY, ejectZ;
    public final float adsX, adsY, adsZ;
    public final float rHandX, rHandY, rHandZ;
    public final float lHandX, lHandY, lHandZ;
    public final float guiScale, guiOffX, guiOffY;
    public final float tpScale, tpOffY, tpOffZ;
    public final float fpScale, fpOffX, fpOffY, fpOffZ;

    // Articulated parts (all optional/safe if unused)
    public final ModelRenderer root;
    public final ModelRenderer bodyGroup;
    public final ModelRenderer boltOrSlide;
    public final ModelRenderer magazine;
    public final ModelRenderer trigger;
    public final ModelRenderer feedCover;
    public final ModelRenderer energyCore;

    // 8 toggleable 3D attachment groups
    public final ModelRenderer opticScope;
    public final ModelRenderer opticReflex;
    public final ModelRenderer barrelSuppressor;
    public final ModelRenderer barrelFlashlight;
    public final ModelRenderer barrelLaser;
    public final ModelRenderer extMag;
    public final ModelRenderer coreEnergy;
    public final ModelRenderer coreAntiP;

    public AbstractNightfallWeaponModel(
            String id, int texWidth, int texHeight,
            ResourceLocation baseTexture, ResourceLocation emissiveTexture,
            AnimArchetype archetype,
            float muzzleX, float muzzleY, float muzzleZ,
            float ejectX, float ejectY, float ejectZ,
            float adsX, float adsY, float adsZ,
            float rHandX, float rHandY, float rHandZ,
            float lHandX, float lHandY, float lHandZ,
            float guiScale, float guiOffX, float guiOffY,
            float tpScale, float tpOffY, float tpOffZ,
            float fpScale, float fpOffX, float fpOffY, float fpOffZ) {
        this.id = id;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
        this.baseTexture = baseTexture;
        this.emissiveTexture = emissiveTexture;
        this.archetype = archetype;
        this.muzzleX = muzzleX;
        this.muzzleY = muzzleY;
        this.muzzleZ = muzzleZ;
        this.ejectX = ejectX;
        this.ejectY = ejectY;
        this.ejectZ = ejectZ;
        this.adsX = adsX;
        this.adsY = adsY;
        this.adsZ = adsZ;
        this.rHandX = rHandX;
        this.rHandY = rHandY;
        this.rHandZ = rHandZ;
        this.lHandX = lHandX;
        this.lHandY = lHandY;
        this.lHandZ = lHandZ;
        this.guiScale = guiScale;
        this.guiOffX = guiOffX;
        this.guiOffY = guiOffY;
        this.tpScale = tpScale;
        this.tpOffY = tpOffY;
        this.tpOffZ = tpOffZ;
        this.fpScale = fpScale;
        this.fpOffX = fpOffX;
        this.fpOffY = fpOffY;
        this.fpOffZ = fpOffZ;

        this.root = part();
        this.bodyGroup = part();
        this.boltOrSlide = part();
        this.magazine = part();
        this.trigger = part();
        this.feedCover = part();
        this.energyCore = part();

        this.opticScope = part();
        this.opticReflex = part();
        this.barrelSuppressor = part();
        this.barrelFlashlight = part();
        this.barrelLaser = part();
        this.extMag = part();
        this.coreEnergy = part();
        this.coreAntiP = part();

        this.root.addChild(this.bodyGroup);
        this.root.addChild(this.boltOrSlide);
        this.root.addChild(this.magazine);
        this.root.addChild(this.trigger);
        this.root.addChild(this.feedCover);
        this.root.addChild(this.energyCore);
        this.root.addChild(this.opticScope);
        this.root.addChild(this.opticReflex);
        this.root.addChild(this.barrelSuppressor);
        this.root.addChild(this.barrelFlashlight);
        this.root.addChild(this.barrelLaser);
        this.root.addChild(this.extMag);
        this.root.addChild(this.coreEnergy);
        this.root.addChild(this.coreAntiP);
    }

    private ModelRenderer part() {
        ModelRenderer r = new ModelRenderer(this.texWidth, this.texHeight, 0, 0);
        r.setPos(0.0F, 0.0F, 0.0F);
        return r;
    }

    public static void addBox(ModelRenderer part, int u, int v,
                              float x, float y, float z,
                              float w, float h, float d) {
        part.texOffs(u, v).addBox(x, y, z, w, h, d, 0.0F, false);
    }

    public void resetDynamicPose() {
        resetPart(this.boltOrSlide);
        resetPart(this.magazine);
        resetPart(this.trigger);
        resetPart(this.feedCover);
        resetPart(this.energyCore);
    }

    private static void resetPart(ModelRenderer r) {
        r.x = 0.0F;
        r.y = 0.0F;
        r.z = 0.0F;
        r.xRot = 0.0F;
        r.yRot = 0.0F;
        r.zRot = 0.0F;
    }

    public void updateAttachments(ItemStack stack) {
        NightfallAttachment optic = NightfallWeaponItem.getAttachment(stack, NightfallAttachment.Slot.OPTIC);
        NightfallAttachment barrel = NightfallWeaponItem.getAttachment(stack, NightfallAttachment.Slot.BARREL);
        NightfallAttachment mag = NightfallWeaponItem.getAttachment(stack, NightfallAttachment.Slot.MAGAZINE);
        NightfallAttachment core = NightfallWeaponItem.getAttachment(stack, NightfallAttachment.Slot.CORE);

        this.opticScope.visible = (optic == NightfallAttachment.SCOPE);
        this.opticReflex.visible = (optic == NightfallAttachment.REFLEX);
        this.barrelSuppressor.visible = (barrel == NightfallAttachment.SUPPRESSOR);
        this.barrelFlashlight.visible = (barrel == NightfallAttachment.FLASHLIGHT);
        this.barrelLaser.visible = (barrel == NightfallAttachment.LASER);
        this.extMag.visible = (mag == NightfallAttachment.EXTENDED_MAG);
        this.coreEnergy.visible = (core == NightfallAttachment.ENERGY_MODULE);
        this.coreAntiP.visible = (core == NightfallAttachment.ANTI_PARANORMAL_AMP);
    }

    public void render(MatrixStack ms, IRenderTypeBuffer buf, int packedLight, int packedOverlay, ItemStack stack) {
        updateAttachments(stack);
        ms.pushPose();
        // Note: ModelRenderer.compile() in MC 1.16.5 already converts voxel units to blocks (x 0.0625F).

        IVertexBuilder baseVb = buf.getBuffer(RenderType.entityCutoutNoCull(this.baseTexture));
        this.root.render(ms, baseVb, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        // Full-bright emissive sights, optics & plasma/void core accents
        IVertexBuilder eyeVb = buf.getBuffer(RenderType.eyes(this.emissiveTexture));
        this.root.render(ms, eyeVb, 0x00F000F0, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        ms.popPose();
    }
}
