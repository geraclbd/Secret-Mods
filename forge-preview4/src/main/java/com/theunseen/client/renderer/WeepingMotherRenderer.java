package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.WeepingMotherModel;
import com.theunseen.entity.WeepingMotherEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WeepingMotherRenderer extends MobRenderer<WeepingMotherEntity, WeepingMotherModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/weeping_mother.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/weeping_mother_eyes.png");

    public WeepingMotherRenderer(EntityRendererManager mgr) {
        super(mgr, new WeepingMotherModel(), 0.5F);
        this.addLayer(new AdvancedEyesLayer<WeepingMotherEntity, WeepingMotherModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(WeepingMotherEntity entity) {
        return TEX;
    }
}
