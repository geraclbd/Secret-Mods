package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.ErrorModel;
import com.theunseen.entity.ErrorEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ErrorRenderer extends MobRenderer<ErrorEntity, ErrorModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/error_entity.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/error_entity_eyes.png");

    public ErrorRenderer(EntityRendererManager mgr) {
        super(mgr, new ErrorModel(), 0.5F);
        this.addLayer(new AdvancedEyesLayer<ErrorEntity, ErrorModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(ErrorEntity entity) {
        return TEX;
    }
}
