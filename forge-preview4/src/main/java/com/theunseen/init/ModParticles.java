package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModParticles {

    private ModParticles() {
    }

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, TheUnseenMod.MOD_ID);

    public static final RegistryObject<BasicParticleType> SHADOW_SMOKE =
            PARTICLE_TYPES.register("shadow_smoke", () -> new BasicParticleType(true));

    public static final RegistryObject<BasicParticleType> BLOOD_MIST =
            PARTICLE_TYPES.register("blood_mist", () -> new BasicParticleType(false));
}
