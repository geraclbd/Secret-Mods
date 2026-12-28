package com.theunseen.entity.ai;

import com.theunseen.config.HorrorDifficulty;
import com.theunseen.config.ModConfig;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModGameRules;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.item.minecart.AbstractMinecartEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Shared foundation for all 12 Advanced Entity Expansion monsters.
 * Provides: 10-state HorrorAIState FSM sync, distance-scaled AI tick throttling,
 * visual raycast gaze checks (through glass), cover/light queries, anti-cheese guards,
 * smooth client animation blend state (zero allocs), and full NBT persistence.
 */
public abstract class AbstractAdvancedHorrorEntity extends MonsterEntity {

    private static final DataParameter<Integer> DATA_AI_STATE =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ALERT_LEVEL =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ACTION_TICKS =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_TRANSFORM_TICKS =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPECIAL_FLAG =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPAWN_TICKS =
            EntityDataManager.defineId(AbstractAdvancedHorrorEntity.class, DataSerializers.INT);

    // Client-side smooth blend channels (zero heap allocations in setupAnim)
    public float animWalkBlend = 0.0F;
    public float animRunBlend = 0.0F;
    public float animStalkBlend = 0.0F;
    public float animAttackBlend = 0.0F;
    public float animHurtBlend = 0.0F;
    public float animTransformBlend = 0.0F;
    public float animSpecialBlend = 0.0F;
    public float animSpawnBlend = 1.0F;
    public float animObservedBlend = 0.0F;

    protected int stateTimer = 0;
    protected int attackCooldown = 0;
    protected int abilityCooldown = 0;
    protected int idleDespawnTicks = 0;
    protected boolean wasObservedLastCheck = false;
    protected int observedTicks = 0;
    @Nullable
    protected BlockPos lastHeardPos = null;
    protected int lastHeardTicks = 0;

    protected AbstractAdvancedHorrorEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public abstract String getHorrorId();

    protected int getMinSpawnDay() {
        return 4;
    }

    protected int getMaxDespawnIdleTicks() {
        return 20 * 120;
    }

