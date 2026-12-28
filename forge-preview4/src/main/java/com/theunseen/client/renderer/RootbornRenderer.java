package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.RootbornModel;
import com.theunseen.entity.RootbornEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RootbornRenderer extends MobRenderer<RootbornEntity, RootbornModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/rootborn.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/rootborn_eyes.png");

    public RootbornRenderer(EntityRendererManager mgr) {
        super(mgr, new RootbornModel(), 0.65F);
        this.addLayer(new AdvancedEyesLayer<RootbornEntity, RootbornModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(RootbornEntity entity) {
        return TEX;
    }
}
