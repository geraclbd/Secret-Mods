package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModParticles;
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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE SMILING ONE — encounter-driven stalker.
 * Signature Mechanic: "The Distance" — remembers how many times a player encountered it.
 * Each encounter shrinks its preferred stalking radius: 34m -> 24m -> 16m -> 10m -> 6m ambush.
 */
public class SmilingOneEntity extends AbstractAdvancedHorrorEntity {

    private int silenceCountdown = 0;
    private boolean countedEncounter = false;

    public SmilingOneEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 26;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 8.5D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    public static boolean canNaturalSpawn(EntityType<SmilingOneEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 8, false);
    }

    @Override
    public String getHorrorId() {
        return "smiling_one";
    }

    public static double preferredDistanceForEncounter(int encounters) {
        if (encounters <= 0) return 34.0D;
        if (encounters == 1) return 24.0D;
        if (encounters == 2) return 16.0D;
        if (encounters == 3) return 10.0D;
        return 6.0D;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 48.0F));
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
        int encounters = PlayerEncounterMemory.getEncounterCount(target, getHorrorId());
        double desiredDist = preferredDistanceForEncounter(encounters);

        this.getLookControl().setLookAt(target, 25.0F, 25.0F);

        if (encounters < 4 && getAIState() != HorrorAIState.HUNTING) {
            setAIState(HorrorAIState.OBSERVING);
            if (!this.countedEncounter && this.wasObservedLastCheck && this.observedTicks >= 20) {
                this.countedEncounter = true;
                PlayerEncounterMemory.incrementEncounter(target, getHorrorId());
                SanityManager.adjustSanity(target, -3.5F);
                this.level.playSound(null, target.getX(), target.getY() + 1.0D, target.getZ(),
                        ModSounds.SMILING_WHISPER.get(), SoundCategory.HOSTILE, 0.9F, 1.0F);
                this.silenceCountdown = Math.round(65 * getHorrorDifficulty().observationPatienceMultiplier);
            }
            if (this.countedEncounter) {
                this.silenceCountdown -= intervalTicks;
                if (this.silenceCountdown <= 0) {
                    if (encounters <= 2) {
                        if (this.level instanceof ServerWorld) {
                            ((ServerWorld) this.level).sendParticles(ModParticles.SHADOW_SMOKE.get(),
                                    this.getX(), this.getY() + 1.2D, this.getZ(), 14, 0.4D, 0.8D, 0.4D, 0.02D);
                        }
                        this.remove();
                    } else {
                        // On 4th encounter, snap from silence directly into sudden pursuit!
                        setAIState(HorrorAIState.HUNTING);
                        this.level.playSound(null, this.getX(), this.getY() + 1.6D, this.getZ(),
                                ModSounds.SMILING_LUNGE.get(), SoundCategory.HOSTILE, 1.8F, 1.0F);
                    }
                }
            } else if (dist > desiredDist + 4.0D) {
                this.getNavigation().moveTo(target, 0.85D);
            } else {
                this.getNavigation().stop();
            }
            return;
        }

        // Sudden smiling pursuit
        setAIState(HorrorAIState.HUNTING);
        this.getNavigation().moveTo(target, 1.32D);
        if (dist <= 2.3D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(14);
            this.attackCooldown = 22;
            target.hurt(ModDamageSources.smilingPursuit(this), 8.5F);
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 1, false, true));
            SanityManager.adjustSanity(target, -7.0F);
            this.level.playSound(null, this.getX(), this.getY() + 1.5D, this.getZ(),
                    ModSounds.SMILING_LUNGE.get(), SoundCategory.HOSTILE, 1.5F, 0.92F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SMILING_WHISPER.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SMILING_LUNGE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CountedEncounter", this.countedEncounter);
        tag.putInt("SilenceCountdown", this.silenceCountdown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.countedEncounter = tag.getBoolean("CountedEncounter");
        this.silenceCountdown = Math.max(0, tag.getInt("SilenceCountdown"));
    }
}
