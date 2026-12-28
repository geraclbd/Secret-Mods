package com.theunseen.entity;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.horror.Day15NightmareHandler;
import com.theunseen.horror.EnvironmentAnalyzer;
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
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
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
import net.minecraft.tags.BlockTags;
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
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Безумец (FrenziedEntity): спавнится каждый день, бродит/затаивается в тенях,
 * и если УВИДИТ или УСЛЫШИТ игрока — с диким визгом бросается к нему со «скоростью света».
 */
public class FrenziedEntity extends MonsterEntity {

    public static final int STATE_LURKING = 0;
    public static final int STATE_ALERT = 1;
    public static final int STATE_FRENZY = 2;
    public static final int STATE_INVESTIGATE = 3;
    public static final int STATE_RETREAT = 4;

    private static final int ALERT_DURATION_TICKS = 7;          // 0.35 сек резкого визга перед рывком
    private static final int MAX_LURK_LIFETIME_TICKS = 3600;      // 3 минуты бездействия -> авто-деспавн
    private static final int MAX_IDLE_DESPAWN_TICKS = 3600;
    private static final int MAX_OUT_OF_SIGHT_TICKS = 20 * 8;   // 8 сек вне поля зрения без шума -> теряет цель
    private static final double SIGHT_RANGE_NORMAL = 28.0D;
    private static final double SIGHT_RANGE_SNEAKING_DARK = 15.0D;
    private static final double FRENZY_DASH_SPEED = 1.28D;      // ~25.6 блоков/сек!
    private static final int MAX_CUSTOM_DEATH_TICKS = 24;
    private static final EntitySize CROUCHING_SIZE = EntitySize.scalable(0.68F, 1.85F);

