package com.theunseen.entity;

import com.theunseen.config.ModConfig;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Random;

/**
 * The Mimic — deceptive entity mimicking familiar silhouettes and Minecraft sounds
 * (chest creak, wooden door, footsteps, mining taps) to lure isolated players.
 * STRICT PRIVACY: never records, caches, or replays user microphone audio.
 */
public class MimicEntity extends MonsterEntity {

    public static final int STATE_OBSERVE = 0;
    public static final int STATE_LURE = 1;
    public static final int STATE_IMPERSONATE = 2;
    public static final int STATE_REVEAL_CHASE = 3;
    public static final int STATE_RETREAT = 4;

    private static final DataParameter<Integer> DATA_STATE =
            EntityDataManager.defineId(MimicEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_REVEALED =
            EntityDataManager.defineId(MimicEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> DATA_REVEAL_PROGRESS =
            EntityDataManager.defineId(MimicEntity.class, DataSerializers.INT); // 0..20
    private static final DataParameter<Integer> DATA_ATTACK_TICKS =
            EntityDataManager.defineId(MimicEntity.class, DataSerializers.INT);

    // Client-side smooth animation weights (zero allocation)
    public float animRevealBlend = 0.0F;
    public float animAttackBlend = 0.0F;
    public float animTwitchBlend = 0.0F;

    private int lureCooldown = 90;
    private int attackCooldown = 0;
    private int retreatTicks = 0;
    private int lifeWithoutTarget = 0;

    public MimicEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 28;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55D);
    }

