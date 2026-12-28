package com.theunseen.entity;

import com.theunseen.config.ModConfig;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * The Watcher — towering psychological horror entity that peers through glass windows,
 * lurks behind trees and on distant horizons, drains Sanity under direct eye contact,
 * and vanishes silently in shadow smoke when approached or stared at too long.
 */
public class WatcherEntity extends MonsterEntity {

    public static final int STATE_WINDOW_PEEK = 0;
    public static final int STATE_HORIZON_SILHOUETTE = 1;
    public static final int STATE_TREE_HIDE = 2;
    public static final int STATE_STARED_AT = 3;
    public static final int STATE_VANISH = 4;

    private static final DataParameter<Integer> DATA_STATE =
            EntityDataManager.defineId(WatcherEntity.class, DataSerializers.INT);
    private static final DataParameter<Float> DATA_PEEK_LEAN =
            EntityDataManager.defineId(WatcherEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Integer> DATA_STARE_TICKS =
            EntityDataManager.defineId(WatcherEntity.class, DataSerializers.INT);

    // Client-side smooth weights (zero allocation)
    public float animLeanBlend = 0.0F;
    public float animStareBlend = 0.0F;

    private int lifeTicks = 0;
    private int maxLifeTicks = 20 * 32;
    private int stareAccumulator = 0;
    private boolean appearedSoundPlayed = false;

    public WatcherEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 0;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.05D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public static boolean canNaturalSpawn(EntityType<WatcherEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld sw = (ServerWorld) world;
        if (!ModGameRules.canUnseenSpawn(sw) || !ModConfig.isDimensionAllowed(sw.dimension().location())) {
            return false;
        }
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(sw);
        if (effectiveDay < 8 && !ModConfig.isFastMode()) {
            return false;
        }
        return checkMonsterSpawnRules(type, world, reason, pos, random);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_HORIZON_SILHOUETTE);
        this.entityData.define(DATA_PEEK_LEAN, 0.0F);
        this.entityData.define(DATA_STARE_TICKS, 0);
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.entityData.set(DATA_STATE, MathHelper.clamp(state, STATE_WINDOW_PEEK, STATE_VANISH));
    }

    public float getPeekLean() {
        return this.entityData.get(DATA_PEEK_LEAN);
    }

    public void setPeekLean(float lean) {
        this.entityData.set(DATA_PEEK_LEAN, Float.isFinite(lean) ? MathHelper.clamp(lean, -1.0F, 1.0F) : 0.0F);
    }

    public int getStareTicks() {
        return this.entityData.get(DATA_STARE_TICKS);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            this.animLeanBlend = MathHelper.lerp(0.14F, this.animLeanBlend, this.getPeekLean());
            this.animStareBlend = MathHelper.lerp(0.20F, this.animStareBlend,
                    (this.getState() == STATE_STARED_AT) ? 1.0F : 0.0F);
            return;
        }

        if (!this.appearedSoundPlayed) {
            this.appearedSoundPlayed = true;
            this.level.playSound(null, this.getX(), this.getY() + 2.2D, this.getZ(),
                    ModSounds.WATCHER_APPEAR.get(), SoundCategory.HOSTILE, 0.9F, 0.85F);
        }

        this.lifeTicks++;
        if (this.lifeTicks >= this.maxLifeTicks) {
            vanishSilently();
            return;
        }

        PlayerEntity nearest = this.level.getNearestPlayer(this, 60.0D);
        if (!(nearest instanceof ServerPlayerEntity)) {
            if (this.lifeTicks > 200) {
                vanishSilently();
            }
            return;
        }
        ServerPlayerEntity sp = (ServerPlayerEntity) nearest;

        // Always turn torso/head eerily toward watched player
        double dx = sp.getX() - this.getX();
        double dz = sp.getZ() - this.getZ();
        if (dx * dx + dz * dz > 1.0E-4D) {
            float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            if (Float.isFinite(yaw)) {
                this.yRot = yaw;
                this.yHeadRot = yaw;
                this.yBodyRot = yaw;
            }
        }

        // Vanish if player gets too close (< 10 blocks)
        double dSq = this.distanceToSqr(sp);
        if (dSq < 10.0D * 10.0D) {
            vanishSilently();
            return;
        }

        // Check eye contact through glass using VISUAL raycast
        if (this.tickCount % 2 == 0) {
            boolean stared = isPlayerLookingDirectly(sp);
            if (stared) {
                this.stareAccumulator += 2;
                this.entityData.set(DATA_STARE_TICKS, this.stareAccumulator);
                this.setState(STATE_STARED_AT);
                if (this.stareAccumulator == 4) {
                    this.level.playSound(null, this.getX(), this.getY() + 2.4D, this.getZ(),
                            ModSounds.WATCHER_STARE.get(), SoundCategory.HOSTILE, 1.35F, 0.78F);
                }
                if (this.stareAccumulator % 10 == 0) {
                    SanityManager.adjustSanity(sp, -2.2F);
                }
                if (this.stareAccumulator >= 28) {
                    vanishSilently();
                }
            } else {
                this.stareAccumulator = Math.max(0, this.stareAccumulator - 1);
                this.entityData.set(DATA_STARE_TICKS, this.stareAccumulator);
            }
        }
    }

    private boolean isPlayerLookingDirectly(ServerPlayerEntity player) {
        Vector3d eyePos = player.getEyePosition(1.0F);
        Vector3d targetPos = new Vector3d(this.getX(), this.getY() + 2.65D, this.getZ());
        Vector3d toEntity = targetPos.subtract(eyePos);
        double dist = toEntity.length();
        if (!Double.isFinite(dist) || dist < 0.5D || dist > 60.0D) {
            return false;
        }
        Vector3d dir = toEntity.scale(1.0D / dist);
        double dot = player.getLookAngle().normalize().dot(dir);
        if (dot < 0.94D) {
            return false;
        }
        RayTraceResult hit = this.level.clip(new RayTraceContext(
                eyePos, targetPos, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, player
        ));
        return hit.getType() == RayTraceResult.Type.MISS
                || hit.getLocation().distanceToSqr(eyePos) >= (dist * dist * 0.90D);
    }

    public void vanishSilently() {
        if (this.removed) {
            return;
        }
        this.setState(STATE_VANISH);
        if (this.level instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld) this.level;
            sw.sendParticles(ModParticles.SHADOW_SMOKE.get(),
                    this.getX(), this.getY() + 1.8D, this.getZ(),
                    22, 0.35D, 1.2D, 0.35D, 0.04D);
            sw.playSound(null, this.getX(), this.getY() + 2.0D, this.getZ(),
                    ModSounds.WATCHER_VANISH.get(), SoundCategory.AMBIENT, 1.0F, 0.92F);
        }
        this.remove();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level.isClientSide && source != DamageSource.OUT_OF_WORLD) {
            vanishSilently();
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean isGlowing() {
        return false;
    }

    @Override
    public void setGlowing(boolean glowing) {
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vector3d motionMultiplier) {
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean startRiding(Entity entityIn, boolean force) {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WatcherState", this.getState());
        tag.putFloat("PeekLean", this.getPeekLean());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("WatcherState")) {
            this.setState(tag.getInt("WatcherState"));
        }
        if (tag.contains("PeekLean")) {
            this.setPeekLean(tag.getFloat("PeekLean"));
        }
    }
}
