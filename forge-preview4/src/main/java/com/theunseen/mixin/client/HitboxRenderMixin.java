package com.theunseen.mixin.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.client.ClientHorrorEvents;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRendererManager.class)
public class HitboxRenderMixin {

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private void theunseen$hideHorrorHitbox(MatrixStack matrixStack,
                                            IVertexBuilder buffer,
                                            Entity entity,
                                            float partialTicks,
                                            CallbackInfo ci) {
        if (ClientHorrorEvents.shouldSuppressEntityHitbox(entity)) {
            ci.cancel();
        }
    }
}
