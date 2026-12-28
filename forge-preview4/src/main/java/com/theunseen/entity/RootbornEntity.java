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
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * THE ROOTBORN — forest mimic creature (~3.5 blocks tall).
 * Signature Mechanic: "The Moving Forest" — freezes in disguised tree pose when observed,
 * repositions silently when player looks away, and sends temporary shadow-tree illusions
 * without ever destroying or moving real trees.
 */
public class RootbornEntity extends AbstractAdvancedHorrorEntity {

    private int moveForestCooldown = 0;

    public RootbornEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 28;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 88.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.80D);
    }

    public static boolean canNaturalSpawn(EntityType<RootbornEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return checkAdvancedSpawnRules(type, world, reason, pos, random, 11, false);
    }

    @Override
    public String getHorrorId() {
        return "rootborn";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
    }

    @Override
    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        super.onThrottledServerTick(intervalTicks, nearest);
        if (this.moveForestCooldown > 0) this.moveForestCooldown -= intervalTicks;

        if (!(nearest instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            setAIState(HorrorAIState.HIDING);
            setSpecialFlag(1); // tree disguise pose
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) nearest;
        double dist = this.distanceTo(target);

        if (this.wasObservedLastCheck && dist > 6.5D) {
            // Frozen disguised tree silhouette!
            this.getNavigation().stop();
            setAIState(HorrorAIState.HIDING);
            setSpecialFlag(1);
            return;
        }

        // Unobserved or close: wake from bark pose!
        setSpecialFlag(0);

        if (dist > 14.0D && this.abilityCooldown <= 0 && !this.wasObservedLastCheck) {
            this.abilityCooldown = 180;
            spawnShadowTreeIllusions(target);
            // Quietly shift closer between trees
            Vector3d dir = target.position().subtract(this.position()).normalize();
            int nx = (int) Math.floor(this.getX() + dir.x * 6.0D);
            int nz = (int) Math.floor(this.getZ() + dir.z * 6.0D);
            int ny = this.level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, nx, nz);
            if (this.level.isLoaded(new BlockPos(nx, ny, nz))) {
                this.moveTo(nx + 0.5D, ny, nz + 0.5D, this.yRot, 0.0F);
                this.level.playSound(null, nx + 0.5D, ny + 1.0D, nz + 0.5D,
                        ModSounds.ROOTBORN_SNAP.get(), SoundCategory.HOSTILE, 1.35F, 0.78F);
            }
            setAIState(HorrorAIState.STALKING);
            return;
        }

        setAIState(HorrorAIState.HUNTING);
        this.getNavigation().moveTo(target, 1.18D);
        if (dist <= 2.6D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(16);
            this.attackCooldown = 28;
            target.hurt(ModDamageSources.rootbornSnare(this), 9.0F);
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 55, 2, false, true));
            SanityManager.adjustSanity(target, -6.5F);
            this.level.playSound(null, this.getX(), this.getY() + 1.6D, this.getZ(),
                    ModSounds.ROOTBORN_SNAP.get(), SoundCategory.HOSTILE, 1.5F, 0.72F);
        }
    }

    private void spawnShadowTreeIllusions(ServerPlayerEntity player) {
        List<WorldIllusionPacket.Entry> entries = new ArrayList<WorldIllusionPacket.Entry>(4);
        for (int i = 0; i < 4; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double d = 16.0D + this.random.nextDouble() * 14.0D;
            int tx = (int) Math.floor(player.getX() + Math.cos(ang) * d);
            int tz = (int) Math.floor(player.getZ() + Math.sin(ang) * d);
            int ty = this.level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz);
            entries.add(new WorldIllusionPacket.Entry(new BlockPos(tx, ty, tz), i, 20 * 18));
        }
        ModNetworking.sendToPlayer(player, new WorldIllusionPacket(WorldIllusionPacket.ILLUSION_SHADOW_TREES, entries));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ROOTBORN_CREAK.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ROOTBORN_SNAP.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ROOTBORN_SNAP.get();
    }
}
