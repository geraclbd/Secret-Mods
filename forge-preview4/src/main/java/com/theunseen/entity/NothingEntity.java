package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.Day21EndlessDirector;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.entity.EntityType;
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
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * THE NOTHING — secret Day 21 final boss.
 * Signature Mechanic: "Absolute Silence" — temporarily dampens ambient audio
 * (via CUE_ABSOLUTE_SILENCE, NEVER modifies user's saved volume settings).
 * 3 distinct phases: 1 = Silence & Observation, 2 = Formless Fracture, 3 = Event Horizon.
 */
public class NothingEntity extends AbstractAdvancedHorrorEntity {

    public static final int PHASE_SILENCE = 1;
    public static final int PHASE_FRACTURE = 2;
    public static final int PHASE_HORIZON = 3;

    private static final DataParameter<Integer> DATA_BOSS_PHASE =
            EntityDataManager.defineId(NothingEntity.class, DataSerializers.INT);

    private final ServerBossInfo bossBar = new ServerBossInfo(
            new TranslationTextComponent("entity.theunseen.the_nothing"),
            BossInfo.Color.PURPLE,
            BossInfo.Overlay.NOTCHED_10
    );

    public NothingEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 250;
        this.setPersistenceRequired();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.FOLLOW_RANGE, 72.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90D)
                .add(Attributes.ARMOR, 6.0D);
    }

    public static boolean canNaturalSpawn(EntityType<NothingEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return false; // Summoned solely during Secret Day 21 or via /unseen spawn
    }

    @Override
    public String getHorrorId() {
        return "the_nothing";
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BOSS_PHASE, PHASE_SILENCE);
    }

    public int getBossPhase() {
        return this.entityData.get(DATA_BOSS_PHASE);
    }

    @Override
    protected boolean shouldAutoDespawnWhenIdle() {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        this.bossBar.setPercent(this.getHealth() / Math.max(1.0F, this.getMaxHealth()));

        float frac = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        int nextPhase = (frac <= 0.30F) ? PHASE_HORIZON : (frac <= 0.65F ? PHASE_FRACTURE : PHASE_SILENCE);
        if (nextPhase != getBossPhase()) {
            this.entityData.set(DATA_BOSS_PHASE, nextPhase);
            setTransformTicks(nextPhase == PHASE_HORIZON ? 100 : 50);
            if (this.level instanceof ServerWorld) {
                ((ServerWorld) this.level).sendParticles(ModParticles.SHADOW_SMOKE.get(),
                        this.getX(), this.getY() + 2.0D, this.getZ(), 42, 1.8D, 2.0D, 1.8D, 0.08D);
            }
            this.level.playSound(null, this.getX(), this.getY() + 2.0D, this.getZ(),
                    ModSounds.AMBIENT_DAY21_VOID.get(), SoundCategory.HOSTILE, 2.0F, 0.7F);
        }

        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            setAIState(HorrorAIState.OBSERVING);
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double dist = this.distanceTo(target);
        this.getLookControl().setLookAt(target, 28.0F, 28.0F);

        // Temporary non-persistent Absolute Silence cue
        if (this.tickCount % 60 == 0 && dist < 48.0D) {
            float strength = (getBossPhase() == PHASE_HORIZON) ? 0.90F : 0.72F;
            ModNetworking.sendCinematicCue(target, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 95, strength, 1);
            target.addEffect(new EffectInstance(Effects.BLINDNESS, 40, 0, false, false));
        }

        double speed = (getBossPhase() == PHASE_HORIZON) ? 1.38D : (getBossPhase() == PHASE_FRACTURE ? 1.18D : 0.92D);
        setAIState(HorrorAIState.HUNTING);
        this.getNavigation().moveTo(target, speed);

        // Phase 2 & 3 shadow blink when player escapes far
        if (getBossPhase() >= PHASE_FRACTURE && dist > 22.0D && this.abilityCooldown <= 0) {
            this.abilityCooldown = 140;
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double tx = target.getX() + Math.cos(ang) * 9.0D;
            double tz = target.getZ() + Math.sin(ang) * 9.0D;
            if (this.level.isLoaded(new BlockPos(tx, target.getY(), tz))) {
                this.moveTo(tx, target.getY(), tz, this.yRot, 0.0F);
                SanityManager.adjustSanity(target, -5.0F);
            }
        }

        if (dist <= 3.1D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(18);
            this.attackCooldown = (getBossPhase() == PHASE_HORIZON) ? 18 : 26;
            target.hurt(ModDamageSources.nothingVoid(this), 9.0F + getBossPhase() * 1.5F);
            SanityManager.adjustSanity(target, -8.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level instanceof ServerWorld && isAlive() && this.level.dimension() == net.minecraft.world.World.OVERWORLD) {
            com.theunseen.data.HorrorWorldData.get((ServerWorld)this.level).trackBoss(getUUID(), blockPosition());
        }
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        this.bossBar.removeAllPlayers();
        if (!this.level.isClientSide && this.level.getServer() != null) {
            Day21EndlessDirector.onNothingDefeated(this.level.getServer(), getUUID());
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GOD_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GOD_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("NothingPhase", getBossPhase());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_BOSS_PHASE, Math.max(1, Math.min(3, tag.getInt("NothingPhase"))));
    }
}
