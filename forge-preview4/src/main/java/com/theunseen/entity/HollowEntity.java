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
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE HOLLOW — underground cave predator.
 * Signature Mechanic: "False Miner" — plays approaching directional pickaxe knocks behind walls
 * that abruptly cut to silence before flanking the player through dark tunnels.
 * Never breaks player blocks.
 */
public class HollowEntity extends AbstractAdvancedHorrorEntity {

    private int falseMinerStage = 0; // 0..4 approaching knocks, 5 = silence, 6 = ambush
    private int falseMinerTimer = 0;

    public HollowEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 22;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 62.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 44.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    public static boolean canNaturalSpawn(EntityType<HollowEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 6, true);
    }

    @Override
    public String getHorrorId() {
        return "hollow";
    }

    @Override
    protected boolean requiresUndergroundSpawn() {
        return true;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 24.0F));
        this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.72D) {
            @Override
            public boolean canUse() {
                return getAIState() == HorrorAIState.DORMANT && super.canUse();
            }
        });
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            setAIState(HorrorAIState.DORMANT);
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double dist = this.distanceTo(target);

        if (this.lastHeardPos != null && getAIState() != HorrorAIState.HUNTING) {
            setAIState(HorrorAIState.INVESTIGATING);
            this.getNavigation().moveTo(this.lastHeardPos.getX() + 0.5D, this.lastHeardPos.getY(), this.lastHeardPos.getZ() + 0.5D, 1.15D);
            if (dist < 16.0D) {
                setAIState(HorrorAIState.HUNTING);
            }
            return;
        }

        if (dist > 14.0D && dist < 42.0D && this.falseMinerStage < 5) {
            // "False Miner" approaching audio illusion behind walls
            setAIState(HorrorAIState.STALKING);
            this.falseMinerTimer += intervalTicks;
            int beat = Math.max(18, 42 - this.falseMinerStage * 6);
            if (this.falseMinerTimer >= beat) {
                this.falseMinerTimer = 0;
                this.falseMinerStage++;
                Vector3d toMe = this.position().subtract(target.position()).normalize();
                double soundDist = Math.max(5.0D, 22.0D - this.falseMinerStage * 3.5D);
                double sx = target.getX() + toMe.x * soundDist;
                double sy = target.getY() + 0.6D;
                double sz = target.getZ() + toMe.z * soundDist;
                if (this.falseMinerStage < 5) {
                    this.level.playSound(null, sx, sy, sz,
                            ModSounds.HOLLOW_PICKAXE.get(), SoundCategory.HOSTILE,
                            0.95F + this.falseMinerStage * 0.12F, 0.85F + this.random.nextFloat() * 0.25F);
                } else {
                    // Sudden silence beat before flanking rush
                    this.falseMinerTimer = -35;
                }
            }
            return;
        }

        if (this.falseMinerStage >= 5 && this.falseMinerTimer < 0) {
            this.falseMinerTimer += intervalTicks;
            setAIState(HorrorAIState.AMBUSHING);
            return;
        }

        // Active cave pursuit & flanking attack
        setAIState(HorrorAIState.HUNTING);
        double spd = 1.18D * Math.min(1.35D, 0.85D + 0.25D * getHorrorDifficulty().stalkingAggression);
        this.getNavigation().moveTo(target, spd);
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (dist <= 2.4D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(14);
            this.attackCooldown = 24;
            target.hurt(ModDamageSources.hollowStrike(this), 8.0F);
            SanityManager.adjustSanity(target, -6.0F);
            this.level.playSound(null, this.getX(), this.getY() + 1.4D, this.getZ(),
                    ModSounds.HOLLOW_ATTACK.get(), SoundCategory.HOSTILE, 1.4F, 0.9F);
            this.falseMinerStage = 0;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.HOLLOW_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HOLLOW_ATTACK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FalseMinerStage", this.falseMinerStage);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.falseMinerStage = Math.max(0, Math.min(6, tag.getInt("FalseMinerStage")));
    }
}
