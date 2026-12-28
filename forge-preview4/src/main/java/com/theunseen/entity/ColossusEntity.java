package com.theunseen.entity;

import com.theunseen.config.ModConfig;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.horror.HorrorEventHandler;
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
 * THE COLOSSUS — distant horizon titan (~40 blocks rendered height via 3.0x renderer scale).
 * Signature Mechanic: "Something Beyond the Forest" — moves slowly across ALREADY-LOADED
 * chunks, emits deep horn + heavy footstep tremors. ZERO chunk forcing, ZERO block destruction.
 */
public class ColossusEntity extends AbstractAdvancedHorrorEntity {

    private int stepCounter = 0;

    public ColossusEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 0;
        this.noCulling = true;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.14D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 160.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public static boolean canNaturalSpawn(EntityType<ColossusEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return false; // Controlled strictly by Director/Chronicle/Synergy horizon events
    }

    @Override
    public String getHorrorId() {
        return "colossus";
    }

    @Override
    protected int getMaxDespawnIdleTicks() {
        return 20 * 90;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
        }
        return false; // Unkillable distant omen
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        setAIState(HorrorAIState.OBSERVING);

        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;

        // Walk tangentially across the horizon ONLY in already-loaded chunks
        double dx = this.getX() - target.getX();
        double dz = this.getZ() - target.getZ();
        double dist = Math.max(1.0D, Math.hypot(dx, dz));
        double tx = -dz / dist;
        double tz = dx / dist;
        BlockPos nextPos = new BlockPos(this.getX() + tx * 2.0D, this.getY(), this.getZ() + tz * 2.0D);
        if (this.level.isLoaded(nextPos)) {
            Vector3d step = new Vector3d(tx * 0.06D, 0.0D, tz * 0.06D);
            this.setDeltaMovement(step.x, this.getDeltaMovement().y, step.z);
            this.yRot = (float) (Math.atan2(tz, tx) * (180.0D / Math.PI)) - 90.0F;
        }

        this.stepCounter += intervalTicks;
        if (this.stepCounter >= 90) {
            this.stepCounter = 0;
            this.level.playSound(null, this.getX(), this.getY() + 6.0D, this.getZ(),
                    ModSounds.COLOSSUS_STEP.get(), SoundCategory.AMBIENT, 3.2F, 0.65F);
            if (!ModConfig.isCameraShakeDisabled() && dist < 145.0D) {
                float strength = (float) Math.max(0.08D, Math.min(0.45D, (145.0D - dist) / 145.0D));
                ModNetworking.sendCinematicCue(target, CinematicCuePacket.CUE_COLOSSUS_TREMOR, 24, strength, 0);
            }
        }

        if (this.tickCount == 12) {
            this.level.playSound(null, this.getX(), this.getY() + 10.0D, this.getZ(),
                    ModSounds.COLOSSUS_HORN.get(), SoundCategory.AMBIENT, 4.0F, 0.62F);
        }

        if (this.tickCount > 20 * 95) {
            this.remove();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.COLOSSUS_HORN.get();
    }
}
