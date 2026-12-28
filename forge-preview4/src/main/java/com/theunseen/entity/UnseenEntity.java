package com.theunseen.entity;

import com.theunseen.block.ReinforcedRunicDoorBlock;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ISeeYouTracker;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.init.ModBiomeTags;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.ForcedLookPacket;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.pathfinding.Path;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class UnseenEntity extends MonsterEntity {

    public static final int MODE_STALKING = 0;
    public static final int MODE_CHASE_ISEEYOU = 1;
    public static final int MODE_HALLUCINATION = 2;
    public static final int MODE_AGGRESSIVE_DAY15 = 3;
    public static final int MODE_BOSS_MINION = 4;
    public static final int MODE_CREEPING = 5;

    public static final int AI_IDLE = 0;
    public static final int AI_OBSERVE = 1;
    public static final int AI_STALK = 2;
    public static final int AI_INVESTIGATE = 3;
    public static final int AI_CHASE = 4;
    public static final int AI_RETREAT = 5;

    private static final int MAX_STALK_LIFETIME_TICKS = 20 * 90;
    private static final int MAX_AGGRESSIVE_LIFETIME_TICKS = 20 * 35;
    private static final int MAX_HALLUCINATION_LIFETIME_TICKS = 20 * 12;
    private static final int MAX_IDLE_DESPAWN_TICKS = 3600;
    private static final int MAX_CUSTOM_DEATH_TICKS = 24;
    private static final EntitySize CROUCHING_SIZE = EntitySize.scalable(0.6F, 1.85F);

    private static final DataParameter<Integer> DATA_MODE =
            EntityDataManager.defineId(UnseenEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_AI_STATE =
            EntityDataManager.defineId(UnseenEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ATTACK_ANIM_TICKS =
            EntityDataManager.defineId(UnseenEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPAWN_ANIM_TICKS =
            EntityDataManager.defineId(UnseenEntity.class, DataSerializers.INT);

    private static final UUID SPRINT_SPEED_UUID =
            UUID.fromString("9e7c5a14-2b4d-4f6a-8c31-6d7b1e2a9034");

    private static final AttributeModifier SPRINT_SPEED_MODIFIER =
            new AttributeModifier(
                    SPRINT_SPEED_UUID,
                    "Unseen sprint boost",
                    0.22D,
                    AttributeModifier.Operation.ADDITION
            );

    @Nullable
    private UUID targetPlayerId;
    private int lifeTicks;
    private int customMaxLifeTicks = -1;
    private int glassBreakCooldown = 0;
    private int unseenStareTicks = 0;
    private int notStaredTicks = 0;
    private int creepTorchCooldown = 0;
    private int stalkSnuffCooldown = 50;
    private int unreachableTicks = 0;
    private int antiPillarCooldown = 0;
    private int noTargetIdleTicks = 0;
    private boolean chaseFrozen = false;
    private boolean passiveObserveOnly = false;
    private int squeezeHoldTicks = 0;
    private int teleportLockTicks = 0;
    @Nullable
    private BlockPos investigatePos;
    private int investigateTicks = 0;
    @Nullable
    private Vector3d retreatOrigin;
    private int retreatTicks = 0;
    private int retreatCooldown = 0;

    // Client-side zero-allocation smooth animation blend weights
    public float animSprintBlend = 0.0F;
    public float animCreepBlend = 0.0F;
    public float animCrouchBlend = 0.0F;
    public float animInvestigateBlend = 0.0F;
    public float animRetreatBlend = 0.0F;
    public float animAttackBlend = 0.0F;
    public float animHurtBlend = 0.0F;

    public void applyTeleportLock(int ticks) {
        if (!this.level.isClientSide && ticks > 0) {
            this.teleportLockTicks = Math.max(this.teleportLockTicks, Math.min(200, ticks));
        }
    }

    public boolean isTeleportLocked() {
        return this.teleportLockTicks > 0;
    }

    public UnseenEntity(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
        this.xpReward = 0;
        this.maxUpStep = 1.0F;

        if (this.getNavigation() instanceof GroundPathNavigator) {
            GroundPathNavigator groundNavigator = (GroundPathNavigator) this.getNavigation();
            groundNavigator.setCanOpenDoors(true);
            if (groundNavigator.getNodeEvaluator() != null) {
                groundNavigator.getNodeEvaluator().setCanPassDoors(true);
            }
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MODE, MODE_STALKING);
        this.entityData.define(DATA_AI_STATE, AI_IDLE);
        this.entityData.define(DATA_ATTACK_ANIM_TICKS, 0);
        this.entityData.define(DATA_SPAWN_ANIM_TICKS, 20);
    }

    public int getAiState() {
        return this.entityData.get(DATA_AI_STATE);
    }

    private void setAiState(int state) {
        if (this.entityData.get(DATA_AI_STATE) != state) {
            this.entityData.set(DATA_AI_STATE, state);
        }
    }

    public int getAttackAnimTicks() {
        return this.entityData.get(DATA_ATTACK_ANIM_TICKS);
    }

    public int getSpawnAnimTicks() {
        return this.entityData.get(DATA_SPAWN_ANIM_TICKS);
    }

    public void triggerInvestigate(BlockPos pos) {
        if (this.level.isClientSide || !this.isAlive() || pos == null) {
            return;
        }
        if (this.isAggressiveMode() || this.isISeeYouChaseMode() || this.isHallucinationMode() || this.retreatTicks > 0) {
            return;
        }
        this.investigatePos = pos.immutable();
        this.investigateTicks = 110;
        this.setAiState(AI_INVESTIGATE);
    }

    public void triggerRetreat(Vector3d threatPos, int ticks) {
        if (this.level.isClientSide || !this.isAlive() || threatPos == null) {
            return;
        }
        if (this.isISeeYouChaseMode() || this.retreatCooldown > 0) {
            return;
        }
        this.retreatOrigin = threatPos;
        this.retreatTicks = Math.max(20, Math.min(120, ticks));
        this.investigateTicks = 0;
        this.setTarget(null);
        this.setAiState(AI_RETREAT);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_MODE.equals(key)) {
            boolean chasing = this.isISeeYouChaseMode();
            this.noPhysics = chasing;
            this.setNoGravity(chasing);
        }
    }

    public void setChaseFrozen(boolean frozen) {
        this.chaseFrozen = frozen;
    }

    public void setPassiveObserveOnly(boolean passive) {
        this.passiveObserveOnly = passive;
    }

    public boolean isPassiveObserveOnly() {
        return this.passiveObserveOnly;
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        return (pose == Pose.CROUCHING) ? CROUCHING_SIZE : super.getDimensions(pose);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        return (pose == Pose.CROUCHING) ? 1.52F : 2.32F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new UnseenBreakDoorGoal(this));
        this.goalSelector.addGoal(2, new UnseenMeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(3, new StalkPlayerGoal(this));
    }

    public int getMode() {
        return this.entityData.get(DATA_MODE);
    }

    public boolean isStalkingMode() {
        return this.getMode() == MODE_STALKING;
    }

    public boolean isCreepingMode() {
        return this.getMode() == MODE_CREEPING;
    }

    public boolean isISeeYouChaseMode() {
        return this.getMode() == MODE_CHASE_ISEEYOU;
    }

    public static boolean canNaturalSpawn(
            EntityType<UnseenEntity> type,
            IServerWorld world,
            SpawnReason reason,
            BlockPos pos,
            Random random
    ) {
        if (!MonsterEntity.checkMonsterSpawnRules(type, world, reason, pos, random)) {
            return false;
        }
        ServerWorld serverWorld = world.getLevel();
        if (serverWorld == null) {
            return false;
        }
        MinecraftServer server = serverWorld.getServer();
        ServerWorld overworld = (server != null) ? server.getLevel(World.OVERWORLD) : serverWorld;
        if (overworld == null) {
            return false;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.isCurseCleared() || data.isParkourActive()
                || !ModGameRules.canUnseenSpawn(overworld)
                || !ModConfig.isDimensionAllowed(serverWorld.dimension().location())
                || HorrorEventHandler.isInWorldSpawnProtection(serverWorld, pos)
                || !ModBiomeTags.canSpawnHorrors(serverWorld, pos)) {
            return false;
        }
        if (HorrorEventHandler.countActiveHorrorsNear(serverWorld, pos, 64.0D) >= ModConfig.getMaxHorrorsPerPlayer()) {
            return false;
        }
        long dayTime = overworld.getDayTime();
        if (HorrorEventHandler.getEffectiveProgressionDay(overworld) < 3) {
            return false;
        }
        long timeOfDay = dayTime % 24000L;
        boolean isNight = timeOfDay >= 12500L && timeOfDay <= 23500L;
        boolean isCave = pos.getY() < 54 && !serverWorld.canSeeSky(pos);
        if (!isNight && !isCave) {
            return false;
        }
        List<UnseenEntity> nearby = serverWorld.getEntitiesOfClass(
                UnseenEntity.class,
                new AxisAlignedBB(pos).inflate(80.0D),
                UnseenEntity::isAlive
        );
        return nearby.isEmpty();
    }

    public boolean isHallucinationMode() {
        return this.getMode() == MODE_HALLUCINATION;
    }

    public boolean isAggressiveMode() {
        int m = this.getMode();
        return m == MODE_AGGRESSIVE_DAY15 || m == MODE_BOSS_MINION;
    }

    public boolean isSprintingVisual() {
        int m = this.getMode();
        return m == MODE_CHASE_ISEEYOU || m == MODE_HALLUCINATION
                || m == MODE_AGGRESSIVE_DAY15 || m == MODE_BOSS_MINION;
    }

    public void setMode(int mode) {
        this.entityData.set(DATA_MODE, mode);
        this.noPhysics = (mode == MODE_CHASE_ISEEYOU);
        this.setNoGravity(mode == MODE_CHASE_ISEEYOU);

        ModifiableAttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            boolean boost = (mode == MODE_AGGRESSIVE_DAY15 || mode == MODE_HALLUCINATION || mode == MODE_BOSS_MINION);
            if (boost) {
                if (!speedAttr.hasModifier(SPRINT_SPEED_MODIFIER)) {
                    speedAttr.addTransientModifier(SPRINT_SPEED_MODIFIER);
                }
            } else {
                if (speedAttr.hasModifier(SPRINT_SPEED_MODIFIER)) {
                    speedAttr.removeModifier(SPRINT_SPEED_MODIFIER);
                }
            }
        }
    }

    public void setCustomMaxLifeTicks(int ticks) {
        this.customMaxLifeTicks = ticks;
    }

    public void setTargetPlayer(@Nullable PlayerEntity player) {
        this.targetPlayerId = (player != null) ? player.getUUID() : null;
        if (this.isAggressiveMode() && HorrorEventHandler.isValidHorrorTarget(player)) {
            this.setTarget(player);
        } else {
            this.setTarget(null);
        }
    }

    @Nullable
    public UUID getTargetPlayerId() {
        return this.targetPlayerId;
    }

    @Nullable
    public PlayerEntity resolveTrackedPlayer() {
        if (this.targetPlayerId != null) {
            PlayerEntity tracked = this.level.getPlayerByUUID(this.targetPlayerId);
            if (tracked != null && tracked.isAlive()) {
                return tracked;
            }
        }
        return this.level.getNearestPlayer(this, 72.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level.isClientSide) {
            int ai = this.getAiState();
            this.animSprintBlend = MathHelper.lerp(0.22F, this.animSprintBlend, (this.isSprintingVisual() && ai != AI_RETREAT) ? 1.0F : 0.0F);
            this.animCreepBlend = MathHelper.lerp(0.22F, this.animCreepBlend, (this.isCreepingMode() && ai != AI_RETREAT) ? 1.0F : 0.0F);
            this.animCrouchBlend = MathHelper.lerp(0.24F, this.animCrouchBlend, (this.getPose() == Pose.CROUCHING) ? 1.0F : 0.0F);
            this.animInvestigateBlend = MathHelper.lerp(0.20F, this.animInvestigateBlend, (ai == AI_INVESTIGATE) ? 1.0F : 0.0F);
            this.animRetreatBlend = MathHelper.lerp(0.26F, this.animRetreatBlend, (ai == AI_RETREAT) ? 1.0F : 0.0F);
            this.animAttackBlend = MathHelper.lerp(0.35F, this.animAttackBlend, (this.getAttackAnimTicks() > 0) ? 1.0F : 0.0F);
            this.animHurtBlend = MathHelper.lerp(0.35F, this.animHurtBlend, (this.hurtTime > 0) ? 1.0F : 0.0F);
            return;
        }
        if (!this.isAlive()) {
            return;
        }

        int atkAnim = this.getAttackAnimTicks();
        if (atkAnim > 0) {
            this.entityData.set(DATA_ATTACK_ANIM_TICKS, atkAnim - 1);
        }
        int spnAnim = this.getSpawnAnimTicks();
        if (spnAnim > 0) {
            this.entityData.set(DATA_SPAWN_ANIM_TICKS, spnAnim - 1);
        }
        if (this.retreatCooldown > 0) {
            this.retreatCooldown--;
        }

        this.lifeTicks++;
        if (this.glassBreakCooldown > 0) {
            this.glassBreakCooldown--;
        }
        if (this.creepTorchCooldown > 0) {
            this.creepTorchCooldown--;
        }
        if (this.stalkSnuffCooldown > 0) {
            this.stalkSnuffCooldown--;
        }
        if (this.antiPillarCooldown > 0) {
            this.antiPillarCooldown--;
        }
        if (this.teleportLockTicks > 0) {
            this.teleportLockTicks--;
        }

        if (this.customMaxLifeTicks > 0 && this.lifeTicks >= this.customMaxLifeTicks) {
            this.vanishWithSmoke(false);
            return;
        }

        if (this.tickCount % 4 == 0) {
            this.updateSqueezingPose();
        }

        PlayerEntity tracked = this.resolveTrackedPlayer();
        int mode = this.getMode();

        // Explicit RETREAT state (triggered by Flashbang Lantern / Ward Totem)
        if (this.retreatTicks > 0 && this.retreatOrigin != null) {
            this.retreatTicks--;
            this.setAiState(AI_RETREAT);
            this.setTarget(null);
            double ax = this.getX() - this.retreatOrigin.x;
            double az = this.getZ() - this.retreatOrigin.z;
            double hSq = ax * ax + az * az;
            if (hSq > 1.0E-5D) {
                double inv = 1.0D / Math.sqrt(hSq);
                this.setDeltaMovement(ax * inv * 0.34D, this.getDeltaMovement().y, az * inv * 0.34D);
                this.hurtMarked = true;
                float fleeYaw = (float) (MathHelper.atan2(az, ax) * (180.0D / Math.PI)) - 90.0F;
                if (Float.isFinite(fleeYaw)) {
                    this.yRot = fleeYaw;
                    this.yHeadRot = fleeYaw;
                    this.yBodyRot = fleeYaw;
                }
            }
            if (this.retreatTicks == 0) {
                this.retreatOrigin = null;
                this.retreatCooldown = 60;
                if (!this.isTeleportLocked()) {
                    this.vanishWithSmoke(false);
                    return;
                }
                this.setAiState(AI_STALK);
            }
            return;
        }

        // Серверный таймер авто-деспавна при отсутствии цели дольше 3600 тиков (3 мин)
        boolean hasActiveGoal = tracked != null && tracked.isAlive() && !tracked.isSpectator()
                && this.distanceToSqr(tracked) <= 64.0D * 64.0D
                && (mode != MODE_BOSS_MINION || this.getTarget() != null);
        if (hasActiveGoal) {
            this.noTargetIdleTicks = 0;
        } else {
            this.noTargetIdleTicks++;
            if (this.noTargetIdleTicks >= MAX_IDLE_DESPAWN_TICKS) {
                this.remove();
                return;
            }
        }

        if (mode == MODE_CHASE_ISEEYOU) {
            // Режим погони I SEE YOU: фазирование сквозь блоки прямо к игроку
            this.setAiState(AI_CHASE);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.setTarget(null);
            this.getNavigation().stop();

            // Если сервер перезапускался во время погони — удаляем осиротевшую сущность
            if (this.targetPlayerId == null || !ISeeYouTracker.isActiveFor(this.targetPlayerId)) {
                this.remove();
                return;
            }

            if (tracked == null || !tracked.isAlive() || tracked.isSpectator()) {
                this.vanishWithSmoke(false);
                return;
            }

            if (this.chaseFrozen) {
                this.setDeltaMovement(Vector3d.ZERO);
                double dx = tracked.getX() - this.getX();
                double dz = tracked.getZ() - this.getZ();
                if (dx * dx + dz * dz > 1.0E-6D) {
                    float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                    if (Float.isFinite(yaw)) {
                        this.yRot = yaw;
                        this.yHeadRot = yaw;
                        this.yBodyRot = yaw;
                    }
                }
                return;
            }

            Vector3d toPlayer = new Vector3d(
                    tracked.getX() - this.getX(),
                    tracked.getY() - this.getY(),
                    tracked.getZ() - this.getZ()
            );
            double dist = toPlayer.length();
            if (dist > 0.1D && Double.isFinite(dist)) {
                // Скорость сближения ~6.8 блоков/сек (0.34 блока за тик)
                double stepSpeed = 0.34D;
                Vector3d move = toPlayer.scale(stepSpeed / dist);
                double nx = this.getX() + move.x;
                double ny = MathHelper.clamp(this.getY() + move.y, 2.0D, 254.0D);
                double nz = this.getZ() + move.z;
                if (Double.isFinite(nx) && Double.isFinite(ny) && Double.isFinite(nz)
                        && this.level.isLoaded(new BlockPos(nx, ny, nz))) {
                    this.setPos(nx, ny, nz);
                }
                this.setDeltaMovement(Vector3d.ZERO);

                if (toPlayer.x * toPlayer.x + toPlayer.z * toPlayer.z > 1.0E-6D) {
                    float yaw = (float) (MathHelper.atan2(toPlayer.z, toPlayer.x) * (180.0D / Math.PI)) - 90.0F;
                    if (Float.isFinite(yaw)) {
                        this.yRot = yaw;
                        this.yHeadRot = yaw;
                        this.yBodyRot = yaw;
                    }
                }
            }
            return;
        }

        if (mode == MODE_HALLUCINATION) {
            // Тень-галлюцинация: бежит прямо на игрока и растворяется в 1 блоке от него
            this.setAiState(AI_CHASE);
            this.setTarget(null);
            if (tracked == null || !tracked.isAlive() || this.lifeTicks >= MAX_HALLUCINATION_LIFETIME_TICKS) {
                this.vanishWithSmoke(false);
                return;
            }

            this.getLookControl().setLookAt(tracked, 40.0F, 40.0F);
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
                this.getNavigation().moveTo(tracked, 1.35D);
            }

            if (this.distanceToSqr(tracked) <= 1.35D * 1.35D) {
                if (this.level instanceof ServerWorld) {
                    this.level.playSound(
                            null,
                            this.getX(),
                            this.getY() + 1.5D,
                            this.getZ(),
                            ModSounds.WHISPER.get(),
                            SoundCategory.HOSTILE,
                            1.3F,
                            0.65F
                    );
                }
                this.vanishWithSmoke(false);
            }
            return;
        }

        if (mode == MODE_AGGRESSIVE_DAY15 || mode == MODE_BOSS_MINION) {
            this.setAiState(AI_CHASE);
            if (tracked == null || !tracked.isAlive() || tracked.isSpectator()
                    || (mode == MODE_AGGRESSIVE_DAY15 && this.lifeTicks >= MAX_AGGRESSIVE_LIFETIME_TICKS)) {
                this.vanishWithSmoke(false);
                return;
            }

            if (HorrorEventHandler.isValidHorrorTarget(tracked)) {
                this.setTarget(tracked);
            } else {
                this.setTarget(null);
                this.getLookControl().setLookAt(tracked, 30.0F, 30.0F);
                if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(tracked, 1.25D);
                }
            }

            // На 15+ дне накладывает Slowness II перед атакой на дистанции <= 5 блоков
            if (mode == MODE_AGGRESSIVE_DAY15 && this.tickCount % 20 == 0
                    && HorrorEventHandler.isValidHorrorTarget(tracked) && this.distanceToSqr(tracked) <= 25.0D) {
                tracked.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 50, 1, false, true));
            }

            // Способность ломать стёкла на пути на 15+ дне
            if (mode == MODE_AGGRESSIVE_DAY15 && this.glassBreakCooldown <= 0) {
                tryBreakGlassAhead();
            }

            // Анти-чиз: ломает лодки, не тонет/не замедляется в воде, анти-столб
            if (this.isInWater()) {
                Vector3d toPlayer = tracked.position().subtract(this.position());
                double horizSq = toPlayer.x * toPlayer.x + toPlayer.z * toPlayer.z;
                if (horizSq > 1.0E-4D) {
                    double inv = 0.08D / MathHelper.sqrt(horizSq);
                    Vector3d vel = this.getDeltaMovement();
                    this.setDeltaMovement(vel.x + toPlayer.x * inv, Math.max(vel.y, 0.04D), vel.z + toPlayer.z * inv);
                }
            }
            if (this.tickCount % 6 == 0) {
                smashNearbyBoats();
            }
            if (mode == MODE_AGGRESSIVE_DAY15 && HorrorEventHandler.isValidHorrorTarget(tracked) && tracked instanceof ServerPlayerEntity) {
                handleAntiPillar((ServerPlayerEntity) tracked);
            }
            return;
        }

        if (mode == MODE_CREEPING) {
            this.setAiState(AI_STALK);
            this.setTarget(null);
            if (tracked == null || !tracked.isAlive() || tracked.isSpectator()
                    || this.lifeTicks >= MAX_STALK_LIFETIME_TICKS) {
                this.vanishWithSmoke(false);
                return;
            }

            double distSq = this.distanceToSqr(tracked);
            if (distSq > 72.0D * 72.0D) {
                this.vanishWithSmoke(false);
                return;
            }

            if (distSq <= 7.5D * 7.5D) {
                escalateToAggressive(tracked);
                return;
            }

            double lookDot = computePlayerLookDot(tracked);
            if (lookDot >= 0.40D && hasVisualLineOfSight(tracked)) {
                // Игрок повернулся в сторону Незримого — мгновенно замирает
                this.getNavigation().stop();
                Vector3d motion = this.getDeltaMovement();
                this.setDeltaMovement(0.0D, Math.min(motion.y, 0.0D), 0.0D);
                this.getLookControl().setLookAt(tracked, 35.0F, 35.0F);
                if (distSq < 10.0D * 10.0D && lookDot > 0.92D && hasVisualLineOfSight(tracked)) {
                    escalateToAggressive(tracked);
                }
                return;
            }

            if (lookDot < 0.20D) {
                // Вне поля зрения игрока — бесшумно подбирается ближе и гасит факелы (троттлинг пути раз в 6 тиков)
                this.getLookControl().setLookAt(tracked, 30.0F, 30.0F);
                if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(tracked, 1.05D);
                }
                if (this.isInWater()) {
                    Vector3d toPlayer = tracked.position().subtract(this.position());
                    double horizSq = toPlayer.x * toPlayer.x + toPlayer.z * toPlayer.z;
                    if (horizSq > 1.0E-4D) {
                        double inv = 0.06D / MathHelper.sqrt(horizSq);
                        Vector3d vel = this.getDeltaMovement();
                        this.setDeltaMovement(vel.x + toPlayer.x * inv, Math.max(vel.y, 0.03D), vel.z + toPlayer.z * inv);
                    }
                }
                if (this.creepTorchCooldown <= 0) {
                    extinguishNearestTorch();
                    this.creepTorchCooldown = 30;
                }
            }
            return;
        }

        // Non-omniscient INVESTIGATE state: moves to disturbance position without tracking player directly
        if (this.investigateTicks > 0 && this.investigatePos != null) {
            this.investigateTicks--;
            this.setAiState(AI_INVESTIGATE);
            this.setTarget(null);
            double distSqToNoise = this.distanceToSqr(
                    this.investigatePos.getX() + 0.5D,
                    this.investigatePos.getY() + 0.5D,
                    this.investigatePos.getZ() + 0.5D
            );
            if (distSqToNoise > 9.0D) {
                if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(
                            this.investigatePos.getX() + 0.5D,
                            this.investigatePos.getY(),
                            this.investigatePos.getZ() + 0.5D,
                            0.95D
                    );
                }
            } else {
                this.getNavigation().stop();
                this.yHeadRot += MathHelper.sin(this.tickCount * 0.14F) * 2.5F;
            }
            if (tracked != null && !tracked.isSpectator() && this.distanceToSqr(tracked) <= 18.0D * 18.0D
                    && this.hasVisualLineOfSight(tracked)) {
                this.investigateTicks = 0;
                this.investigatePos = null;
                this.setMode(MODE_CREEPING);
            } else if (this.investigateTicks == 0) {
                this.investigatePos = null;
                this.setAiState(AI_IDLE);
            }
            return;
        }

        // MODE_STALKING: стоит неподвижно и наблюдает
        this.setTarget(null);
        this.getNavigation().stop();
        Vector3d motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, Math.min(motion.y, 0.0D), 0.0D);

        if (tracked == null || !tracked.isAlive() || this.lifeTicks >= MAX_STALK_LIFETIME_TICKS) {
            this.vanishWithSmoke(false);
            return;
        }
        this.setAiState(this.hasVisualLineOfSight(tracked) ? AI_OBSERVE : AI_IDLE);

        // Бесшумное задувание свечей и костров (LIT -> false) в радиусе слежки без разрушения блоков декора
        if (this.stalkSnuffCooldown <= 0) {
            snuffNearestLitDecorSilently(11);
            this.stalkSnuffCooldown = 80 + this.random.nextInt(60);
        }

        // Для коротких камео-появлений (поворот камеры за спину / силуэт у кровати) не удаляем из-за близости
        if (this.customMaxLifeTicks <= 0) {
            double distSq = this.distanceToSqr(tracked);
            double minDist = this.passiveObserveOnly ? 9.0D : 5.5D;
            if (distSq < minDist * minDist || distSq > 72.0D * 72.0D) {
                this.vanishWithSmoke(distSq < minDist * minDist);
                return;
            }
            if (this.tickCount % 2 == 0 && distSq <= 54.0D * 54.0D && !tracked.isSpectator()) {
                double lookDot = computePlayerLookDot(tracked);
                if (lookDot > 0.96D && hasVisualLineOfSight(tracked)) {
                    this.unseenStareTicks += 2;
                    this.notStaredTicks = 0;
                    if (this.unseenStareTicks >= 15) {
                        this.vanishWithSmoke(true);
                    }
                } else if (!this.passiveObserveOnly && lookDot < 0.20D) {
                    this.notStaredTicks += 2;
                    this.unseenStareTicks = Math.max(0, this.unseenStareTicks - 1);
                    if (this.notStaredTicks >= 60) {
                        this.notStaredTicks = 0;
                        this.unseenStareTicks = 0;
                        this.setMode(MODE_CREEPING);
                        this.level.playSound(
                                null,
                                this.getX(),
                                this.getY() + 0.5D,
                                this.getZ(),
                                ModSounds.FOOTSTEP_ANOMALY.get(),
                                SoundCategory.HOSTILE,
                                0.85F,
                                0.65F
                        );
                    }
                } else {
                    this.unseenStareTicks = Math.max(0, this.unseenStareTicks - 1);
                    this.notStaredTicks = Math.max(0, this.notStaredTicks - 1);
                }
            }
        }
    }

    private void escalateToAggressive(PlayerEntity tracked) {
        this.lifeTicks = 0;
        this.unreachableTicks = 0;
        this.setMode(MODE_AGGRESSIVE_DAY15);
        if (HorrorEventHandler.isValidHorrorTarget(tracked)) {
            this.setTarget(tracked);
        }
        this.level.playSound(
                null,
                this.getX(),
                this.getY() + 1.6D,
                this.getZ(),
                ModSounds.STATIC_HIT.get(),
                SoundCategory.HOSTILE,
                2.6F,
                0.6F
        );
    }

    private double computePlayerLookDot(PlayerEntity player) {
        Vector3d rawLook = player.getViewVector(1.0F);
        Vector3d rawTo = this.getEyePosition(1.0F).subtract(player.getEyePosition(1.0F));
        double lookLenSq = rawLook.lengthSqr();
        double toLenSq = rawTo.lengthSqr();
        if (lookLenSq <= 1.0E-6D || toLenSq <= 1.0E-6D) {
            return 0.0D;
        }
        double dot = rawLook.dot(rawTo) / Math.sqrt(lookLenSq * toLenSq);
        return Double.isFinite(dot) ? MathHelper.clamp(dot, -1.0D, 1.0D) : 0.0D;
    }

    @Override
    public boolean canSee(Entity target) {
        return super.canSee(target)
                || HorrorEventHandler.hasDualRayLineOfSight(this, target, RayTraceContext.BlockMode.COLLIDER);
    }

    public boolean hasVisualLineOfSight(PlayerEntity player) {
        return HorrorEventHandler.hasDualRayLineOfSight(this, player, RayTraceContext.BlockMode.VISUAL);
    }

    private void updateSqueezingPose() {
        int mode = this.getMode();
        if (mode == MODE_CHASE_ISEEYOU || mode == MODE_STALKING) {
            this.squeezeHoldTicks = 0;
            if (this.getPose() != Pose.STANDING) {
                this.setPose(Pose.STANDING);
                this.refreshDimensions();
            }
            return;
        }
        boolean lowCeiling = isLowTwoBlockPassage();
        if (lowCeiling) {
            this.squeezeHoldTicks = 16;
        } else if (this.squeezeHoldTicks > 0) {
            this.squeezeHoldTicks = Math.max(0, this.squeezeHoldTicks - 4);
        }
        Pose desired = (this.squeezeHoldTicks > 0) ? Pose.CROUCHING : Pose.STANDING;
        if (this.getPose() != desired) {
            this.setPose(desired);
            this.refreshDimensions();
        }
    }

    private boolean isLowTwoBlockPassage() {
        BlockPos base = this.blockPosition();
        BlockPos headTop = base.above(2);
        if (this.level.isLoaded(headTop) && !this.level.getBlockState(headTop).getCollisionShape(this.level, headTop).isEmpty()) {
            return true;
        }
        Vector3d dir = this.getDeltaMovement();
        if (dir.x * dir.x + dir.z * dir.z < 1.0E-4D) {
            dir = this.getLookAngle();
        }
        int stepX = Math.round((float) MathHelper.clamp(dir.x * 1.4D, -1.0D, 1.0D));
        int stepZ = Math.round((float) MathHelper.clamp(dir.z * 1.4D, -1.0D, 1.0D));
        if (stepX == 0 && stepZ == 0) {
            return false;
        }
        BlockPos ahead0 = base.offset(stepX, 0, stepZ);
        BlockPos ahead1 = base.offset(stepX, 1, stepZ);
        BlockPos ahead2 = base.offset(stepX, 2, stepZ);
        if (!this.level.isLoaded(ahead2)) {
            return false;
        }
        boolean pass0 = this.level.getBlockState(ahead0).getCollisionShape(this.level, ahead0).isEmpty();
        boolean pass1 = this.level.getBlockState(ahead1).getCollisionShape(this.level, ahead1).isEmpty();
        boolean blocked2 = !this.level.getBlockState(ahead2).getCollisionShape(this.level, ahead2).isEmpty();
        return pass0 && pass1 && blocked2;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (!this.level.isClientSide && this.deathTime == 1) {
            this.level.playSound(
                    null,
                    this.getX(), this.getY() + 1.4D, this.getZ(),
                    ModSounds.UNSEEN_DEATH.get(), SoundCategory.HOSTILE, 2.0F, 0.85F
            );
        }
        if (this.level.isClientSide) {
            for (int i = 0; i < 5; i++) {
                this.level.addParticle(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        this.getY() + 0.2D + this.random.nextDouble() * 2.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        (this.random.nextDouble() - 0.5D) * 0.06D,
                        0.04D + this.random.nextDouble() * 0.04D,
                        (this.random.nextDouble() - 0.5D) * 0.06D
                );
            }
        }
        if (this.deathTime >= MAX_CUSTOM_DEATH_TICKS) {
            if (!this.level.isClientSide && this.level instanceof ServerWorld) {
                ((ServerWorld) this.level).sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX(), this.getY() + 1.2D, this.getZ(),
                        28, 0.45D, 0.85D, 0.45D, 0.05D
                );
            }
            this.remove(false);
        }
    }

    private void snuffNearestLitDecorSilently(int radius) {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) this.level;
        if (!HorrorEventHandler.canModifyWorldBlocks(serverWorld, this)) {
            return;
        }
        BlockPos origin = this.blockPosition();
        BlockPos nearest = null;
        double nearestSq = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radius * radius) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!serverWorld.isLoaded(pos) || !HorrorEventHandler.canModifyWorldBlocksAt(serverWorld, pos, this)) {
                        continue;
                    }
                    BlockState blockState = serverWorld.getBlockState(pos);
                    if (HorrorEventHandler.isSilentlyExtinguishableLitBlock(blockState)) {
                        double dSq = pos.distSqr(origin);
                        if (dSq < nearestSq) {
                            nearestSq = dSq;
                            nearest = pos.immutable();
                        }
                    }
                }
            }
        }
        if (nearest != null) {
            HorrorEventHandler.trySilentlySnuffLitBlock(serverWorld, nearest, this);
        }
    }

    private void extinguishNearestTorch() {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) this.level;
        if (!HorrorEventHandler.canModifyWorldBlocks(serverWorld, this)) {
            return;
        }
        BlockPos origin = this.blockPosition();
        BlockPos nearest = null;
        double nearestSq = Double.MAX_VALUE;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!serverWorld.isLoaded(pos) || !HorrorEventHandler.canModifyWorldBlocksAt(serverWorld, pos, this)) {
                        continue;
                    }
                    BlockState blockState = serverWorld.getBlockState(pos);
                    boolean silentLit = HorrorEventHandler.isSilentlyExtinguishableLitBlock(blockState);
                    boolean breakableTorch = blockState.is(ModTags.STALKER_BREAKABLE_LIGHTS)
                            && HorrorEventHandler.isSafeBreakableBlock(serverWorld, pos, this);
                    if (silentLit || breakableTorch) {
                        double dSq = pos.distSqr(origin);
                        if (dSq < nearestSq) {
                            nearestSq = dSq;
                            nearest = pos.immutable();
                        }
                    }
                }
            }
        }
        if (nearest != null) {
            BlockState chosenState = serverWorld.getBlockState(nearest);
            if (HorrorEventHandler.isSilentlyExtinguishableLitBlock(chosenState)) {
                HorrorEventHandler.trySilentlySnuffLitBlock(serverWorld, nearest, this);
                return;
            }
            if (!HorrorEventHandler.isSafeBreakableBlock(serverWorld, nearest, this)) {
                return;
            }
            this.level.destroyBlock(nearest, true);
            this.level.playSound(
                    null,
                    nearest.getX() + 0.5D,
                    nearest.getY() + 0.5D,
                    nearest.getZ() + 0.5D,
                    SoundEvents.FIRE_EXTINGUISH,
                    SoundCategory.HOSTILE,
                    0.9F,
                    0.65F
            );
        }
    }

    private void smashNearbyBoats() {
        List<BoatEntity> boats = this.level.getEntitiesOfClass(
                BoatEntity.class,
                this.getBoundingBox().inflate(1.2D)
        );
        for (BoatEntity boat : boats) {
            if (boat.isAlive()) {
                boat.ejectPassengers();
                boat.hurt(DamageSource.mobAttack(this), 20.0F);
                this.level.playSound(
                        null,
                        boat.getX(),
                        boat.getY(),
                        boat.getZ(),
                        SoundEvents.WOOD_BREAK,
                        SoundCategory.HOSTILE,
                        1.4F,
                        0.7F
                );
            }
        }
    }

    private void handleAntiPillar(ServerPlayerEntity target) {
        if (this.isTeleportLocked() || this.antiPillarCooldown > 0 || !(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) this.level;
        if (HorrorWorldData.get(serverWorld).isParkourActive()) {
            return;
        }
        double distSq = this.distanceToSqr(target);
        if (distSq <= 3.5D * 3.5D) {
            this.unreachableTicks = 0;
            return;
        }
        Path path = this.getNavigation().getPath();
        boolean unreachable = (path == null || !path.canReach());
        double dy = target.getY() - this.getY();
        if (unreachable || dy > 1.8D) {
            this.unreachableTicks++;
        } else {
            this.unreachableTicks = Math.max(0, this.unreachableTicks - 2);
            return;
        }

        if (this.unreachableTicks >= 60) {
            Vector3d look = target.getViewVector(1.0F);
            double lx = look.x;
            double lz = look.z;
            double hLen = Math.sqrt(lx * lx + lz * lz);
            if (hLen < 1.0E-4D) {
                lx = 0.0D;
                lz = 1.0D;
                hLen = 1.0D;
            }
            int bx = MathHelper.floor(target.getX() - (lx / hLen) * 2.5D);
            int bz = MathHelper.floor(target.getZ() - (lz / hLen) * 2.5D);
            BlockPos safePos = HorrorEventHandler.findSafeGroundPos(
                    serverWorld, bx, MathHelper.floor(target.getY()), bz, 4
            );
            if (safePos != null) {
                serverWorld.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        this.getX(), this.getY() + 1.3D, this.getZ(),
                        16, 0.4D, 0.8D, 0.4D, 0.04D
                );
                this.teleportTo(safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D);
                target.addEffect(new EffectInstance(Effects.BLINDNESS, 45, 0, false, true));
                ModNetworking.sendToPlayer(target, new ForcedLookPacket(
                        this.getX(), this.getEyeY(), this.getZ(), 8
                ));
                serverWorld.playSound(
                        null,
                        this.getX(), this.getY() + 1.6D, this.getZ(),
                        ModSounds.STATIC_HIT.get(),
                        SoundCategory.HOSTILE,
                        2.8F,
                        0.55F
                );
            }
            this.unreachableTicks = 0;
            this.antiPillarCooldown = 100;
        }
    }

    private void tryBreakGlassAhead() {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) this.level;
        if (!HorrorEventHandler.canModifyWorldBlocks(serverWorld, this)) {
            return;
        }
        Vector3d look = this.getLookAngle();
        BlockPos base = this.blockPosition();
        int stepX = Math.round((float) look.x);
        int stepZ = Math.round((float) look.z);

        for (int dy = 0; dy <= 2; dy++) {
            BlockPos front = base.offset(stepX, dy, stepZ);
            if (!serverWorld.isLoaded(front) || !HorrorEventHandler.canModifyWorldBlocksAt(serverWorld, front, this)) {
                continue;
            }
            BlockState state = serverWorld.getBlockState(front);
            if (state.getMaterial() == Material.GLASS
                    && HorrorEventHandler.isSafeBreakableBlock(serverWorld, front, this)
                    && ForgeHooks.canEntityDestroy(serverWorld, front, this)) {
                this.level.destroyBlock(front, false);
                this.level.playSound(
                        null,
                        front.getX() + 0.5D,
                        front.getY() + 0.5D,
                        front.getZ() + 0.5D,
                        SoundEvents.GLASS_BREAK,
                        SoundCategory.HOSTILE,
                        1.4F,
                        0.75F
                );
                this.glassBreakCooldown = 20;
                return;
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (this.isHallucinationMode() || this.isStalkingMode()) {
            return false;
        }
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hurtApplied = target.hurt(ModDamageSources.unseenGaze(this), damage);
        if (hurtApplied && !this.level.isClientSide) {
            this.entityData.set(DATA_ATTACK_ANIM_TICKS, 12);
            this.level.playSound(
                    null,
                    this.getX(), this.getY() + 1.5D, this.getZ(),
                    ModSounds.UNSEEN_ATTACK.get(), SoundCategory.HOSTILE, 1.9F, 0.85F + this.random.nextFloat() * 0.25F
            );
        }
        if (hurtApplied && !this.level.isClientSide && target instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) target;
            if (!(serverPlayer.isBlocking()
                    && serverPlayer.getUseItem().getItem() instanceof com.theunseen.item.WardShieldItem)) {
                serverPlayer.disableShield(true);
            }
            serverPlayer.addEffect(new EffectInstance(Effects.CONFUSION, 80, 0, false, true));
            serverPlayer.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 80, 0, false, true));
            if (this.getMode() == MODE_AGGRESSIVE_DAY15 && !this.isTeleportLocked()) {
                serverPlayer.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 1, false, true));
                this.vanishWithSmoke(true);
            }
        }
        return hurtApplied;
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
        // Immune to Spectral Arrow / Bell outline radar
    }

    @Override
    public void setLastHurtByMob(@Nullable LivingEntity living) {
        if (living == null || living instanceof PlayerEntity) {
            super.setLastHurtByMob(living);
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target instanceof PlayerEntity && super.canAttack(target);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vector3d motionMultiplier) {
        if ((this.isAggressiveMode() || this.isCreepingMode() || this.isISeeYouChaseMode() || this.isHallucinationMode())
                && (state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH))) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    public boolean canBeAffected(EffectInstance effect) {
        return effect != null && effect.getEffect() != Effects.GLOWING && super.canBeAffected(effect);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == DamageSource.IN_WALL
                || source == DamageSource.SWEET_BERRY_BUSH
                || source == DamageSource.CACTUS
                || source == DamageSource.HOT_FLOOR
                || "thorns".equals(source.getMsgId())) {
            return false;
        }
        if (!this.level.isClientSide && source != DamageSource.OUT_OF_WORLD) {
            if ((this.isStalkingMode() || this.isHallucinationMode()) && !this.isTeleportLocked()) {
                this.vanishWithSmoke(true);
                return false;
            }
            if (this.isCreepingMode() && source.getEntity() instanceof PlayerEntity) {
                this.escalateToAggressive((PlayerEntity) source.getEntity());
            }
            if (this.isISeeYouChaseMode()) {
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    public void vanishWithSmoke(boolean playDistortedSound) {
        if (!this.level.isClientSide && this.level instanceof ServerWorld) {
            ServerWorld serverWorld = (ServerWorld) this.level;
            for (int i = 0; i < 6; i++) {
                double yOffset = 0.25D + (i * 0.42D);
                serverWorld.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        this.getX(),
                        this.getY() + yOffset,
                        this.getZ(),
                        5,
                        0.28D,
                        0.15D,
                        0.28D,
                        0.02D
                );
                serverWorld.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX(),
                        this.getY() + yOffset,
                        this.getZ(),
                        4,
                        0.32D,
                        0.22D,
                        0.32D,
                        0.03D
                );
            }
            if (playDistortedSound) {
                serverWorld.playSound(
                        null,
                        this.getX(),
                        this.getY() + 1.5D,
                        this.getZ(),
                        ModSounds.STATIC_HIT.get(),
                        SoundCategory.HOSTILE,
                        3.2F,
                        0.55F
                );
            }
        }
        this.remove();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.UNSEEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }

    @Override
    protected float getVoicePitch() {
        return 0.85F + this.random.nextFloat() * 0.22F;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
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
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public boolean isCustomNameVisible() {
        return false;
    }

    @Override
    public void setCustomNameVisible(boolean alwaysRenderNameTag) {
        super.setCustomNameVisible(false);
    }

    @Override
    protected float getWaterSlowDown() {
        return (this.isAggressiveMode() || this.isCreepingMode()) ? 0.98F : super.getWaterSlowDown();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("UnseenMode", this.getMode());
        tag.putInt("UnseenLifeTicks", this.lifeTicks);
        tag.putInt("UnseenMaxLifeTicks", this.customMaxLifeTicks);
        tag.putBoolean("PassiveObserveOnly", this.passiveObserveOnly);
        tag.putInt("TeleportLockTicks", this.teleportLockTicks);
        if (this.targetPlayerId != null) {
            tag.putUUID("TargetPlayerId", this.targetPlayerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("UnseenMode")) {
            this.setMode(tag.getInt("UnseenMode"));
        }
        if (tag.contains("UnseenLifeTicks")) {
            this.lifeTicks = tag.getInt("UnseenLifeTicks");
        }
        if (tag.contains("UnseenMaxLifeTicks")) {
            this.customMaxLifeTicks = tag.getInt("UnseenMaxLifeTicks");
        }
        if (tag.contains("PassiveObserveOnly")) {
            this.passiveObserveOnly = tag.getBoolean("PassiveObserveOnly");
        }
        if (tag.contains("TeleportLockTicks")) {
            this.teleportLockTicks = Math.max(0, tag.getInt("TeleportLockTicks"));
        }
        if (tag.hasUUID("TargetPlayerId")) {
            this.targetPlayerId = tag.getUUID("TargetPlayerId");
        }
    }

    private static final class StalkPlayerGoal extends Goal {
        private final UnseenEntity unseen;

        private StalkPlayerGoal(UnseenEntity unseen) {
            this.unseen = unseen;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.unseen.isStalkingMode() && this.unseen.getAiState() != AI_INVESTIGATE
                    && this.unseen.getAiState() != AI_RETREAT && this.unseen.resolveTrackedPlayer() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            PlayerEntity player = this.unseen.resolveTrackedPlayer();
            if (player != null && player.isAlive()) {
                this.unseen.getNavigation().stop();
                boolean visualSight = this.unseen.hasVisualLineOfSight(player);
                if (!player.isSpectator() && visualSight && this.unseen.computePlayerLookDot(player) > 0.94D) {
                    this.unseen.getLookControl().setLookAt(player, 45.0F, 45.0F);
                } else {
                    this.unseen.getLookControl().setLookAt(player, 30.0F, 30.0F);
                }
            }
        }
    }

    private static final class UnseenMeleeAttackGoal extends MeleeAttackGoal {
        private final UnseenEntity unseen;

        private UnseenMeleeAttackGoal(UnseenEntity unseen, double speedModifier, boolean followEvenIfNotSeen) {
            super(unseen, speedModifier, followEvenIfNotSeen);
            this.unseen = unseen;
        }

        @Override
        public boolean canUse() {
            return this.unseen.isAggressiveMode() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.unseen.isAggressiveMode() && super.canContinueToUse();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distToEnemySqr) {
            if (target == null || !target.isAlive() || !this.mob.getSensing().canSee(target)) {
                return;
            }
            if (target instanceof PlayerEntity && !HorrorEventHandler.isValidHorrorTarget((PlayerEntity) target)) {
                return;
            }
            super.checkAndPerformAttack(target, distToEnemySqr);
        }
    }

    private static final class UnseenBreakDoorGoal extends BreakDoorGoal {
        private final UnseenEntity unseen;

        private UnseenBreakDoorGoal(UnseenEntity unseen) {
            super(unseen, 35, difficulty -> difficulty != Difficulty.PEACEFUL);
            this.unseen = unseen;
        }

        @Override
        public boolean canUse() {
            if (!(this.unseen.level instanceof ServerWorld)
                    || this.unseen.getTarget() == null
                    || !this.unseen.getTarget().isAlive()
                    || !HorrorEventHandler.canModifyWorldBlocks((ServerWorld) this.unseen.level, this.unseen)
                    || this.unseen.getMode() != MODE_AGGRESSIVE_DAY15
                    || !super.canUse()) {
                return false;
            }
            ServerWorld sw = (ServerWorld) this.unseen.level;
            return this.doorPos != null
                    && !(sw.getBlockState(this.doorPos).getBlock() instanceof ReinforcedRunicDoorBlock)
                    && HorrorEventHandler.isSafeBreakableBlock(sw, this.doorPos, this.unseen)
                    && HorrorEventHandler.isSafeBreakableBlock(sw, this.doorPos.above(), this.unseen)
                    && ForgeHooks.canEntityDestroy(sw, this.doorPos, this.unseen);
        }

        @Override
        public boolean canContinueToUse() {
            if (!(this.unseen.level instanceof ServerWorld)
                    || this.unseen.getTarget() == null
                    || !this.unseen.getTarget().isAlive()
                    || !HorrorEventHandler.canModifyWorldBlocks((ServerWorld) this.unseen.level, this.unseen)
                    || this.unseen.getMode() != MODE_AGGRESSIVE_DAY15
                    || !super.canContinueToUse()) {
                return false;
            }
            ServerWorld sw = (ServerWorld) this.unseen.level;
            return this.doorPos != null
                    && !(sw.getBlockState(this.doorPos).getBlock() instanceof ReinforcedRunicDoorBlock)
                    && HorrorEventHandler.isSafeBreakableBlock(sw, this.doorPos, this.unseen)
                    && HorrorEventHandler.isSafeBreakableBlock(sw, this.doorPos.above(), this.unseen)
                    && ForgeHooks.canEntityDestroy(sw, this.doorPos, this.unseen);
        }
    }
}
