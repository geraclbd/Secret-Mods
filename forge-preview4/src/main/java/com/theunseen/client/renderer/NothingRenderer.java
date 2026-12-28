package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.NothingModel;
import com.theunseen.entity.NothingEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NothingRenderer extends MobRenderer<NothingEntity, NothingModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/the_nothing.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/the_nothing_eyes.png");

    public NothingRenderer(EntityRendererManager mgr) {
        super(mgr, new NothingModel(), 0.85F);
        this.addLayer(new AdvancedEyesLayer<NothingEntity, NothingModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(NothingEntity entity) {
        return TEX;
    }
}
