package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE CEILING DWELLER — 6-limbed solid-surface climber.
 * Uses real ClimberPathNavigator + solid surface-normal checks (NO fake flight!).
 * Drops immediately if supporting ceiling/wall is broken or bright light/flashbang hits.
 */
public class CeilingDwellerEntity extends AbstractAdvancedHorrorEntity {

    public static final int FACE_FLOOR = 0;
    public static final int FACE_CEILING = 1;
    public static final int FACE_NORTH = 2;
    public static final int FACE_SOUTH = 3;
    public static final int FACE_WEST = 4;
    public static final int FACE_EAST = 5;

    private static final DataParameter<Integer> DATA_SURFACE_FACE =
            EntityDataManager.defineId(CeilingDwellerEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_CLINGING =
            EntityDataManager.defineId(CeilingDwellerEntity.class, DataSerializers.BOOLEAN);

    private int dropCooldown = 0;

    public CeilingDwellerEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 24;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 56.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D);
    }

    public static boolean canNaturalSpawn(EntityType<CeilingDwellerEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 9, false);
    }

    @Override
    public String getHorrorId() {
        return "ceiling_dweller";
    }

    @Override
    protected PathNavigator createNavigation(World world) {
        return new ClimberPathNavigator(this, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SURFACE_FACE, FACE_FLOOR);
        this.entityData.define(DATA_CLINGING, false);
    }

    public int getSurfaceFace() {
        return this.entityData.get(DATA_SURFACE_FACE);
    }

    public boolean isClinging() {
        return this.entityData.get(DATA_CLINGING);
    }

    @Override
    public boolean onClimbable() {
        return this.isClinging() || super.onClimbable();
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 22.0F));
        this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.78D) {
            @Override
            public boolean canUse() {
                return getAIState() == HorrorAIState.DORMANT && super.canUse();
            }
        });
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        if (this.dropCooldown > 0) this.dropCooldown -= intervalTicks;

        // Real solid-surface contact check (no fake mid-air hovering)
        BlockPos pos = this.blockPosition();
        boolean solidAbove = this.level.getBlockState(pos.above()).getMaterial().isSolid();
        boolean solidN = this.level.getBlockState(pos.north()).getMaterial().isSolid();
        boolean solidS = this.level.getBlockState(pos.south()).getMaterial().isSolid();
        boolean solidW = this.level.getBlockState(pos.west()).getMaterial().isSolid();
        boolean solidE = this.level.getBlockState(pos.east()).getMaterial().isSolid();

        int light = analyzeLocalLight();
        int face = FACE_FLOOR;
        boolean clinging = false;

        if (this.dropCooldown <= 0 && light <= 10) {
            if (solidAbove && getAIState() != HorrorAIState.HUNTING) {
                face = FACE_CEILING;
                clinging = true;
                this.setDeltaMovement(this.getDeltaMovement().x, Math.max(0.01D, this.getDeltaMovement().y), this.getDeltaMovement().z);
            } else if (this.horizontalCollision) {
                if (solidN) face = FACE_NORTH;
                else if (solidS) face = FACE_SOUTH;
                else if (solidW) face = FACE_WEST;
                else if (solidE) face = FACE_EAST;
                clinging = (face != FACE_FLOOR);
            }
        }
        this.entityData.set(DATA_SURFACE_FACE, face);
        this.entityData.set(DATA_CLINGING, clinging);

        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            setAIState(clinging ? HorrorAIState.HIDING : HorrorAIState.DORMANT);
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double horizDist = Math.hypot(target.getX() - this.getX(), target.getZ() - this.getZ());

        // Bright light startles it off the ceiling
        if (light >= 13 && clinging) {
            this.dropCooldown = 80;
            this.entityData.set(DATA_SURFACE_FACE, FACE_FLOOR);
            this.entityData.set(DATA_CLINGING, false);
            setAIState(HorrorAIState.RETREATING);
            this.level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                    ModSounds.CEILING_CLICK.get(), SoundCategory.HOSTILE, 1.3F, 1.15F);
            return;
        }

        if (clinging && horizDist <= 5.5D && target.getY() < this.getY() - 1.2D) {
            // Ambush drop!
            this.dropCooldown = 90;
            this.entityData.set(DATA_SURFACE_FACE, FACE_FLOOR);
            this.entityData.set(DATA_CLINGING, false);
            setAIState(HorrorAIState.AMBUSHING);
            Vector3d lunge = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(lunge.x * 0.45D, -0.35D, lunge.z * 0.45D);
            this.level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                    ModSounds.CEILING_DROP.get(), SoundCategory.HOSTILE, 1.6F, 0.95F);
            return;
        }

        if (this.tickCount % 22 == 0 && (clinging || this.horizontalCollision)) {
            this.level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                    ModSounds.CEILING_SCRAPE.get(), SoundCategory.HOSTILE, 0.85F, 0.9F + this.random.nextFloat() * 0.25F);
        }

        if (horizDist <= 22.0D) {
            setAIState(HorrorAIState.HUNTING);
            this.getNavigation().moveTo(target, 1.24D);
            if (this.distanceTo(target) <= 2.1D && this.attackCooldown <= 0) {
                setAIState(HorrorAIState.ATTACKING);
                triggerActionTicks(14);
                this.attackCooldown = 22;
                target.hurt(ModDamageSources.ceilingAmbush(this), 7.0F);
                SanityManager.adjustSanity(target, -5.0F);
                this.level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                        ModSounds.CEILING_CLICK.get(), SoundCategory.HOSTILE, 1.3F, 0.85F);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CEILING_CLICK.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CEILING_DROP.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CRAWLER_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SurfaceFace", getSurfaceFace());
        tag.putInt("DropCooldown", MathHelper.clamp(this.dropCooldown, 0, 200));
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_SURFACE_FACE, MathHelper.clamp(tag.getInt("SurfaceFace"), FACE_FLOOR, FACE_EAST));
        this.dropCooldown = Math.max(0, tag.getInt("DropCooldown"));
    }
}
