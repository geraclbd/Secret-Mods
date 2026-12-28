package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.SleeplessModel;
import com.theunseen.entity.SleeplessEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SleeplessRenderer extends MobRenderer<SleeplessEntity, SleeplessModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/sleepless.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/sleepless_eyes.png");

    public SleeplessRenderer(EntityRendererManager mgr) {
        super(mgr, new SleeplessModel(), 0.45F);
        this.addLayer(new AdvancedEyesLayer<SleeplessEntity, SleeplessModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(SleeplessEntity entity) {
        return TEX;
    }
}
