package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.ThousandEyesModel;
import com.theunseen.entity.ThousandEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ThousandEyesRenderer extends MobRenderer<ThousandEyesEntity, ThousandEyesModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/thousand_eyes.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/thousand_eyes_eyes.png");

    public ThousandEyesRenderer(EntityRendererManager mgr) {
        super(mgr, new ThousandEyesModel(), 0.6F);
        this.addLayer(new AdvancedEyesLayer<ThousandEyesEntity, ThousandEyesModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(ThousandEyesEntity entity) {
        return TEX;
    }
}
