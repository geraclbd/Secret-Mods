package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.SmilingOneModel;
import com.theunseen.entity.SmilingOneEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SmilingOneRenderer extends MobRenderer<SmilingOneEntity, SmilingOneModel> {

    private static final ResourceLocation TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/smiling_one.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/smiling_one_eyes.png");

    public SmilingOneRenderer(EntityRendererManager mgr) {
        super(mgr, new SmilingOneModel(), 0.5F);
        this.addLayer(new AdvancedEyesLayer<SmilingOneEntity, SmilingOneModel>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(SmilingOneEntity entity) {
        return TEX;
    }
}