    private static final DataParameter<Integer> DATA_STATE =
            EntityDataManager.defineId(FrenziedEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ATTACK_ANIM_TICKS =
            EntityDataManager.defineId(FrenziedEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPAWN_ANIM_TICKS =
            EntityDataManager.defineId(FrenziedEntity.class, DataSerializers.INT);

    @Nullable
    private UUID preyPlayerId;
    private int stateTicks = 0;
    private int lurkLifeTicks = 0;
    private int attackCooldown = 0;
    private int dashSoundCooldown = 0;
    private int idleSoundCooldown = 40;
    private int outOfSightTicks = 0;
    private int stuckTicks = 0;
    private double lastCheckDist = 999.0D;
    private int breakObstacleCooldown = 0;
    private int unreachableTicks = 0;
    private int antiPillarCooldown = 0;
    private int noTargetIdleTicks = 0;
    private int squeezeHoldTicks = 0;
    private int soulCampfireFearTicks = 0;
    private int soulFearShriekCooldown = 0;
    @Nullable
    private BlockPos fearedSoulCampfire = null;
    @Nullable
    private BlockPos investigatePos = null;
    private int investigateTicks = 0;
    @Nullable
    private Vector3d retreatOrigin = null;
    private int retreatTicks = 0;
    private int retreatCooldown = 0;

    // Client-side zero-allocation smooth animation blend weights
    public float animAlertBlend = 0.0F;
    public float animFrenzyBlend = 0.0F;
    public float animInvestigateBlend = 0.0F;
    public float animRetreatBlend = 0.0F;
    public float animCrouchBlend = 0.0F;
    public float animHurtBlend = 0.0F;

    public FrenziedEntity(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
        this.xpReward = 15;
        this.maxUpStep = 1.1F;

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
                .add(Attributes.MAX_HEALTH, 38.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_LURKING);
        this.entityData.define(DATA_ATTACK_ANIM_TICKS, 0);
        this.entityData.define(DATA_SPAWN_ANIM_TICKS, 16);
    }

    public int getAttackAnimTicks() {
        return this.entityData.get(DATA_ATTACK_ANIM_TICKS);
    }

    public int getSpawnAnimTicks() {
        return this.entityData.get(DATA_SPAWN_ANIM_TICKS);
    }

    public void triggerRetreat(Vector3d awayFrom, int ticks) {
        if (this.level.isClientSide || !this.isAlive() || awayFrom == null || this.retreatCooldown > 0) {
            return;
        }
        this.retreatOrigin = awayFrom;
        this.retreatTicks = Math.max(20, Math.min(120, ticks));
        this.preyPlayerId = null;
        this.setTarget(null);
        this.getNavigation().stop();
        this.setFrenzyState(STATE_RETREAT);
        this.level.playSound(
                null, this.getX(), this.getY() + 1.4D, this.getZ(),
                ModSounds.FRENZIED_SHRIEK.get(), SoundCategory.HOSTILE, 1.6F, 1.32F
        );
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomWalkingGoal(this, 0.85D) {
            @Override
            public boolean canUse() {
                return FrenziedEntity.this.getFrenzyState() == STATE_LURKING && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return FrenziedEntity.this.getFrenzyState() == STATE_LURKING && super.canContinueToUse();
            }
        });
    }

    public int getFrenzyState() {
        return this.entityData.get(DATA_STATE);
    }

    public boolean isLurking() {
        return this.getFrenzyState() == STATE_LURKING;
    }

    public boolean isAlerting() {
        return this.getFrenzyState() == STATE_ALERT;
    }

    public boolean isFrenzied() {
        return this.getFrenzyState() == STATE_FRENZY;
    }

    public void interruptFrenzyRush(int stunTicks) {
        if (this.level.isClientSide || !this.isAlive()) {
            return;
        }
        int clamped = Math.max(20, Math.min(200, stunTicks));
        this.setFrenzyState(STATE_LURKING);
        this.getNavigation().stop();
        this.setDeltaMovement(Vector3d.ZERO);
        this.hurtMarked = true;
        this.attackCooldown = Math.max(this.attackCooldown, 24);
        this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, clamped, 2, false, true));
        this.addEffect(new EffectInstance(Effects.WEAKNESS, clamped, 1, false, true));
        this.level.playSound(
                null, this.getX(), this.getY() + 1.2D, this.getZ(),
                ModSounds.UNSEEN_HURT.get(), SoundCategory.HOSTILE, 1.3F, 1.25F
        );
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        return (pose == Pose.CROUCHING) ? CROUCHING_SIZE : super.getDimensions(pose);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        return (pose == Pose.CROUCHING) ? 1.48F : 2.12F;
    }

    public static boolean canNaturalSpawn(
            EntityType<FrenziedEntity> type,
            IServerWorld world,
            SpawnReason reason,
            BlockPos pos,
            Random random
    ) {
        if (!ModConfig.isDailyFrenziedEnabled()) {
            return false;
        }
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
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        if (effectiveDay < 5 && !ModConfig.isFastMode()) {
            return false;
        }
        long dayTime = overworld.getDayTime();
        long timeOfDay = dayTime % 24000L;
        boolean isNight = timeOfDay >= 12500L && timeOfDay <= 23500L;
        boolean isCave = pos.getY() < 54 && !serverWorld.canSeeSky(pos);
        if (!isNight && !isCave) {
            return false;
        }
        List<FrenziedEntity> nearby = serverWorld.getEntitiesOfClass(
                FrenziedEntity.class,
                new AxisAlignedBB(pos).inflate(56.0D),
                FrenziedEntity::isAlive
        );
        return nearby.size() < 2;
    }

    private void setFrenzyState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
        this.maxUpStep = (state == STATE_FRENZY) ? 1.65F : 1.1F;
    }

    /**
     * Уведомляет всех ближайших безумных монстров о звуке (бег, шаги без Shift, ломание блока, двери, удары).
     */
    public static void alertSoundNearby(ServerWorld world, BlockPos soundPos, double radius,
                                        @Nullable ServerPlayerEntity sourcePlayer) {
        if (sourcePlayer != null && !HorrorEventHandler.isValidHorrorTarget(sourcePlayer)) {
            return;
        }
        if (HorrorWorldData.get(world).isParkourActive()) {
            return;
        }

        double effectiveRadius = radius * EnvironmentAnalyzer.getStealthDetectionMultiplier(sourcePlayer);
        double radiusSq = effectiveRadius * effectiveRadius;
        AxisAlignedBB box = new AxisAlignedBB(soundPos).inflate(effectiveRadius);
        List<FrenziedEntity> nearby = world.getEntitiesOfClass(
                FrenziedEntity.class,
                box,
                e -> e.isAlive() && e.distanceToSqr(soundPos.getX() + 0.5D, soundPos.getY() + 0.5D, soundPos.getZ() + 0.5D) <= radiusSq
        );

        for (FrenziedEntity frenzied : nearby) {
            frenzied.onHeardNoise(sourcePlayer, soundPos);
        }
    }

    public void onHeardNoise(@Nullable ServerPlayerEntity sourcePlayer, BlockPos soundPos) {
        if (this.level.isClientSide || !this.isAlive()) {
            return;
        }
        ServerPlayerEntity target = sourcePlayer;
        if (target == null && this.level instanceof ServerWorld) {
            PlayerEntity nearest = this.level.getNearestPlayer(
                    soundPos.getX() + 0.5D, soundPos.getY() + 0.5D, soundPos.getZ() + 0.5D,
                    8.0D,
                    p -> p instanceof PlayerEntity && HorrorEventHandler.isValidHorrorTarget((PlayerEntity) p)
            );
            if (nearest instanceof ServerPlayerEntity) {
                target = (ServerPlayerEntity) nearest;
            }
        }
        if (target == null || !HorrorEventHandler.isValidHorrorTarget(target)) {
            return;
        }

        if (this.isLurking() || this.getFrenzyState() == STATE_INVESTIGATE) {
            double distSq = this.distanceToSqr(soundPos.getX() + 0.5D, soundPos.getY() + 0.5D, soundPos.getZ() + 0.5D);
            boolean closeOrSeen = distSq <= 12.0D * 12.0D
                    || (this.level instanceof ServerWorld && hasLineOfSightTo((ServerWorld) this.level, target));
            if (closeOrSeen) {
                this.investigateTicks = 0;
                this.investigatePos = null;
                triggerAlertOnPlayer(target, true);
            } else {
                this.investigatePos = soundPos.immutable();
                this.investigateTicks = 110;
                this.setFrenzyState(STATE_INVESTIGATE);
                this.level.playSound(
                        null, this.getX(), this.getY() + 1.5D, this.getZ(),
                        ModSounds.FRENZIED_IDLE.get(), SoundCategory.HOSTILE, 1.35F, 0.72F
                );
            }
        } else if (this.isFrenzied() && target.getUUID().equals(this.preyPlayerId)) {
            // Пока игрок продолжает шуметь — безумец не теряет след
            this.outOfSightTicks = 0;
        }
    }

    public void triggerAlertOnPlayer(ServerPlayerEntity player, boolean triggeredBySound) {
        if (this.level.isClientSide || !HorrorEventHandler.isValidHorrorTarget(player)) {
            return;
        }

        this.preyPlayerId = player.getUUID();
        this.setTarget(player);
        this.setFrenzyState(STATE_ALERT);
        this.outOfSightTicks = 0;
        this.stuckTicks = 0;
        this.lastCheckDist = this.distanceTo(player);
        this.getNavigation().stop();

        facePosition(player.getX(), player.getEyeY(), player.getZ());

        ServerWorld serverWorld = (ServerWorld) this.level;
        serverWorld.playSound(
                null,
                this.getX(),
                this.getY() + 1.8D,
                this.getZ(),
                ModSounds.FRENZIED_SHRIEK.get(),
                SoundCategory.HOSTILE,
                2.8F,
                0.88F + this.random.nextFloat() * 0.24F
        );
        serverWorld.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                this.getX(), this.getY() + 1.6D, this.getZ(),
                22, 0.6D, 0.9D, 0.6D, 0.08D
        );

        String alertKey = triggeredBySound ? "message.theunseen.frenzied_heard" : "message.theunseen.frenzied_saw";
        player.displayClientMessage(
                new TranslationTextComponent(alertKey).withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                true
        );

        // Короткая дрожь камеры у игрока в момент обнаружения
        sendFrenzyCameraEffect(player, 0, 7);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level.isClientSide) {
            int st = this.getFrenzyState();
            this.animAlertBlend = MathHelper.lerp(0.28F, this.animAlertBlend, (st == STATE_ALERT) ? 1.0F : 0.0F);
            this.animFrenzyBlend = MathHelper.lerp(0.24F, this.animFrenzyBlend, (st == STATE_FRENZY) ? 1.0F : 0.0F);
            this.animInvestigateBlend = MathHelper.lerp(0.20F, this.animInvestigateBlend, (st == STATE_INVESTIGATE) ? 1.0F : 0.0F);
            this.animRetreatBlend = MathHelper.lerp(0.26F, this.animRetreatBlend, (st == STATE_RETREAT) ? 1.0F : 0.0F);
            this.animCrouchBlend = MathHelper.lerp(0.24F, this.animCrouchBlend, (this.getPose() == Pose.CROUCHING) ? 1.0F : 0.0F);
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

        ServerWorld serverWorld = (ServerWorld) this.level;
        this.stateTicks++;
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.dashSoundCooldown > 0) {
            this.dashSoundCooldown--;
        }
        if (this.breakObstacleCooldown > 0) {
            this.breakObstacleCooldown--;
        }
        if (this.antiPillarCooldown > 0) {
            this.antiPillarCooldown--;
        }
        if (this.soulFearShriekCooldown > 0) {
            this.soulFearShriekCooldown--;
        }
        if (this.tickCount % 4 == 0) {
            this.updateSqueezingPose();
        }

        // Боязнь костров Душ: при приближении к горящему костру Душ Безумец отступает в панике
        if (this.tickCount % 6 == 0) {
            this.fearedSoulCampfire = findNearestLitSoulCampfire(serverWorld, 7);
        }
        if (this.fearedSoulCampfire != null && serverWorld.isLoaded(this.fearedSoulCampfire)) {
            BlockState cfState = serverWorld.getBlockState(this.fearedSoulCampfire);
            if (!cfState.is(Blocks.SOUL_CAMPFIRE)
                    || !cfState.hasProperty(BlockStateProperties.LIT)
                    || !Boolean.TRUE.equals(cfState.getValue(BlockStateProperties.LIT))) {
                this.fearedSoulCampfire = null;
                this.soulCampfireFearTicks = 0;
            } else {
                double cfDistSq = this.distanceToSqr(
                        this.fearedSoulCampfire.getX() + 0.5D,
                        this.fearedSoulCampfire.getY() + 0.5D,
                        this.fearedSoulCampfire.getZ() + 0.5D
                );
                if (cfDistSq <= 6.5D * 6.5D) {
                    if (this.getFrenzyState() != STATE_LURKING && cfDistSq <= 5.2D * 5.2D) {
                        calmDownToLurking();
                    }
                    this.soulCampfireFearTicks = 28;
                    if (this.soulFearShriekCooldown <= 0) {
                        serverWorld.playSound(
                                null, this.getX(), this.getY() + 1.5D, this.getZ(),
                                ModSounds.FRENZIED_SHRIEK.get(), SoundCategory.HOSTILE, 1.8F, 1.32F
                        );
                        serverWorld.sendParticles(
                                ParticleTypes.SOUL_FIRE_FLAME,
                                this.getX(), this.getY() + 1.2D, this.getZ(),
                                10, 0.35D, 0.65D, 0.35D, 0.04D
                        );
                        serverWorld.sendParticles(
                                ModParticles.SHADOW_SMOKE.get(),
                                this.getX(), this.getY() + 1.2D, this.getZ(),
                                8, 0.35D, 0.65D, 0.35D, 0.03D
                        );
                        this.soulFearShriekCooldown = 40;
                    }
                }
            }
        }
        if (this.soulCampfireFearTicks > 0 && this.fearedSoulCampfire != null) {
            this.soulCampfireFearTicks--;
            double ax = this.getX() - (this.fearedSoulCampfire.getX() + 0.5D);
            double az = this.getZ() - (this.fearedSoulCampfire.getZ() + 0.5D);
            double hSq = ax * ax + az * az;
            if (hSq > 1.0E-5D && hSq < 7.5D * 7.5D) {
                if (this.getFrenzyState() != STATE_RETREAT) {
                    this.setFrenzyState(STATE_RETREAT);
                }
                double inv = 1.0D / Math.sqrt(hSq);
                double vx = ax * inv * 0.42D;
                double vz = az * inv * 0.42D;
                this.setTarget(null);
                this.getNavigation().stop();
                this.setDeltaMovement(vx, this.getDeltaMovement().y, vz);
                this.hurtMarked = true;
                facePosition(
                        this.getX() + ax * inv * 4.0D,
                        this.getEyeY(),
                        this.getZ() + az * inv * 4.0D
                );
                return;
            }
        }

        int state = this.getFrenzyState();

        // ==================== СОСТОЯНИЕ 4: ОТСТУПЛЕНИЕ (RETREAT) ====================
        if (state == STATE_RETREAT) {
            if (this.retreatTicks > 0 && this.retreatOrigin != null) {
                this.retreatTicks--;
                double ax = this.getX() - this.retreatOrigin.x;
                double az = this.getZ() - this.retreatOrigin.z;
                double hSq = ax * ax + az * az;
                if (hSq > 1.0E-5D) {
                    double inv = 1.0D / Math.sqrt(hSq);
                    this.setDeltaMovement(ax * inv * 0.40D, this.getDeltaMovement().y, az * inv * 0.40D);
                    this.hurtMarked = true;
                    facePosition(this.getX() + ax * inv * 4.0D, this.getEyeY(), this.getZ() + az * inv * 4.0D);
                }
                if (this.retreatTicks == 0) {
                    this.retreatOrigin = null;
                    this.retreatCooldown = 60;
                    calmDownToLurking();
                }
                return;
            }
            if (this.soulCampfireFearTicks <= 0) {
                calmDownToLurking();
            }
            return;
        }

        // ==================== СОСТОЯНИЕ 3: РАССЛЕДОВАНИЕ ШУМА (INVESTIGATE) ====================
        if (state == STATE_INVESTIGATE) {
            this.setSprinting(false);
            this.setTarget(null);
            if (this.tickCount % 3 == 0) {
                ServerPlayerEntity spotted = scanForVisiblePlayer(serverWorld);
                if (spotted != null) {
                    this.investigateTicks = 0;
                    this.investigatePos = null;
                    triggerAlertOnPlayer(spotted, false);
                    return;
                }
            }
            if (this.investigatePos == null || this.investigateTicks <= 0) {
                this.investigatePos = null;
                calmDownToLurking();
                return;
            }
            this.investigateTicks--;
            double dSq = this.distanceToSqr(
                    this.investigatePos.getX() + 0.5D,
                    this.investigatePos.getY() + 0.5D,
                    this.investigatePos.getZ() + 0.5D
            );
            if (dSq > 6.25D) {
                if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(
                            this.investigatePos.getX() + 0.5D,
                            this.investigatePos.getY(),
                            this.investigatePos.getZ() + 0.5D,
                            1.18D
                    );
                }
            } else {
                this.getNavigation().stop();
                this.yHeadRot += MathHelper.sin(this.tickCount * 0.22F) * 4.5F;
            }
            return;
        }

        // ==================== СОСТОЯНИЕ 0: ЗАТАИВШИЙСЯ / БРОДЯЩИЙ ====================
        if (state == STATE_LURKING) {
            this.lurkLifeTicks++;
            this.noTargetIdleTicks++;
            this.setSprinting(false);
            this.setTarget(null);
            if (this.noTargetIdleTicks >= MAX_IDLE_DESPAWN_TICKS) {
                vanishQuietly(serverWorld);
                return;
            }

            // Периодические жуткие хрипы/щелчки в темноте
            if (--this.idleSoundCooldown <= 0) {
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 1.6D, this.getZ(),
                        ModSounds.FRENZIED_IDLE.get(), SoundCategory.HOSTILE,
                        1.15F, 0.80F + this.random.nextFloat() * 0.35F
                );
                this.idleSoundCooldown = 70 + this.random.nextInt(90);
            }

            // Проверка зрения каждые 3 тика
            if (this.tickCount % 3 == 0) {
                ServerPlayerEntity spotted = scanForVisiblePlayer(serverWorld);
                if (spotted != null) {
                    triggerAlertOnPlayer(spotted, false);
                    return;
                }
            }

            // Исчезаем, если долго никто не рядом или слишком далеко от игроков
            PlayerEntity nearest = serverWorld.getNearestPlayer(this, 76.0D);
            if (nearest == null || this.lurkLifeTicks >= MAX_LURK_LIFETIME_TICKS) {
                vanishQuietly(serverWorld);
            }
            return;
        }

        ServerPlayerEntity prey = resolvePrey(serverWorld);
        if (prey == null || !HorrorEventHandler.isValidHorrorTarget(prey)
                || prey.getLevel() != serverWorld || this.distanceToSqr(prey) > 60.0D * 60.0D) {
            this.noTargetIdleTicks++;
            if (this.noTargetIdleTicks >= MAX_IDLE_DESPAWN_TICKS) {
                vanishQuietly(serverWorld);
                return;
            }
            calmDownToLurking();
            return;
        }
        this.noTargetIdleTicks = 0;

        // ==================== СОСТОЯНИЕ 1: МОМЕНТ ОБНАРУЖЕНИЯ (ВИЗГ) ====================
        if (state == STATE_ALERT) {
            this.getNavigation().stop();
            Vector3d vel = this.getDeltaMovement();
            this.setDeltaMovement(0.0D, Math.min(vel.y, 0.0D), 0.0D);
            facePosition(prey.getX(), prey.getEyeY(), prey.getZ());

            if (this.stateTicks >= ALERT_DURATION_TICKS) {
                this.setFrenzyState(STATE_FRENZY);
                this.lurkLifeTicks = 0;
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 1.5D, this.getZ(),
                        ModSounds.FRENZIED_DASH.get(), SoundCategory.HOSTILE, 2.4F, 0.95F
                );
            }
            return;
        }

        // ==================== СОСТОЯНИЕ 2: БЕЗУМНЫЙ РЫВОК СО СКОРОСТЬЮ СВЕТА ====================
        this.setSprinting(true);
        this.setTarget(prey);
        facePosition(prey.getX(), prey.getEyeY(), prey.getZ());

        boolean canSee = hasLineOfSightTo(serverWorld, prey);
        if (canSee) {
            this.outOfSightTicks = 0;
        } else {
            this.outOfSightTicks++;
            if (this.outOfSightTicks >= MAX_OUT_OF_SIGHT_TICKS) {
                calmDownToLurking();
                return;
            }
        }

        // Разносим деревянные двери и стёкла прямо на пути во время рывка
        if (this.breakObstacleCooldown <= 0) {
            shatterObstaclesAhead(serverWorld);
        }
        if (this.tickCount % 5 == 0) {
            smashNearbyBoats(serverWorld);
        }

        // Шлейф чёрно-багрового дыма со скоростью света
        spawnLightSpeedTrail(serverWorld);

        if (this.dashSoundCooldown <= 0) {
            serverWorld.playSound(
                    null, this.getX(), this.getY() + 1.2D, this.getZ(),
                    ModSounds.FRENZIED_DASH.get(), SoundCategory.HOSTILE,
                    1.75F, 0.90F + this.random.nextFloat() * 0.35F
            );
            this.dashSoundCooldown = 18;
        }

        double dx = prey.getX() - this.getX();
        double dy = prey.getY() - this.getY();
        double dz = prey.getZ() - this.getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        double totalDist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        // Сверхбыстрый векторный рывок прямо на игрока (не перелетаем сквозь него на близкой дистанции)
        if (horizDist > 0.35D) {
            double desiredSpeed = Math.min(FRENZY_DASH_SPEED, Math.max(0.45D, horizDist * 0.58D));
            double vx = (dx / horizDist) * desiredSpeed;
            double vz = (dz / horizDist) * desiredSpeed;
            double vy = this.getDeltaMovement().y;

            if (this.isInWater()) {
                vy = MathHelper.clamp(dy * 0.25D + 0.12D, -0.25D, 0.45D);
            } else if (this.onGround && (this.horizontalCollision || dy > 1.15D)) {
                // Мощный хищный прыжок через заборы/стены
                vy = (dy > 2.0D) ? 0.68D : 0.56D;
            }

            this.setDeltaMovement(vx, vy, vz);
            this.hurtMarked = true;
        }

        // Анти-застревание: если стена держит монстра > 0.9 сек, делает молниеносный рывок-блинк ближе!
        if (totalDist < this.lastCheckDist - 1.2D) {
            this.lastCheckDist = totalDist;
            this.stuckTicks = 0;
        } else {
            this.stuckTicks++;
            if (this.stuckTicks >= 18 && totalDist > 3.5D) {
                performShadowBlinkToward(serverWorld, prey);
                this.stuckTicks = 0;
                this.lastCheckDist = this.distanceTo(prey);
            }
        }

        // Анти-чиз (столб 3+ блока): мощный вертикальный прыжок-рывок к цели
        Path navPath = this.getNavigation().getPath();
        boolean pathBlocked = (navPath == null || !navPath.canReach()) && totalDist > 3.2D;
        if (this.antiPillarCooldown <= 0 && (dy > 1.5D || pathBlocked)) {
            this.unreachableTicks++;
            if (this.unreachableTicks >= 60 && horizDist > 0.1D) {
                double leapY = MathHelper.clamp(0.58D + Math.max(0.0D, dy) * 0.14D, 0.65D, 1.15D);
                double burstX = (dx / horizDist) * 0.85D;
                double burstZ = (dz / horizDist) * 0.85D;
                this.setDeltaMovement(burstX, leapY, burstZ);
                this.hurtMarked = true;
                serverWorld.sendParticles(
                        ParticleTypes.CRIMSON_SPORE,
                        this.getX(), this.getY() + 1.0D, this.getZ(),
                        24, 0.55D, 0.5D, 0.55D, 0.09D
                );
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 1.2D, this.getZ(),
                        ModSounds.FRENZIED_DASH.get(), SoundCategory.HOSTILE, 2.5F, 1.2F
                );
                this.unreachableTicks = 0;
                this.antiPillarCooldown = 50;
            }
        } else if (dy <= 1.0D) {
            this.unreachableTicks = Math.max(0, this.unreachableTicks - 2);
        }

        // Атака при настигании (запрещаем удар сквозь глухую стену/закрытую дверь)
        if (totalDist <= 2.35D && this.attackCooldown <= 0 && (canSee || this.getSensing().canSee(prey))) {
            if (this.doHurtTarget(prey)) {
                this.attackCooldown = 22;
                prey.addEffect(new EffectInstance(Effects.BLINDNESS, 22, 0, false, true));
                prey.addEffect(new EffectInstance(Effects.CONFUSION, 55, 0, false, true));
                prey.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 60, 0, false, true));
                serverWorld.playSound(
                        null, prey.getX(), prey.getY() + 1.4D, prey.getZ(),
                        ModSounds.FRENZIED_SHRIEK.get(), SoundCategory.HOSTILE, 2.4F, 1.05F
                );
                // Короткая 2D-вспышка скримера (4 тика) + сильная тряска камеры (9 тиков)
                sendFrenzyCameraEffect(prey, 4, 9);
            }
        }
    }

    private void performShadowBlinkToward(ServerWorld world, ServerPlayerEntity prey) {
        if (prey == null || !prey.isAlive()) {
            return;
        }
        Vector3d dir = prey.position().subtract(this.position());
        double len = dir.length();
        if (!Double.isFinite(len) || len < 0.1D) {
            return;
        }
        double jump = Math.min(8.0D, Math.max(3.0D, len - 2.2D));
        double nx = this.getX() + (dir.x / len) * jump;
        double nz = this.getZ() + (dir.z / len) * jump;
        if (!Double.isFinite(nx) || !Double.isFinite(nz) || !Double.isFinite(prey.getY())) {
            return;
        }
        int tx = MathHelper.floor(nx);
        int ty = MathHelper.floor(prey.getY());
        int tz = MathHelper.floor(nz);

        BlockPos safe = HorrorEventHandler.findSafeGroundPos(world, tx, ty, tz, 4);
        if (safe != null) {
            world.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    this.getX(), this.getY() + 1.2D, this.getZ(),
                    16, 0.45D, 0.8D, 0.45D, 0.05D
            );
            this.teleportTo(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D);
            world.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    this.getX(), this.getY() + 1.2D, this.getZ(),
                    20, 0.5D, 0.9D, 0.5D, 0.08D
            );
            world.playSound(
                    null, this.getX(), this.getY() + 1.2D, this.getZ(),
                    ModSounds.FRENZIED_DASH.get(), SoundCategory.HOSTILE, 2.2F, 1.15F
            );
        }
    }

    private void spawnLightSpeedTrail(ServerWorld world) {
        for (int i = 0; i < 3; i++) {
            double t = i / 3.0D;
            double px = MathHelper.lerp(t, this.xo, this.getX());
            double py = MathHelper.lerp(t, this.yo, this.getY()) + 1.25D;
            double pz = MathHelper.lerp(t, this.zo, this.getZ());
            world.sendParticles(ParticleTypes.LARGE_SMOKE, px, py, pz, 2, 0.22D, 0.55D, 0.22D, 0.01D);
            world.sendParticles(ParticleTypes.CRIMSON_SPORE, px, py, pz, 3, 0.28D, 0.65D, 0.28D, 0.04D);
        }
        if (this.tickCount % 2 == 0) {
            world.sendParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX(), this.getY() + 1.8D, this.getZ(),
                    2, 0.2D, 0.25D, 0.2D, 0.02D
            );
        }
    }

    private void smashNearbyBoats(ServerWorld world) {
        List<BoatEntity> boats = world.getEntitiesOfClass(
                BoatEntity.class,
                this.getBoundingBox().inflate(1.2D)
        );
        for (BoatEntity boat : boats) {
            if (boat.isAlive()) {
                boat.ejectPassengers();
                boat.hurt(DamageSource.mobAttack(this), 20.0F);
                world.playSound(
                        null, boat.getX(), boat.getY(), boat.getZ(),
                        SoundEvents.WOOD_BREAK, SoundCategory.HOSTILE, 1.6F, 0.72F
                );
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hurt = target.hurt(ModDamageSources.nightmareConsume(this), damage);
        if (hurt && !this.level.isClientSide) {
            this.entityData.set(DATA_ATTACK_ANIM_TICKS, 10);
        }
        if (hurt && target instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) target;
            if (!(p.isBlocking() && p.getUseItem().getItem() instanceof com.theunseen.item.WardShieldItem)) {
                p.disableShield(true);
            }
        }
        return hurt;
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

    private void shatterObstaclesAhead(ServerWorld world) {
        if (this.getTarget() == null || !this.getTarget().isAlive()
                || !HorrorEventHandler.canModifyWorldBlocks(world, this)) {
            return;
        }
        Vector3d look = this.getLookAngle();
        BlockPos base = this.blockPosition();
        int sx = Math.round((float) look.x);
        int sz = Math.round((float) look.z);
        if (sx == 0 && sz == 0) {
            return;
        }

        for (int dy = 0; dy <= 2; dy++) {
            BlockPos front = base.offset(sx, dy, sz);
            if (!world.isLoaded(front) || !HorrorEventHandler.canModifyWorldBlocksAt(world, front, this)) {
                continue;
            }
            BlockState state = world.getBlockState(front);
            boolean isGlass = state.getMaterial() == Material.GLASS;
            boolean isDoor = state.is(ModTags.STALKER_INTERACTABLE_DOORS);
            if ((isGlass || isDoor)
                    && HorrorEventHandler.isSafeBreakableBlock(world, front, this)
                    && ForgeHooks.canEntityDestroy(world, front, this)) {
                world.destroyBlock(front, false);
                world.playSound(
                        null, front.getX() + 0.5D, front.getY() + 0.5D, front.getZ() + 0.5D,
                        isGlass ? SoundEvents.GLASS_BREAK : SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundCategory.HOSTILE, 1.8F, 0.75F
                );
                this.breakObstacleCooldown = 8;
                return;
            }
        }
    }

    private void updateSqueezingPose() {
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
                    ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE, 2.0F, 0.52F
            );
            this.level.playSound(
                    null,
                    this.getX(), this.getY() + 1.4D, this.getZ(),
                    ModSounds.WHISPER.get(), SoundCategory.HOSTILE, 1.6F, 0.62F
            );
        }
        if (this.level.isClientSide) {
            for (int i = 0; i < 4; i++) {
                this.level.addParticle(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        this.getY() + 0.2D + this.random.nextDouble() * 2.1D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        (this.random.nextDouble() - 0.5D) * 0.08D,
                        0.04D + this.random.nextDouble() * 0.04D,
                        (this.random.nextDouble() - 0.5D) * 0.08D
                );
            }
            for (int i = 0; i < 2; i++) {
                this.level.addParticle(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        this.getY() + 0.4D + this.random.nextDouble() * 1.8D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        (this.random.nextDouble() - 0.5D) * 0.06D,
                        0.03D,
                        (this.random.nextDouble() - 0.5D) * 0.06D
                );
            }
        }
        if (this.deathTime >= MAX_CUSTOM_DEATH_TICKS) {
            if (!this.level.isClientSide && this.level instanceof ServerWorld) {
                ServerWorld sw = (ServerWorld) this.level;
                sw.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX(), this.getY() + 1.2D, this.getZ(),
                        28, 0.5D, 0.85D, 0.5D, 0.05D
                );
                sw.sendParticles(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX(), this.getY() + 1.2D, this.getZ(),
                        14, 0.45D, 0.75D, 0.45D, 0.04D
                );
            }
            this.remove(false);
        }
    }

    @Nullable
    private ServerPlayerEntity scanForVisiblePlayer(ServerWorld world) {
        List<ServerPlayerEntity> candidates = world.getEntitiesOfClass(
                ServerPlayerEntity.class,
                this.getBoundingBox().inflate(SIGHT_RANGE_NORMAL),
                HorrorEventHandler::isValidHorrorTarget
        );
        if (candidates.isEmpty()) {
            return null;
        }

        Vector3d rawForward = this.getViewVector(1.0F);
        if (rawForward.lengthSqr() <= 1.0E-6D) {
            return null;
        }
        Vector3d forward = rawForward.normalize();
        ServerPlayerEntity closest = null;
        double closestSq = Double.MAX_VALUE;

        for (ServerPlayerEntity player : candidates) {
            double distSq = this.distanceToSqr(player);
            boolean stealthy = player.isShiftKeyDown()
                    && HorrorEventHandler.getEffectiveLightLevel(world, player) < 8;
            double maxRange = (stealthy ? SIGHT_RANGE_SNEAKING_DARK : SIGHT_RANGE_NORMAL)
                    * EnvironmentAnalyzer.getStealthDetectionMultiplier(player);
            if (distSq > maxRange * maxRange || distSq >= closestSq) {
                continue;
            }

            // В упор (<= 4 блока) чувствует игрока с любой стороны
            boolean inCone = distSq <= 16.0D;
            if (!inCone) {
                Vector3d rawToPlayer = player.getEyePosition(1.0F).subtract(this.getEyePosition(1.0F));
                if (rawToPlayer.lengthSqr() <= 1.0E-6D) {
                    inCone = true;
                } else {
                    inCone = forward.dot(rawToPlayer.normalize()) > 0.20D;
                }
            }
            if (inCone && hasLineOfSightTo(world, player)) {
                closestSq = distSq;
                closest = player;
            }
        }
        return closest;
    }

    @Override
    public boolean canSee(Entity target) {
        return super.canSee(target)
                || HorrorEventHandler.hasDualRayLineOfSight(this, target, RayTraceContext.BlockMode.COLLIDER);
    }

    private boolean hasLineOfSightTo(ServerWorld world, PlayerEntity player) {
        return HorrorEventHandler.hasDualRayLineOfSight(this, player, RayTraceContext.BlockMode.VISUAL);
    }

    @Nullable
    private ServerPlayerEntity resolvePrey(ServerWorld world) {
        if (this.preyPlayerId != null) {
            PlayerEntity p = world.getPlayerByUUID(this.preyPlayerId);
            if (p instanceof ServerPlayerEntity) {
                return (ServerPlayerEntity) p;
            }
        }
        return null;
    }

    private void calmDownToLurking() {
        this.preyPlayerId = null;
        this.setTarget(null);
        this.setFrenzyState(STATE_LURKING);
        this.outOfSightTicks = 0;
        this.stuckTicks = 0;
    }

    private void vanishQuietly(ServerWorld world) {
        world.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                this.getX(), this.getY() + 1.2D, this.getZ(),
                18, 0.4D, 0.8D, 0.4D, 0.02D
        );
        this.remove();
    }

    private void facePosition(double tx, double ty, double tz) {
        double dx = tx - this.getX();
        double dy = ty - this.getEyeY();
        double dz = tz - this.getZ();
        double horizSq = dx * dx + dz * dz;
        if (horizSq + dy * dy <= 1.0E-6D) {
            return;
        }
        double horiz = MathHelper.sqrt(horizSq);
        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) (-(MathHelper.atan2(dy, horiz) * (180.0D / Math.PI)));
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            return;
        }
        this.yRot = yaw;
        this.yHeadRot = yaw;
        this.yBodyRot = yaw;
        this.xRot = MathHelper.clamp(pitch, -65.0F, 65.0F);
    }

    private void sendFrenzyCameraEffect(ServerPlayerEntity player, int screamerTicks, int shakeTicks) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        int day = (overworld != null)
                ? HorrorEventHandler.getEffectiveProgressionDay(overworld)
                : 1;
        HorrorWorldData data = HorrorWorldData.get(player.getLevel());
        int nightmareStart = ModConfig.getNightmareDayInterval();
        boolean nightmare = !data.isCurseCleared() && !data.isParkourActive()
                && day >= nightmareStart && day < ModConfig.getFinalParkourDay();
        boolean iSeeYou = ISeeYouTracker.isActiveFor(player.getUUID());
        int titleMode = (nightmare || data.isParkourActive())
                ? Math.max(1, Day15NightmareHandler.getCurrentWindowTitleMode())
                : 0;

        if (screamerTicks > 0) {
            ModNetworking.sendCinematicCue(
                    player,
                    com.theunseen.network.packet.CinematicCuePacket.CUE_SCREAMER_VARIANT,
                    Math.max(20, screamerTicks + 6),
                    1.0F,
                    1
            );
        }
        ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                day,
                iSeeYou,
                ISeeYouTracker.getCurrentDistance(player.getUUID()),
                ISeeYouTracker.isBehindYouPhase(player.getUUID()),
                nightmare,
                data.isParkourActive(),
                screamerTicks,
                shakeTicks,
                titleMode,
                iSeeYou || nightmare || data.isParkourActive(),
                data.isCurseCleared(),
                ""
        ), false);
    }

    @Nullable
    private BlockPos findNearestLitSoulCampfire(ServerWorld world, int radius) {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestSq = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radius * radius) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!world.isLoaded(pos)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(pos);
                    if (state.is(Blocks.SOUL_CAMPFIRE)
                            && state.hasProperty(BlockStateProperties.LIT)
                            && Boolean.TRUE.equals(state.getValue(BlockStateProperties.LIT))) {
                        double dSq = pos.distSqr(origin);
                        if (dSq < bestSq) {
                            bestSq = dSq;
                            best = pos.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vector3d motionMultiplier) {
        if ((this.isFrenzied() || this.isAlerting())
                && (state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH))) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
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
        float effectiveAmount = amount;
        boolean fireWeakness = (source != null && source.isFire()) || this.isOnFire();
        if (fireWeakness && Float.isFinite(effectiveAmount) && effectiveAmount > 0.0F) {
            effectiveAmount *= 1.75F;
            if (source != null && source.isFire() && !this.level.isClientSide) {
                this.setSecondsOnFire(Math.max(4, (this.getRemainingFireTicks() / 20) + 2));
                if (this.level instanceof ServerWorld) {
                    ((ServerWorld) this.level).sendParticles(
                            ParticleTypes.FLAME,
                            this.getX(), this.getY() + 1.2D, this.getZ(),
                            10, 0.35D, 0.65D, 0.35D, 0.05D
                    );
                }
            }
        }
        boolean damaged = super.hurt(source, effectiveAmount);
        if (damaged && !this.level.isClientSide) {
            if (fireWeakness && this.getHealth() < this.getMaxHealth() * 0.5F && source != null && source.getEntity() != null) {
                this.triggerRetreat(source.getEntity().position(), 45);
            } else if (source != null && source.getEntity() instanceof ServerPlayerEntity) {
                ServerPlayerEntity attacker = (ServerPlayerEntity) source.getEntity();
                if (!attacker.isCreative() && !attacker.isSpectator() && this.isLurking()) {
                    triggerAlertOnPlayer(attacker, true);
                }
            }
        }
        return damaged;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        // Не разбивается от собственных сверхбыстрых прыжков
        return false;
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
    protected float getWaterSlowDown() {
        return this.isFrenzied() ? 0.98F : super.getWaterSlowDown();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.FRENZIED_SHRIEK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.FRENZIED_SHRIEK.get();
    }

    @Override
    protected float getVoicePitch() {
        return 0.72F + this.random.nextFloat() * 0.25F;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FrenzyState", this.getFrenzyState());
        tag.putInt("LurkLifeTicks", this.lurkLifeTicks);
        if (this.preyPlayerId != null) {
            tag.putUUID("PreyPlayerId", this.preyPlayerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FrenzyState")) {
            int loadedState = MathHelper.clamp(tag.getInt("FrenzyState"), STATE_LURKING, STATE_RETREAT);
            if (loadedState == STATE_INVESTIGATE || loadedState == STATE_RETREAT) {
                loadedState = STATE_LURKING;
            }
            this.setFrenzyState(loadedState);
        }
        if (tag.contains("LurkLifeTicks")) {
            this.lurkLifeTicks = tag.getInt("LurkLifeTicks");
        }
        if (tag.hasUUID("PreyPlayerId")) {
            this.preyPlayerId = tag.getUUID("PreyPlayerId");
        }
    }
}
