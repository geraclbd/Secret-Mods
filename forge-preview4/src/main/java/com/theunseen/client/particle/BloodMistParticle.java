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
public class BloodMistParticle extends SpriteTexturedParticle {

    private static final float MAX_ALPHA = 0.52F;

    private final IAnimatedSprite sprites;
    private final double wavePhase;

    protected BloodMistParticle(
            ClientWorld world,
            double x, double y, double z,
            double vx, double vy, double vz,
            IAnimatedSprite sprites
    ) {
        super(world, x, y, z, vx, vy, vz);
        this.sprites = sprites;
        this.wavePhase = this.random.nextDouble() * Math.PI * 2.0D;

        this.rCol = 0.58F + this.random.nextFloat() * 0.20F;
        this.gCol = 0.03F + this.random.nextFloat() * 0.05F;
        this.bCol = 0.06F + this.random.nextFloat() * 0.06F;
        this.alpha = 0.0F;

        this.quadSize = 0.34F + this.random.nextFloat() * 0.24F;
        this.lifetime = 55 + this.random.nextInt(35);
        this.hasPhysics = false;
        this.gravity = 0.0F;

        this.xd = vx * 0.25D + (this.random.nextDouble() - 0.5D) * 0.015D;
        this.yd = vy * 0.15D + (this.random.nextDouble() - 0.3D) * 0.008D;
        this.zd = vz * 0.25D + (this.random.nextDouble() - 0.5D) * 0.015D;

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

        double phase = this.wavePhase + this.age * 0.08D;
        this.xd += Math.sin(phase) * 0.0012D;
        this.zd += Math.cos(phase * 0.85D) * 0.0012D;
        this.yd += 0.0005D;

        this.xd *= 0.97D;
        this.yd = MathHelper.clamp(this.yd * 0.98D, -0.02D, 0.025D);
        this.zd *= 0.97D;

        this.move(this.xd, this.yd, this.zd);

        int remaining = this.lifetime - this.age;
        if (this.age <= 10) {
            this.alpha = MAX_ALPHA * (this.age / 10.0F);
        } else if (remaining <= 20) {
            this.alpha = MAX_ALPHA * Math.max(0.0F, remaining / 20.0F);
        } else {
            this.alpha = MAX_ALPHA;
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
            return new BloodMistParticle(world, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}
