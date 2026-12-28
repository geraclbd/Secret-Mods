package com.theunseen.mixin.client;

import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Compile-time verified Mixin accessor replacing brittle SRG reflection on ShaderGroup.passes.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(ShaderGroup.class)
public interface ShaderGroupAccessor {

    @Accessor("passes")
    List<Shader> theunseen$getPasses();
}
