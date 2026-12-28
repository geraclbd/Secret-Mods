package com.theunseen.entity;

import com.theunseen.config.ModConfig;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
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
 * THE ERROR — unstable fractured entity.
 * Signature Mechanic: "Reality Corruption" — 100% INSIDE MINECRAFT ONLY:
 * projects temporary visual false blocks (WorldIllusionPacket) and damped audio/glitch bursts.
 * NEVER touches real files, saves, Windows popups, OS settings, or external processes.
 */
public class ErrorEntity extends AbstractAdvancedHorrorEntity {

    public ErrorEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 32;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 76.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.60D);
    }

    public static boolean canNaturalSpawn(EntityType<ErrorEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 13, false);
    }

    @Override
    public String getHorrorId() {
        return "error_entity";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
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
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.abilityCooldown <= 0 && dist < 34.0D) {
            this.abilityCooldown = Math.round(110 * getHorrorDifficulty().eventCooldownMultiplier);
            sendRealityGlitch(target);
        }

        if (dist > 14.0D) {
            setAIState(HorrorAIState.STALKING);
            if (this.tickCount % 80 == 0 && !this.wasObservedLastCheck) {
                // Unstable micro-blink closer
                double nx = this.getX() + (target.getX() - this.getX()) * 0.25D;
                double nz = this.getZ() + (target.getZ() - this.getZ()) * 0.25D;
                if (this.level.isLoaded(new BlockPos(nx, this.getY(), nz))) {
                    this.moveTo(nx, this.getY(), nz, this.yRot, 0.0F);
                    this.level.playSound(null, this.getX(), this.getY() + 1.4D, this.getZ(),
                            ModSounds.ERROR_GLITCH.get(), SoundCategory.HOSTILE, 1.0F, 0.85F + this.random.nextFloat() * 0.35F);
                }
            }
        } else {
            setAIState(HorrorAIState.HUNTING);
            this.getNavigation().moveTo(target, 1.24D);
            if (dist <= 2.4D && this.attackCooldown <= 0) {
                setAIState(HorrorAIState.ATTACKING);
                triggerActionTicks(16);
                this.attackCooldown = 26;
                target.hurt(ModDamageSources.errorCorruption(this), 8.0F);
                SanityManager.adjustSanity(target, -8.5F);
                if (!ModConfig.isPhotosensitivitySafeMode()) {
                    ModNetworking.sendCinematicCue(target, CinematicCuePacket.CUE_GLITCH_BURST, 24, 0.65F, 0);
                }
                this.level.playSound(null, this.getX(), this.getY() + 1.5D, this.getZ(),
                        ModSounds.ERROR_CORRUPT.get(), SoundCategory.HOSTILE, 1.4F, 0.8F);
            }
        }
    }

    public static void sendRealityGlitch(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        Random rng = player.getRandom();
        BlockPos origin = player.blockPosition();
        List<WorldIllusionPacket.Entry> entries = new ArrayList<WorldIllusionPacket.Entry>(10);
        for (int i = 0; i < 10; i++) {
            int dx = rng.nextInt(19) - 9;
            int dy = rng.nextInt(5);
            int dz = rng.nextInt(19) - 9;
            if (dx * dx + dz * dz < 16) {
                continue;
            }
            entries.add(new WorldIllusionPacket.Entry(origin.offset(dx, dy, dz), i & 1, 20 * 6));
        }
        if (!entries.isEmpty()) {
            ModNetworking.sendToPlayer(player, new WorldIllusionPacket(WorldIllusionPacket.ILLUSION_FALSE_BLOCKS, entries));
        }
        if (!ModConfig.isPhotosensitivitySafeMode()) {
            ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_GLITCH_BURST, 18, 0.42F, 0);
        }
        player.getLevel().playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                ModSounds.ERROR_GLITCH.get(), SoundCategory.HOSTILE, 0.9F, 0.72F + rng.nextFloat() * 0.4F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ERROR_GLITCH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ERROR_CORRUPT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ERROR_CORRUPT.get();
    }
}
