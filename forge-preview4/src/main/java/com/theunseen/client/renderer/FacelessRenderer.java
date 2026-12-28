package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.FacelessModel;
import com.theunseen.entity.FacelessEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FacelessRenderer extends MobRenderer<FacelessEntity, FacelessModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/faceless.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/faceless_eyes.png");

    public FacelessRenderer(EntityRendererManager mgr) {
        super(mgr, new FacelessModel(), 0.55F);
        this.addLayer(new AdvancedEyesLayer<FacelessEntity, FacelessModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(FacelessEntity entity) {
        return TEX;
    }
}
