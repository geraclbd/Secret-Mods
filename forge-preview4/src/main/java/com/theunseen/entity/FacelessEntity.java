package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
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
import net.minecraft.nbt.NBTUtil;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE FACELESS (~4 blocks tall).
 * Signature Mechanic: "Don't Look Away" — freezes motionless when observed (including through windows),
 * remembers player's home position, creeps closer ONLY when unobserved, and retreats if confronted early.
 * Never permanently locks the player's camera!
 */
public class FacelessEntity extends AbstractAdvancedHorrorEntity {

    @Nullable
    private BlockPos rememberedHome = null;
    private int standStillTicks = 0;
    private int creepCooldown = 0;

    public FacelessEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.maxUpStep = 1.0F;
        this.xpReward = 25;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 85.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.FOLLOW_RANGE, 56.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D);
    }

    public static boolean canNaturalSpawn(EntityType<FacelessEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 4, false);
    }

    @Override
    public String getHorrorId() {
        return "faceless";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 48.0F));
        this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.55D) {
            @Override
            public boolean canUse() {
                return getAIState() == HorrorAIState.DORMANT && super.canUse();
            }
        });
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        if (this.creepCooldown > 0) this.creepCooldown -= intervalTicks;

        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            setAIState(HorrorAIState.DORMANT);
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double dist = this.distanceTo(target);
        int encounters = PlayerEncounterMemory.getEncounterCount(target, getHorrorId());

        // Remember player's home if close to bed / shelter
        if (this.rememberedHome == null) {
            this.rememberedHome = PlayerEncounterMemory.getHomePos(target);
            if (this.rememberedHome == null && target.getRespawnPosition() != null) {
                this.rememberedHome = target.getRespawnPosition().immutable();
                PlayerEncounterMemory.rememberHome(target, this.rememberedHome);
            }
        }

        // Always orient head slowly toward player
        this.getLookControl().setLookAt(target, 18.0F, 18.0F);

        if (this.wasObservedLastCheck) {
            // "Don't Look Away": completely rigid statue when watched
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            setAIState(HorrorAIState.OBSERVING);
            this.standStillTicks += intervalTicks;
            if (this.observedTicks % 40 == 0 && dist < 34.0D) {
                SanityManager.adjustSanity(target, -1.6F * getHorrorDifficulty().stalkingAggression);
                this.level.playSound(null, this.getX(), this.getY() + 2.8D, this.getZ(),
                        ModSounds.FACELESS_BREATH.get(), SoundCategory.HOSTILE, 0.9F, 0.85F);
            }
            // Retreat silently on early encounters if stared down long enough
            int patience = Math.round(140.0F * getHorrorDifficulty().observationPatienceMultiplier);
            if (encounters < 3 && this.observedTicks > patience && dist < 16.0D) {
                PlayerEncounterMemory.incrementEncounter(target, getHorrorId());
                retreatToCover(target);
            }
            return;
        }

        // Unobserved: creep closer step-by-step behind player's back
        if (dist > 6.5D && this.creepCooldown <= 0) {
            setAIState(HorrorAIState.STALKING);
            double stepDist = Math.min(dist - 5.5D, 4.5D * getHorrorDifficulty().stalkingAggression);
            Vector3d dir = target.position().subtract(this.position()).normalize();
            double nx = this.getX() + dir.x * stepDist;
            double nz = this.getZ() + dir.z * stepDist;
            BlockPos cand = new BlockPos(nx, this.getY(), nz);
            if (this.level.isLoaded(cand)) {
                this.getNavigation().moveTo(nx, this.getY(), nz, 1.08D);
                if (this.random.nextFloat() < 0.35F) {
                    this.level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                            ModSounds.FACELESS_STEP.get(), SoundCategory.HOSTILE, 0.85F, 0.72F + this.random.nextFloat() * 0.14F);
                }
            }
            this.creepCooldown = Math.max(12, Math.round(28 * getHorrorDifficulty().eventCooldownMultiplier));
        } else if (dist <= 4.2D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(16);
            this.attackCooldown = 36;
            target.hurt(ModDamageSources.facelessTerror(this), 7.5F);
            target.addEffect(new EffectInstance(Effects.BLINDNESS, 36, 0, false, true));
            SanityManager.adjustSanity(target, -8.0F);
            PlayerEncounterMemory.incrementEncounter(target, getHorrorId());
            this.level.playSound(null, this.getX(), this.getY() + 2.6D, this.getZ(),
                    ModSounds.FACELESS_CREAK.get(), SoundCategory.HOSTILE, 1.5F, 0.78F);
            retreatToCover(target);
        }

        // Occasional joint creak while standing idle
        if (this.tickCount % 180 == 0 && dist < 30.0D) {
            this.level.playSound(null, this.getX(), this.getY() + 2.0D, this.getZ(),
                    ModSounds.FACELESS_CREAK.get(), SoundCategory.HOSTILE, 0.75F, 0.65F);
        }
    }

    private void retreatToCover(ServerPlayerEntity player) {
        setAIState(HorrorAIState.RETREATING);
        if (this.level instanceof ServerWorld) {
            ((ServerWorld) this.level).sendParticles(ModParticles.SHADOW_SMOKE.get(),
                    this.getX(), this.getY() + 1.8D, this.getZ(), 18, 0.6D, 1.2D, 0.6D, 0.03D);
        }
        BlockPos cover = findNearbyCoverPos(player, 24);
        if (cover != null) {
            this.moveTo(cover.getX() + 0.5D, cover.getY(), cover.getZ() + 0.5D, this.yRot, 0.0F);
        } else {
            this.remove();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.FACELESS_BREATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.FACELESS_CREAK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.FACELESS_STEP.get(), 0.7F, 0.7F);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (this.rememberedHome != null) {
            tag.put("RememberedHome", NBTUtil.writeBlockPos(this.rememberedHome));
        }
        tag.putInt("StandStillTicks", this.standStillTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RememberedHome")) {
            this.rememberedHome = NBTUtil.readBlockPos(tag.getCompound("RememberedHome"));
        }
        this.standStillTicks = Math.max(0, tag.getInt("StandStillTicks"));
    }
}
