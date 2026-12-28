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
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE WEEPING MOTHER — tall veiled figure haunting hospitals, houses, and villages.
 * Signature Mechanic: "Follow the Cry" — spatial 3D Mono sobbing guides players toward
 * cursed interiors, abruptly stops when approached, then turns dangerous if cornered.
 */
public class WeepingMotherEntity extends AbstractAdvancedHorrorEntity {

    private boolean crySilenced = false;

    public WeepingMotherEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 26;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 66.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 8.5D)
                .add(Attributes.FOLLOW_RANGE, 44.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    public static boolean canNaturalSpawn(EntityType<WeepingMotherEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 14, false);
    }

    @Override
    public String getHorrorId() {
        return "weeping_mother";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 24.0F));
        this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.50D) {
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
            this.crySilenced = false;
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double dist = this.distanceTo(target);

        if (dist > 11.0D && getAIState() != HorrorAIState.HUNTING) {
            this.crySilenced = false;
            setAIState(HorrorAIState.OBSERVING);
            setSpecialFlag(0);
            if (this.tickCount % 55 == 0 && dist < 38.0D) {
                this.level.playSound(null, this.getX(), this.getY() + 1.8D, this.getZ(),
                        ModSounds.WEEPING_CRY.get(), SoundCategory.HOSTILE, 1.35F, 0.92F + this.random.nextFloat() * 0.14F);
            }
            if (this.lastHeardPos != null) {
                setAIState(HorrorAIState.INVESTIGATING);
                this.getNavigation().moveTo(this.lastHeardPos.getX() + 0.5D, this.lastHeardPos.getY(), this.lastHeardPos.getZ() + 0.5D, 0.95D);
            }
            return;
        }

        if (!this.crySilenced) {
            this.crySilenced = true;
            this.level.playSound(null, this.getX(), this.getY() + 1.8D, this.getZ(),
                    ModSounds.WEEPING_SOB_STOP.get(), SoundCategory.HOSTILE, 1.4F, 0.85F);
            SanityManager.adjustSanity(target, -4.5F);
        }

        if (dist <= 6.5D || getAlertLevel() >= 50) {
            setAIState(HorrorAIState.HUNTING);
            setSpecialFlag(1);
            this.getNavigation().moveTo(target, 1.26D);
            if (dist <= 2.3D && this.attackCooldown <= 0) {
                setAIState(HorrorAIState.ATTACKING);
                triggerActionTicks(16);
                this.attackCooldown = 26;
                target.hurt(ModDamageSources.weepingGrasp(this), 8.5F);
                SanityManager.adjustSanity(target, -7.0F);
            }
        } else {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(target, 15.0F, 15.0F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.crySilenced ? null : ModSounds.WEEPING_CRY.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.WEEPING_SOB_STOP.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }
}
