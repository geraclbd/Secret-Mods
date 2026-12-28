package com.theunseen.nightfall.weapon;

import com.theunseen.config.ModConfig;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.nightfall.combat.CreatureWeaknessEngine;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ThrowableEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Server-authoritative Nightfall ballistic/energy projectile.
 * Global active count capped by ModConfig.getMaxActiveNightfallProjectiles().
 */
public class NightfallProjectileEntity extends ThrowableEntity {

    public static final AtomicInteger ACTIVE_COUNT = new AtomicInteger(0);

    private static final DataParameter<Integer> DATA_AMMO_ORD =
            EntityDataManager.defineId(NightfallProjectileEntity.class, DataSerializers.INT);

    private float damage = 6.0F;
    private NightfallAmmoType ammoType = NightfallAmmoType.STANDARD;
    private NightfallWeaponSpec weaponSpec = NightfallWeaponSpec.NF9_GUARDIAN;
    private boolean counted = false;

    public NightfallProjectileEntity(EntityType<? extends ThrowableEntity> type, World world) {
        super(type, world);
    }

    public NightfallProjectileEntity(World world, LivingEntity owner, float serverDamage,
                                     NightfallAmmoType ammo, NightfallWeaponSpec weapon) {
        super(ModEntities.NIGHTFALL_PROJECTILE.get(), owner, world);
        this.damage = Float.isFinite(serverDamage) ? Math.max(0.5F, Math.min(80.0F, serverDamage)) : 6.0F;
        this.ammoType = (ammo != null) ? ammo : NightfallAmmoType.STANDARD;
        this.weaponSpec = (weapon != null) ? weapon : NightfallWeaponSpec.NF9_GUARDIAN;
        this.entityData.set(DATA_AMMO_ORD, this.ammoType.ordinal());
        this.setPos(owner.getX(), owner.getEyeY() - 0.12D, owner.getZ());
    }

    @Override
    protected float getGravity() {
        return 0.008F;
    }

    public NightfallAmmoType getAmmoType() {
        return NightfallAmmoType.fromOrdinal(this.entityData.get(DATA_AMMO_ORD));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_AMMO_ORD, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 55) {
            this.remove();
            return;
        }
        if (this.level.isClientSide && ModConfig.isNightfallVfxEnabled() && this.tickCount % 2 == 0) {
            NightfallAmmoType at = getAmmoType();
            this.level.addParticle(
                    (at == NightfallAmmoType.VOID_ENERGY || at == NightfallAmmoType.ANTI_PARANORMAL)
                            ? ParticleTypes.PORTAL : ParticleTypes.CRIT,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D
            );
        }
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult result) {
        super.onHitEntity(result);
        if (this.level.isClientSide) {
            return;
        }
        Entity hitEntity = result.getEntity();
        Entity owner = this.getOwner();
        if (hitEntity instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) hitEntity;
            ServerPlayerEntity shooter = (owner instanceof ServerPlayerEntity) ? (ServerPlayerEntity) owner : null;
            float adjusted = CreatureWeaknessEngine.computeAdjustedDamage(target, this.ammoType, this.weaponSpec, this.damage, shooter);
            if (adjusted > 0.0F) {
                DamageSource src = new IndirectEntityDamageSource("theunseen.nightfall_shot", this, owner).setProjectile();
                if (this.ammoType == NightfallAmmoType.ARMOR_PIERCING || this.ammoType == NightfallAmmoType.VOID_ENERGY) {
                    src = src.bypassArmor();
                }
                target.hurt(src, adjusted);
                target.invulnerableTime = 0; // Allow rapid SMG/LMG fire hits fairly
                // Directional impact flinch
                Vector3d dm = this.getDeltaMovement();
                double hLen = Math.sqrt(dm.x * dm.x + dm.z * dm.z);
                if (hLen > 0.01D) {
                    target.knockback(0.22F, -dm.x / hLen, -dm.z / hLen);
                }
                if (this.level instanceof ServerWorld) {
                    ServerWorld sw = (ServerWorld) this.level;
                    boolean weakHit = adjusted > (this.damage * 1.18F);
                    sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                            ModSounds.GUN_IMPACT_FLESH.get(), SoundCategory.PLAYERS,
                            0.85F, (weakHit ? 1.22F : 0.96F) + sw.random.nextFloat() * 0.12F);
                    if (ModConfig.isNightfallVfxEnabled() && ModConfig.getNightfallVfxLevelIndex() <= 1) {
                        sw.sendParticles(
                                (this.ammoType == NightfallAmmoType.VOID_ENERGY || this.ammoType == NightfallAmmoType.ANTI_PARANORMAL)
                                        ? ParticleTypes.PORTAL : (weakHit ? ParticleTypes.CRIT : ParticleTypes.DAMAGE_INDICATOR),
                                this.getX(), this.getY(), this.getZ(),
                                ModConfig.getNightfallVfxLevelIndex() == 0 ? 6 : 3,
                                0.15D, 0.15D, 0.15D, 0.08D
                        );
                    }
                    if (shooter != null) {
                        ModNetworking.sendToPlayer(shooter, new NightfallEffectCuePacket(
                                weakHit ? NightfallEffectCuePacket.ANIM_HITMARKER_WEAK : NightfallEffectCuePacket.ANIM_HITMARKER,
                                0.0F, 6));
                    }
                }
            }
        }
        this.remove();
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult result) {
        super.onHitBlock(result);
        if (!this.level.isClientSide && this.level instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld) this.level;
            BlockState st = sw.getBlockState(result.getBlockPos());
            sw.playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z,
                    ModSounds.GUN_IMPACT_STONE.get(), SoundCategory.BLOCKS, 0.65F, 0.90F + sw.random.nextFloat() * 0.22F);
            if (ModConfig.isNightfallVfxEnabled() && ModConfig.getNightfallVfxLevelIndex() <= 1) {
                int cnt = (ModConfig.getNightfallVfxLevelIndex() == 0) ? 5 : 2;
                sw.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, st),
                        result.getLocation().x, result.getLocation().y, result.getLocation().z,
                        cnt, 0.08D, 0.08D, 0.08D, 0.12D);
                sw.sendParticles(ParticleTypes.SMOKE,
                        result.getLocation().x, result.getLocation().y, result.getLocation().z,
                        2, 0.05D, 0.05D, 0.05D, 0.02D);
            }
        }
    }

    @Override
    protected void onHit(RayTraceResult result) {
        super.onHit(result);
        if (!this.level.isClientSide) {
            this.remove();
        }
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.level.isClientSide && !this.counted) {
            ACTIVE_COUNT.incrementAndGet();
            this.counted = true;
        }
    }

    @Override
    public void onRemovedFromWorld() {
        if (this.counted && !this.level.isClientSide) {
            this.counted = false;
            ACTIVE_COUNT.updateAndGet(v -> Math.max(0, v - 1));
        }
        super.onRemovedFromWorld();
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Dmg", this.damage);
        tag.putString("Ammo", this.ammoType.id);
        tag.putString("Wpn", this.weaponSpec.id);
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.damage = Math.max(0.5F, Math.min(80.0F, tag.getFloat("Dmg")));
        this.ammoType = NightfallAmmoType.fromId(tag.getString("Ammo"));
        this.weaponSpec = NightfallWeaponSpec.fromId(tag.getString("Wpn"));
        this.entityData.set(DATA_AMMO_ORD, this.ammoType.ordinal());
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