    public static boolean canNaturalSpawn(EntityType<MimicEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld sw = (ServerWorld) world;
        if (!ModGameRules.canUnseenSpawn(sw) || !ModConfig.isDimensionAllowed(sw.dimension().location())) {
            return false;
        }
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(sw);
        if (effectiveDay < 11 && !ModConfig.isFastMode()) {
            return false;
        }
        return checkMonsterSpawnRules(type, world, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new MimicDeceptionAndChaseGoal(this));
        this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.65D));
        this.goalSelector.addGoal(3, new LookAtGoal(this, PlayerEntity.class, 24.0F));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_OBSERVE);
        this.entityData.define(DATA_REVEALED, false);
        this.entityData.define(DATA_REVEAL_PROGRESS, 0);
        this.entityData.define(DATA_ATTACK_TICKS, 0);
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.entityData.set(DATA_STATE, MathHelper.clamp(state, STATE_OBSERVE, STATE_RETREAT));
    }

    public boolean isRevealed() {
        return this.entityData.get(DATA_REVEALED);
    }

    public int getRevealProgress() {
        return this.entityData.get(DATA_REVEAL_PROGRESS);
    }

    public int getAttackTicks() {
        return this.entityData.get(DATA_ATTACK_TICKS);
    }

    public void triggerReveal(@Nullable ServerPlayerEntity target) {
        if (!this.isRevealed()) {
            this.entityData.set(DATA_REVEALED, true);
            this.setState(STATE_REVEAL_CHASE);
            this.level.playSound(null, this.getX(), this.getY() + 1.4D, this.getZ(),
                    ModSounds.MIMIC_REVEAL.get(), SoundCategory.HOSTILE, 2.2F, 0.9F);
            if (this.level instanceof ServerWorld) {
                ((ServerWorld) this.level).sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX(), this.getY() + 1.0D, this.getZ(),
                        18, 0.45D, 0.8D, 0.45D, 0.04D
                );
            }
            if (target != null) {
                this.setTarget(target);
                SanityManager.adjustSanity(target, -6.0F);
            }
        }
    }

    public void triggerRetreat(int ticks) {
        this.retreatTicks = Math.max(this.retreatTicks, ticks);
        this.setState(STATE_RETREAT);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            float targetReveal = this.getRevealProgress() / 20.0F;
            this.animRevealBlend = MathHelper.lerp(0.22F, this.animRevealBlend, targetReveal);
            this.animAttackBlend = MathHelper.lerp(0.32F, this.animAttackBlend, (this.getAttackTicks() > 0) ? 1.0F : 0.0F);
            float twitchTarget = (this.isRevealed() && (this.tickCount % 37 < 4)) ? 1.0F : 0.0F;
            this.animTwitchBlend = MathHelper.lerp(0.35F, this.animTwitchBlend, twitchTarget);
            return;
        }

        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.lureCooldown > 0) this.lureCooldown--;
        if (this.getAttackTicks() > 0) this.entityData.set(DATA_ATTACK_TICKS, this.getAttackTicks() - 1);

        int prog = this.getRevealProgress();
        if (this.isRevealed() && prog < 20) {
            this.entityData.set(DATA_REVEAL_PROGRESS, prog + 1);
        } else if (!this.isRevealed() && prog > 0) {
            this.entityData.set(DATA_REVEAL_PROGRESS, prog - 1);
        }

        if (this.retreatTicks > 0) {
            this.retreatTicks--;
            if (this.retreatTicks == 0 && this.getState() == STATE_RETREAT) {
                this.setState(STATE_OBSERVE);
                this.entityData.set(DATA_REVEALED, false);
            }
        }

        // Play deceptive familiar vanilla sounds while disguised to lure player
        if (!this.isRevealed() && this.lureCooldown <= 0 && this.level instanceof ServerWorld) {
            PlayerEntity near = this.level.getNearestPlayer(this, 30.0D);
            if (near instanceof ServerPlayerEntity && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) near)) {
                playDeceptiveSound();
                this.setState(STATE_LURE);
                this.lureCooldown = 95 + this.random.nextInt(85);
            } else {
                this.lureCooldown = 60;
            }
        }

        if (this.tickCount % 40 == 0) {
            if (this.level.getNearestPlayer(this, 68.0D) == null) {
                this.lifeWithoutTarget += 40;
                if (this.lifeWithoutTarget > 1800) {
                    this.remove();
                }
            } else {
                this.lifeWithoutTarget = 0;
            }
        }
    }

    private void playDeceptiveSound() {
        SoundEvent chosen;
        int roll = this.random.nextInt(5);
        switch (roll) {
            case 0:
                chosen = SoundEvents.CHEST_OPEN;
                break;
            case 1:
                chosen = SoundEvents.WOODEN_DOOR_OPEN;
                break;
            case 2:
                chosen = SoundEvents.STONE_BREAK;
                break;
            case 3:
                chosen = SoundEvents.GRASS_STEP;
                break;
            default:
                chosen = ModSounds.MIMIC_LURE.get();
                break;
        }
        this.level.playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(),
                chosen, SoundCategory.BLOCKS, 1.05F, 0.88F + this.random.nextFloat() * 0.24F);
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        this.entityData.set(DATA_ATTACK_TICKS, 14);
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean ok = entity.hurt(ModDamageSources.mimicDeception(this), dmg);
        if (ok && entity instanceof ServerPlayerEntity) {
            SanityManager.adjustSanity((ServerPlayerEntity) entity, -5.0F);
        }
        return ok;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!Float.isFinite(amount) || amount <= 0.0F) {
            return false;
        }
        if (!this.level.isClientSide && source.getEntity() instanceof ServerPlayerEntity) {
            this.triggerReveal((ServerPlayerEntity) source.getEntity());
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (!this.level.isClientSide && this.deathTime == 1) {
            this.level.playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(),
                    ModSounds.MIMIC_DEATH.get(), SoundCategory.HOSTILE, 2.0F, 0.90F);
        }
        if (this.level.isClientSide) {
            for (int i = 0; i < 4; i++) {
                this.level.addParticle(ModParticles.SHADOW_SMOKE.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.6D,
                        this.getY() + 0.9D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.6D,
                        0.0D, 0.05D, 0.0D);
            }
        }
        if (this.deathTime >= 22) {
            this.remove(false);
        }
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean isGlowing() {
        return false;
    }

    @Override
    public void setGlowing(boolean glowing) {
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vector3d motionMultiplier) {
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean startRiding(Entity entityIn, boolean force) {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target instanceof PlayerEntity && super.canAttack(target);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isRevealed() ? ModSounds.MIMIC_LURE.get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MIMIC_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MIMIC_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MimicState", this.getState());
        tag.putBoolean("Revealed", this.isRevealed());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MimicState")) {
            this.setState(tag.getInt("MimicState"));
        }
        if (tag.contains("Revealed")) {
            boolean rev = tag.getBoolean("Revealed");
            this.entityData.set(DATA_REVEALED, rev);
            this.entityData.set(DATA_REVEAL_PROGRESS, rev ? 20 : 0);
        }
    }

    private static final class MimicDeceptionAndChaseGoal extends Goal {
        private final MimicEntity mimic;
        private int pathTimer = 0;

        private MimicDeceptionAndChaseGoal(MimicEntity mimic) {
            this.mimic = mimic;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.mimic.getState() == STATE_RETREAT) {
                return false;
            }
            PlayerEntity near = this.mimic.level.getNearestPlayer(this.mimic, 28.0D);
            return near instanceof ServerPlayerEntity && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) near);
        }

        @Override
        public void tick() {
            PlayerEntity near = this.mimic.level.getNearestPlayer(this.mimic, 30.0D);
            if (!(near instanceof ServerPlayerEntity) || !HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) near)) {
                return;
            }
            ServerPlayerEntity sp = (ServerPlayerEntity) near;
            this.mimic.getLookControl().setLookAt(sp, 25.0F, 25.0F);
            double dSq = this.mimic.distanceToSqr(sp);

            if (!this.mimic.isRevealed()) {
                // Reveal when player approaches closely (< 8 blocks)
                if (dSq <= 64.0D) {
                    this.mimic.triggerReveal(sp);
                } else {
                    // Stay eerily still mimicking an idle player silhouette, occasionally sidestepping
                    this.mimic.setState(STATE_IMPERSONATE);
                    this.mimic.getNavigation().stop();
                }
                return;
            }

            if (--this.pathTimer <= 0) {
                this.pathTimer = 6;
                this.mimic.getNavigation().moveTo(sp, 1.24D);
            }
            if (dSq <= 2.3D * 2.3D && this.mimic.attackCooldown <= 0 && this.mimic.canSee(sp)) {
                this.mimic.doHurtTarget(sp);
                this.mimic.attackCooldown = 24;
            }
        }
    }
}
