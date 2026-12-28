package com.theunseen.client.renderer;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.model.OtherYouModel;
import com.theunseen.entity.OtherYouEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.UUID;

/**
 * Dynamically resolves the target player's cached skin texture with safe DefaultPlayerSkin fallback.
 * Never downloads external URLs or accesses local user files.
 */
@OnlyIn(Dist.CLIENT)
public class OtherYouRenderer extends MobRenderer<OtherYouEntity, OtherYouModel> {

    private static final ResourceLocation FALLBACK_TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/entity/other_you.png");

    public OtherYouRenderer(EntityRendererManager mgr) {
        super(mgr, new OtherYouModel(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(OtherYouEntity entity) {
        UUID uuid = entity.getMimicUuid();
        if (uuid != null) {
            Minecraft mc = Minecraft.getInstance();
            ClientPlayNetHandler conn = (mc != null) ? mc.getConnection() : null;
            if (conn != null) {
                NetworkPlayerInfo info = conn.getPlayerInfo(uuid);
                if (info != null) {
                    return info.getSkinLocation();
                }
            }
            return DefaultPlayerSkin.getDefaultSkin(uuid);
        }
        return FALLBACK_TEX;
    }
}