    protected boolean requiresUndergroundSpawn() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_AI_STATE, HorrorAIState.DORMANT.id);
        this.entityData.define(DATA_ALERT_LEVEL, 0);
        this.entityData.define(DATA_ACTION_TICKS, 0);
        this.entityData.define(DATA_TRANSFORM_TICKS, 0);
        this.entityData.define(DATA_SPECIAL_FLAG, 0);
        this.entityData.define(DATA_SPAWN_TICKS, 24);
    }

    public HorrorAIState getAIState() {
        return HorrorAIState.fromId(this.entityData.get(DATA_AI_STATE));
    }

    public void setAIState(HorrorAIState state) {
        if (state == null) {
            state = HorrorAIState.DORMANT;
        }
        if (this.entityData.get(DATA_AI_STATE) != state.id) {
            this.entityData.set(DATA_AI_STATE, state.id);
            this.stateTimer = 0;
        }
    }

    public int getAlertLevel() {
        return this.entityData.get(DATA_ALERT_LEVEL);
    }

    public void setAlertLevel(int alert) {
        this.entityData.set(DATA_ALERT_LEVEL, MathHelper.clamp(alert, 0, 100));
    }

    public int getActionTicks() {
        return this.entityData.get(DATA_ACTION_TICKS);
    }

    public void triggerActionTicks(int ticks) {
        this.entityData.set(DATA_ACTION_TICKS, Math.max(0, Math.min(200, ticks)));
    }

    public int getTransformTicks() {
        return this.entityData.get(DATA_TRANSFORM_TICKS);
    }

    public void setTransformTicks(int ticks) {
        this.entityData.set(DATA_TRANSFORM_TICKS, MathHelper.clamp(ticks, 0, 100));
    }

    public int getSpecialFlag() {
        return this.entityData.get(DATA_SPECIAL_FLAG);
    }

    public void setSpecialFlag(int flag) {
        this.entityData.set(DATA_SPECIAL_FLAG, flag);
    }

    public int getSpawnTicks() {
        return this.entityData.get(DATA_SPAWN_TICKS);
    }

    public HorrorDifficulty getHorrorDifficulty() {
        return HorrorDifficulty.current();
    }

    public void onNoiseHeard(BlockPos sourcePos, float loudness) {
        if (this.level.isClientSide || sourcePos == null || !Float.isFinite(loudness)) {
            return;
        }
        float effectiveRange = (18.0F + loudness * 24.0F) * getHorrorDifficulty().hearingRadiusMultiplier;
        if (this.blockPosition().distSqr(sourcePos) <= (effectiveRange * effectiveRange)) {
            this.lastHeardPos = sourcePos.immutable();
            this.lastHeardTicks = 180;
            setAlertLevel(getAlertLevel() + Math.round(loudness * 35.0F));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            updateClientAnimationBlends();
            return;
        }

        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.abilityCooldown > 0) this.abilityCooldown--;
        if (this.lastHeardTicks > 0) {
            this.lastHeardTicks--;
            if (this.lastHeardTicks == 0) {
                this.lastHeardPos = null;
            }
        }
        int act = this.entityData.get(DATA_ACTION_TICKS);
        if (act > 0) this.entityData.set(DATA_ACTION_TICKS, act - 1);
        int sp = this.entityData.get(DATA_SPAWN_TICKS);
        if (sp > 0) this.entityData.set(DATA_SPAWN_TICKS, sp - 1);

        this.stateTimer++;

        // Distance-scaled AI tick throttling (1t <16m, 4t 16..48m, 10t >48m)
        PlayerEntity nearest = this.level.getNearestPlayer(this, 160.0D);
        int interval = 10;
        if (nearest != null) {
            double distSq = this.distanceToSqr(nearest);
            if (distSq <= 256.0D) {
                interval = 1;
            } else if (distSq <= 2304.0D) {
                interval = 4;
            }
            this.idleDespawnTicks = 0;
        } else {
            this.idleDespawnTicks++;
            if (shouldAutoDespawnWhenIdle() && this.idleDespawnTicks > getMaxDespawnIdleTicks()) {
                this.remove();
                return;
            }
        }

        if ((this.tickCount % interval) == 0) {
            onThrottledServerTick(interval, nearest);
        }
    }

    protected boolean shouldAutoDespawnWhenIdle() {
        return !this.isPersistenceRequired();
    }

    protected void onThrottledServerTick(int intervalTicks, @Nullable PlayerEntity nearest) {
        if (nearest instanceof ServerPlayerEntity && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) nearest)) {
            boolean looked = isPlayerLookingAtMe((ServerPlayerEntity) nearest, 48.0D, 0.90D);
            this.wasObservedLastCheck = looked;
            if (looked) {
                this.observedTicks += intervalTicks;
            } else {
                this.observedTicks = Math.max(0, this.observedTicks - intervalTicks * 2);
            }
        } else {
            this.wasObservedLastCheck = false;
            this.observedTicks = 0;
        }
    }

    protected void updateClientAnimationBlends() {
        Vector3d dm = this.getDeltaMovement();
        double hSq = dm.x * dm.x + dm.z * dm.z;
        HorrorAIState st = getAIState();
        this.animWalkBlend = MathHelper.lerp(0.20F, this.animWalkBlend, (hSq > 0.0006D && st != HorrorAIState.HUNTING) ? 1.0F : 0.0F);
        this.animRunBlend = MathHelper.lerp(0.24F, this.animRunBlend, (hSq > 0.008D || st == HorrorAIState.HUNTING) ? 1.0F : 0.0F);
        this.animStalkBlend = MathHelper.lerp(0.18F, this.animStalkBlend, (st == HorrorAIState.STALKING || st == HorrorAIState.OBSERVING) ? 1.0F : 0.0F);
        this.animAttackBlend = MathHelper.lerp(0.35F, this.animAttackBlend, (getActionTicks() > 0 || st == HorrorAIState.ATTACKING) ? 1.0F : 0.0F);
        this.animHurtBlend = MathHelper.lerp(0.30F, this.animHurtBlend, (this.hurtTime > 0) ? 1.0F : 0.0F);
        this.animTransformBlend = MathHelper.lerp(0.16F, this.animTransformBlend, MathHelper.clamp(getTransformTicks() / 100.0F, 0.0F, 1.0F));
        this.animSpecialBlend = MathHelper.lerp(0.20F, this.animSpecialBlend, (getSpecialFlag() != 0) ? 1.0F : 0.0F);
        this.animSpawnBlend = MathHelper.lerp(0.14F, this.animSpawnBlend, (getSpawnTicks() > 0) ? (getSpawnTicks() / 24.0F) : 0.0F);
        this.animObservedBlend = MathHelper.lerp(0.15F, this.animObservedBlend, (st == HorrorAIState.OBSERVING || st == HorrorAIState.HIDING) ? 1.0F : 0.0F);
    }

    /**
     * Checks if player is looking directly at this entity through transparent blocks such as glass.
     */
    public boolean isPlayerLookingAtMe(PlayerEntity player, double maxDist, double minDot) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        Vector3d eyePos = player.getEyePosition(1.0F);
        Vector3d targetPos = this.position().add(0.0D, this.getBbHeight() * 0.65D, 0.0D);
        Vector3d toEntity = targetPos.subtract(eyePos);
        double distSq = toEntity.lengthSqr();
        if (distSq > maxDist * maxDist || distSq < 0.001D) {
            return false;
        }
        Vector3d look = player.getViewVector(1.0F).normalize();
        double dot = look.dot(toEntity.normalize());
        if (dot < minDot) {
            return false;
        }
        RayTraceResult hit = this.level.clip(new RayTraceContext(
                eyePos, targetPos, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, player
        ));
        return hit.getType() == RayTraceResult.Type.MISS;
    }

    public int analyzeLocalLight() {
        BlockPos pos = this.blockPosition();
        int blockLight = this.level.getBrightness(LightType.BLOCK, pos);
        int skyLight = this.level.getBrightness(LightType.SKY, pos) - this.level.getSkyDarken();
        return Math.max(blockLight, Math.max(0, skyLight));
    }

    @Nullable
    public BlockPos findNearbyCoverPos(PlayerEntity threat, int radius) {
        if (threat == null || this.level.isClientSide) {
            return null;
        }
        BlockPos origin = this.blockPosition();
        Random rng = this.random;
        for (int attempt = 0; attempt < 12; attempt++) {
            int dx = rng.nextInt(radius * 2 + 1) - radius;
            int dz = rng.nextInt(radius * 2 + 1) - radius;
            BlockPos cand = origin.offset(dx, 0, dz);
            if (!this.level.isLoaded(cand)) {
                continue;
            }
            if (this.level.isEmptyBlock(cand) && this.level.isEmptyBlock(cand.above())
                    && this.level.getBlockState(cand.below()).getMaterial().isSolid()) {
                RayTraceResult hit = this.level.clip(new RayTraceContext(
                        threat.getEyePosition(1.0F),
                        new Vector3d(cand.getX() + 0.5D, cand.getY() + 1.2D, cand.getZ() + 0.5D),
                        RayTraceContext.BlockMode.COLLIDER,
                        RayTraceContext.FluidMode.NONE,
                        threat
                ));
                if (hit.getType() == RayTraceResult.Type.BLOCK) {
                    return cand;
                }
            }
        }
        return null;
    }

    public static boolean checkAdvancedSpawnRules(EntityType<? extends AbstractAdvancedHorrorEntity> type,
                                                  IServerWorld world, SpawnReason reason,
                                                  BlockPos pos, Random random,
                                                  int minDay, boolean undergroundOnly) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld sw = (ServerWorld) world;
        if (!ModGameRules.canUnseenSpawn(sw) || !ModConfig.isDimensionAllowed(sw.dimension().location())) {
            return false;
        }
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(sw);
        if (effectiveDay < minDay && !ModConfig.isFastMode()) {
            return false;
        }
        if (undergroundOnly && pos.getY() > 60 && sw.canSeeSky(pos)) {
            return false;
        }
        return checkMonsterSpawnRules(type, world, reason, pos, random);
    }

    // Anti-cheese & environmental stability
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean canRide(Entity entityIn) {
        if (entityIn instanceof BoatEntity || entityIn instanceof AbstractMinecartEntity) {
            return false;
        }
        return super.canRide(entityIn);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vector3d motionMultiplier) {
        if (state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH)) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == DamageSource.IN_WALL || source == DamageSource.CRAMMING || source == DamageSource.SWEET_BERRY_BUSH) {
            return false;
        }
        if (source.getEntity() instanceof LivingEntity && !this.level.isClientSide) {
            setAlertLevel(100);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HorrorAIState", getAIState().id);
        tag.putInt("HorrorAlert", getAlertLevel());
        tag.putInt("HorrorStateTimer", this.stateTimer);
        tag.putInt("HorrorTransform", getTransformTicks());
        tag.putInt("HorrorSpecialFlag", getSpecialFlag());
        tag.putInt("HorrorIdleDespawn", this.idleDespawnTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HorrorAIState")) {
            setAIState(HorrorAIState.fromId(tag.getInt("HorrorAIState")));
        }
        if (tag.contains("HorrorAlert")) {
            setAlertLevel(tag.getInt("HorrorAlert"));
        }
        if (tag.contains("HorrorStateTimer")) {
            this.stateTimer = Math.max(0, tag.getInt("HorrorStateTimer"));
        }
        if (tag.contains("HorrorTransform")) {
            setTransformTicks(tag.getInt("HorrorTransform"));
        }
        if (tag.contains("HorrorSpecialFlag")) {
            setSpecialFlag(tag.getInt("HorrorSpecialFlag"));
        }
        if (tag.contains("HorrorIdleDespawn")) {
            this.idleDespawnTicks = Math.max(0, tag.getInt("HorrorIdleDespawn"));
        }
    }
}
