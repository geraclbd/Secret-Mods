package com.theunseen.nightfall.grenade;

import com.theunseen.config.ModConfig;
import com.theunseen.entity.ErrorEntity;
import com.theunseen.entity.NothingEntity;
import com.theunseen.entity.ThousandEyesEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ThrowableEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.List;

/**
 * Thrown Nightfall grenade entity with safe default non-destructive explosions.
 */
public class NightfallGrenadeEntity extends ThrowableEntity {

    private static final DataParameter<Integer> DATA_TYPE =
            EntityDataManager.defineId(NightfallGrenadeEntity.class, DataSerializers.INT);

    private int fuse = 40;

    public NightfallGrenadeEntity(EntityType<? extends ThrowableEntity> entityType, World world) {
        super(entityType, world);
    }

    public NightfallGrenadeEntity(World world, LivingEntity thrower, NightfallGrenadeType type) {
        super(ModEntities.NIGHTFALL_GRENADE.get(), thrower, world);
        this.entityData.set(DATA_TYPE, type.ordinal());
        this.fuse = type.fuseTicks;
    }

    public NightfallGrenadeType getGrenadeType() {
        return NightfallGrenadeType.fromOrdinal(this.entityData.get(DATA_TYPE));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_TYPE, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            this.level.addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, 0.02D, 0.0D);
            return;
        }
        this.fuse--;
        if (this.fuse <= 0) {
            detonate();
            this.remove();
        }
    }

    @Override
    protected void onHit(RayTraceResult result) {
        // Bounce gently off surfaces instead of exploding instantaneously on feet
        Vector3d dm = this.getDeltaMovement();
        this.setDeltaMovement(dm.x * 0.42D, Math.abs(dm.y) * 0.35D, dm.z * 0.42D);
    }

    private void detonate() {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld sw = (ServerWorld) this.level;
        NightfallGrenadeType t = getGrenadeType();
        AxisAlignedBB box = new AxisAlignedBB(this.blockPosition()).inflate(t.radius);
        List<LivingEntity> targets = sw.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);

        switch (t) {
            case FRAG: {
                Explosion.Mode mode = ModConfig.isGrenadeBlockDamageEnabled() ? Explosion.Mode.BREAK : Explosion.Mode.NONE;
                sw.explode(this, this.getX(), this.getY(), this.getZ(), 2.6F, mode);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_FRAG.get(), SoundCategory.PLAYERS, 2.2F, 1.0F);
                break;
            }
            case FLASHBANG:
                sw.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 0.5D, this.getZ(), 3, 0.2D, 0.2D, 0.2D, 0.0D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_FLASH.get(), SoundCategory.PLAYERS, 2.2F, 1.1F);
                for (LivingEntity e : targets) {
                    e.addEffect(new EffectInstance(Effects.BLINDNESS, 90, 0, false, true));
                    e.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 2, false, true));
                }
                break;
            case SMOKE:
                sw.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.8D, this.getZ(), 56, 2.5D, 1.4D, 2.5D, 0.01D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_FLASH.get(), SoundCategory.PLAYERS, 1.2F, 0.6F);
                for (LivingEntity e : targets) {
                    e.addEffect(new EffectInstance(Effects.BLINDNESS, 60, 0, false, false));
                }
                break;
            case UV:
                sw.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.6D, this.getZ(), 36, 2.4D, 1.2D, 2.4D, 0.05D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_FLASH.get(), SoundCategory.PLAYERS, 1.8F, 1.35F);
                for (LivingEntity e : targets) {
                    if (e instanceof UnseenEntity || e instanceof ThousandEyesEntity) {
                        e.hurt(DamageSource.MAGIC, 14.0F);
                        e.addEffect(new EffectInstance(Effects.GLOWING, 120, 0, false, false));
                        e.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 2, false, true));
                    }
                }
                break;
            case EMP:
                sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.6D, this.getZ(), 36, 2.4D, 1.2D, 2.4D, 0.08D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_EMP.get(), SoundCategory.PLAYERS, 2.0F, 1.0F);
                for (LivingEntity e : targets) {
                    e.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 90, 2, false, true));
                    if (e instanceof ErrorEntity) {
                        e.hurt(DamageSource.MAGIC, 18.0F);
                    }
                }
                break;
            case STASIS:
                sw.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.6D, this.getZ(), 34, 2.4D, 1.2D, 2.4D, 0.02D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_EMP.get(), SoundCategory.PLAYERS, 1.6F, 0.65F);
                for (LivingEntity e : targets) {
                    e.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 120, 5, false, true));
                }
                break;
            case VOID:
                sw.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.8D, this.getZ(), 48, 2.5D, 1.4D, 2.5D, 0.15D);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.GRENADE_EMP.get(), SoundCategory.PLAYERS, 2.2F, 0.50F);
                for (LivingEntity e : targets) {
                    Vector3d pull = this.position().subtract(e.position()).normalize().scale(0.65D);
                    e.setDeltaMovement(pull.x, 0.25D, pull.z);
                    e.hurt(DamageSource.MAGIC, (e instanceof NothingEntity) ? 26.0F : 12.0F);
                }
                break;
            default:
                break;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", this.fuse);
        tag.putInt("Type", this.entityData.get(DATA_TYPE));
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.fuse = Math.max(1, tag.getInt("Fuse"));
        this.entityData.set(DATA_TYPE, Math.max(0, Math.min(6, tag.getInt("Type"))));
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
