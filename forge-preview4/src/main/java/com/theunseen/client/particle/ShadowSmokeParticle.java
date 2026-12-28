package com.theunseen.client.particle;

import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShadowSmokeParticle extends SpriteTexturedParticle {

    private final IAnimatedSprite sprites;
    private final double driftPhase;

    protected ShadowSmokeParticle(
            ClientWorld world,
            double x, double y, double z,
            double vx, double vy, double vz,
            IAnimatedSprite sprites
    ) {
        super(world, x, y, z, vx, vy, vz);
        this.sprites = sprites;
        this.driftPhase = this.random.nextDouble() * Math.PI * 2.0D;

        float shade = this.random.nextFloat();
        this.rCol = 0.04F + shade * 0.05F;
        this.gCol = 0.03F + shade * 0.04F;
        this.bCol = 0.06F + shade * 0.05F;
        this.alpha = 0.92F;

        this.quadSize = 0.28F + this.random.nextFloat() * 0.18F;
        this.lifetime = 26 + this.random.nextInt(18);
        this.hasPhysics = false;
        this.gravity = 0.0F;

        this.xd = vx * 0.35D + (this.random.nextDouble() - 0.5D) * 0.02D;
        this.yd = Math.max(0.015D, vy * 0.35D + this.random.nextDouble() * 0.025D);
        this.zd = vz * 0.35D + (this.random.nextDouble() - 0.5D) * 0.02D;

        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        double swirl = this.driftPhase + this.age * 0.18D;
        this.xd += Math.cos(swirl) * 0.0028D;
        this.yd += 0.004D;
        this.zd += Math.sin(swirl) * 0.0028D;

        this.xd *= 0.95D;
        this.yd = Math.min(this.yd, 0.09D);
        this.zd *= 0.95D;

        this.move(this.xd, this.yd, this.zd);
        this.quadSize *= 1.015F;

        float lifeFrac = (float) this.age / (float) Math.max(1, this.lifetime);
        if (lifeFrac > 0.5F) {
            float fade = 1.0F - ((lifeFrac - 0.5F) * 2.0F);
            this.alpha = MathHelper.clamp(0.92F * fade, 0.0F, 0.92F);
        }

        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Factory implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprites;

        public Factory(IAnimatedSprite sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                BasicParticleType type,
                ClientWorld world,
                double x, double y, double z,
                double vx, double vy, double vz
        ) {
            return new ShadowSmokeParticle(world, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}
