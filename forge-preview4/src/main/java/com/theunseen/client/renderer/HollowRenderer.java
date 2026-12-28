package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.HollowModel;
import com.theunseen.entity.HollowEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HollowRenderer extends MobRenderer<HollowEntity, HollowModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/hollow.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/hollow_eyes.png");

    public HollowRenderer(EntityRendererManager mgr) {
        super(mgr, new HollowModel(), 0.55F);
        this.addLayer(new AdvancedEyesLayer<HollowEntity, HollowModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(HollowEntity entity) {
        return TEX;
    }
}
