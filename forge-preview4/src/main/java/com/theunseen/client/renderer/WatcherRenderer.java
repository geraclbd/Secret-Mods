package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.WatcherModel;
import com.theunseen.entity.WatcherEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WatcherRenderer extends MobRenderer<WatcherEntity, WatcherModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/watcher.png");

    public WatcherRenderer(EntityRendererManager renderManager) {
        super(renderManager, new WatcherModel(), 0.30F);
        this.addLayer(new WatcherEyesLayer(this));
    }

    @Override
    protected float getFlipDegrees(WatcherEntity entity) {
        return 0.0F;
    }

    @Override
    protected boolean shouldShowName(WatcherEntity entity) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(WatcherEntity entity) {
        return TEXTURE;
    }
}
