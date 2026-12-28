package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.LookAtGoal;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * THE THOUSAND EYES — tall many-eyed observer.
 * Signature Mechanic: "Everything Watches" — sustained eye contact ramps tension/sanity drain
 * and projects temporary watching eyes onto nearby walls/trees/cave stone that vanish on approach.
 */
public class ThousandEyesEntity extends AbstractAdvancedHorrorEntity {

    public ThousandEyesEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 30;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 82.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 52.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.70D);
    }

    public static boolean canNaturalSpawn(EntityType<ThousandEyesEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 12, false);
    }

    @Override
    public String getHorrorId() {
        return "thousand_eyes";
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
        this.getLookControl().setLookAt(target, 20.0F, 20.0F);

        if (this.abilityCooldown <= 0 && dist < 36.0D) {
            this.abilityCooldown = Math.round(140 * getHorrorDifficulty().eventCooldownMultiplier);
            spawnIllusionEyes(target);
            this.level.playSound(null, this.getX(), this.getY() + 2.0D, this.getZ(),
                    ModSounds.THOUSAND_EYES_BLINK.get(), SoundCategory.HOSTILE, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        }

        if (this.wasObservedLastCheck && dist < 32.0D) {
            setAIState(HorrorAIState.OBSERVING);
            if (this.observedTicks % 20 == 0) {
                SanityManager.adjustSanity(target, -2.8F * getHorrorDifficulty().stalkingAggression);
            }
            if (this.observedTicks > 100 && this.attackCooldown <= 0) {
                this.attackCooldown = 60;
                target.hurt(ModDamageSources.thousandEyesGaze(this), 4.5F);
                this.level.playSound(null, target.getX(), target.getY() + 1.0D, target.getZ(),
                        ModSounds.THOUSAND_EYES_HUM.get(), SoundCategory.HOSTILE, 1.15F, 0.8F);
            }
        } else if (dist > 10.0D) {
            setAIState(HorrorAIState.STALKING);
            this.getNavigation().moveTo(target, 0.92D);
        } else {
            setAIState(HorrorAIState.HUNTING);
            this.getNavigation().moveTo(target, 1.08D);
            if (dist <= 2.4D && this.attackCooldown <= 0) {
                setAIState(HorrorAIState.ATTACKING);
                triggerActionTicks(14);
                this.attackCooldown = 28;
                target.hurt(ModDamageSources.thousandEyesGaze(this), 7.0F);
                SanityManager.adjustSanity(target, -7.5F);
            }
        }
    }

    public static void spawnIllusionEyes(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        Random rng = player.getRandom();
        BlockPos origin = player.blockPosition();
        List<WorldIllusionPacket.Entry> entries = new ArrayList<WorldIllusionPacket.Entry>(8);
        for (int i = 0; i < 8; i++) {
            int dx = rng.nextInt(25) - 12;
            int dy = rng.nextInt(7) - 1;
            int dz = rng.nextInt(25) - 12;
            if (dx * dx + dz * dz < 25) {
                continue;
            }
            BlockPos p = origin.offset(dx, dy, dz);
            entries.add(new WorldIllusionPacket.Entry(p, rng.nextInt(6), 20 * 14));
        }
        if (!entries.isEmpty()) {
            ModNetworking.sendToPlayer(player, new WorldIllusionPacket(WorldIllusionPacket.ILLUSION_EYES, entries));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.THOUSAND_EYES_HUM.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.THOUSAND_EYES_BLINK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }
}
