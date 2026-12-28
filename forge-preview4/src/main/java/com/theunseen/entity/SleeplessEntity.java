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
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE SLEEPLESS — twitchy bedside & Nightmare Dimension phantom.
 * Appears near beds after Day 10 and patrols False Awakening shelters.
 */
public class SleeplessEntity extends AbstractAdvancedHorrorEntity {

    public SleeplessEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 26;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 68.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.FOLLOW_RANGE, 42.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    public static boolean canNaturalSpawn(EntityType<SleeplessEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 10, false);
    }

    @Override
    public String getHorrorId() {
        return "sleepless";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 32.0F));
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
        this.getLookControl().setLookAt(target, 20.0F, 20.0F);

        if (target.isSleeping()) {
            setAIState(HorrorAIState.OBSERVING);
            this.getNavigation().stop();
            SanityManager.adjustSanity(target, -1.2F);
            return;
        }

        if (dist > 14.0D && this.wasObservedLastCheck) {
            setAIState(HorrorAIState.STALKING);
            this.getNavigation().moveTo(target, 0.62D);
        } else {
            setAIState(HorrorAIState.HUNTING);
            this.getNavigation().moveTo(target, 1.15D);
        }

        if (this.tickCount % 60 == 0 && dist < 24.0D) {
            this.level.playSound(null, this.getX(), this.getY() + 1.6D, this.getZ(),
                    ModSounds.SLEEPLESS_TWITCH.get(), SoundCategory.HOSTILE, 0.85F, 0.85F + this.random.nextFloat() * 0.25F);
        }

        if (dist <= 2.3D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(16);
            this.attackCooldown = 28;
            target.hurt(ModDamageSources.sleeplessNightmare(this), 7.5F);
            target.addEffect(new EffectInstance(Effects.CONFUSION, 80, 0, false, true));
            SanityManager.adjustSanity(target, -9.0F);
            this.level.playSound(null, this.getX(), this.getY() + 1.8D, this.getZ(),
                    ModSounds.SLEEPLESS_AWAKE.get(), SoundCategory.HOSTILE, 1.4F, 0.82F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLEEPLESS_TWITCH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SLEEPLESS_AWAKE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }
}
