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
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

/**
 * The Crawler — deformed subterranean ambush predator that clings to walls and ceilings,
 * stalks caves by sound, drops for lethal ambushes, and retreats from blinding light or ward totems.
 */
public class CrawlerEntity extends MonsterEntity {

    public static final int STATE_IDLE = 0;
    public static final int STATE_STALK_CEILING = 1;
    public static final int STATE_INVESTIGATE = 2;
    public static final int STATE_AMBUSH_DROP = 3;
    public static final int STATE_CHASE = 4;
    public static final int STATE_RETREAT = 5;

    public static final int FACE_FLOOR = 0;
    public static final int FACE_NORTH = 1;
    public static final int FACE_SOUTH = 2;
    public static final int FACE_WEST = 3;
    public static final int FACE_EAST = 4;
    public static final int FACE_CEILING = 5;

    private static final DataParameter<Integer> DATA_STATE =
            EntityDataManager.defineId(CrawlerEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_CLIMB_FACE =
            EntityDataManager.defineId(CrawlerEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ATTACK_TICKS =
            EntityDataManager.defineId(CrawlerEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPAWN_TICKS =
            EntityDataManager.defineId(CrawlerEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> DATA_CLIMBING =
            EntityDataManager.defineId(CrawlerEntity.class, DataSerializers.BOOLEAN);

    // Client-side smooth blend weights (zero heap allocation)
    public float animCrawlBlend = 0.0F;
    public float animAmbushBlend = 0.0F;
    public float animAttackBlend = 0.0F;
    public float animRetreatBlend = 0.0F;

    @Nullable
    private BlockPos investigateTarget = null;
    private int investigateTicks = 0;
    private int attackCooldown = 0;
    private int ambushCooldown = 0;
    private int retreatTicks = 0;
    private int idleLifeTicks = 0;

    public CrawlerEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 22;
        this.maxUpStep = 1.2F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 6.5D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    public static boolean canNaturalSpawn(EntityType<CrawlerEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld sw = (ServerWorld) world;
        if (!ModGameRules.canUnseenSpawn(sw)
                || !ModConfig.isDimensionAllowed(sw.dimension().location())) {
            return false;
        }
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(sw);
        if (effectiveDay < 4 && !ModConfig.isFastMode()) {
            return false;
        }
        if (pos.getY() > 62 && sw.canSeeSky(pos)) {
            return false;
        }
        return checkMonsterSpawnRules(type, world, reason, pos, random);
    }

    @Override
    protected PathNavigator createNavigation(World world) {
        return new ClimberPathNavigator(this, world);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new CrawlerAmbushAndChaseGoal(this));
        this.goalSelector.addGoal(2, new CrawlerInvestigateGoal(this));
        this.goalSelector.addGoal(3, new RandomWalkingGoal(this, 0.78D));
        this.goalSelector.addGoal(4, new LookAtGoal(this, PlayerEntity.class, 16.0F));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_IDLE);
        this.entityData.define(DATA_CLIMB_FACE, FACE_FLOOR);
        this.entityData.define(DATA_ATTACK_TICKS, 0);
        this.entityData.define(DATA_SPAWN_TICKS, 18);
        this.entityData.define(DATA_CLIMBING, false);
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.entityData.set(DATA_STATE, MathHelper.clamp(state, STATE_IDLE, STATE_RETREAT));
    }

    public int getClimbFace() {
        return this.entityData.get(DATA_CLIMB_FACE);
    }

    public int getAttackTicks() {
        return this.entityData.get(DATA_ATTACK_TICKS);
    }

    public int getSpawnTicks() {
        return this.entityData.get(DATA_SPAWN_TICKS);
    }

    @Override
    public boolean onClimbable() {
        return this.entityData.get(DATA_CLIMBING);
    }

    public void triggerRetreat(int ticks) {
        this.retreatTicks = Math.max(this.retreatTicks, ticks);
        this.setState(STATE_RETREAT);
    }

    public void alertToSound(BlockPos pos, @Nullable ServerPlayerEntity player) {
        if (this.level.isClientSide || pos == null || this.getState() == STATE_RETREAT) {
            return;
        }
        this.investigateTarget = pos.immutable();
        this.investigateTicks = 180;
        if (player != null && HorrorEventHandler.isValidHorrorTarget(player) && this.distanceToSqr(player) <= 196.0D) {
            this.setTarget(player);
            this.setState(STATE_CHASE);
        } else if (this.getState() == STATE_IDLE || this.getState() == STATE_STALK_CEILING) {
            this.setState(STATE_INVESTIGATE);
        }
    }

    public static void alertSoundNearby(ServerWorld world, BlockPos pos, double radius, @Nullable ServerPlayerEntity source) {
        if (world == null || pos == null) {
            return;
        }
        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(Math.min(48.0D, Math.max(2.0D, radius)));
        List<CrawlerEntity> crawlers = world.getEntitiesOfClass(CrawlerEntity.class, box, CrawlerEntity::isAlive);
        for (CrawlerEntity c : crawlers) {
            c.alertToSound(pos, source);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level.isClientSide) {
            int st = this.getState();
            Vector3d dm = this.getDeltaMovement();
            double hSq = dm.x * dm.x + dm.z * dm.z;
            this.animCrawlBlend = MathHelper.lerp(0.24F, this.animCrawlBlend,
                    (hSq > 0.0008D || this.onClimbable()) ? 1.0F : 0.0F);
            this.animAmbushBlend = MathHelper.lerp(0.28F, this.animAmbushBlend, (st == STATE_AMBUSH_DROP) ? 1.0F : 0.0F);
            this.animAttackBlend = MathHelper.lerp(0.32F, this.animAttackBlend, (this.getAttackTicks() > 0) ? 1.0F : 0.0F);
            this.animRetreatBlend = MathHelper.lerp(0.22F, this.animRetreatBlend, (st == STATE_RETREAT) ? 1.0F : 0.0F);
            return;
        }

        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.ambushCooldown > 0) this.ambushCooldown--;
        if (this.getAttackTicks() > 0) this.entityData.set(DATA_ATTACK_TICKS, this.getAttackTicks() - 1);
        if (this.getSpawnTicks() > 0) this.entityData.set(DATA_SPAWN_TICKS, this.getSpawnTicks() - 1);

        if (this.retreatTicks > 0) {
            this.retreatTicks--;
            if (this.retreatTicks == 0 && this.getState() == STATE_RETREAT) {
                this.setState(STATE_IDLE);
            }
        }

        // Wall/ceiling detection for climbing & orientation
        boolean hitWall = this.horizontalCollision;
        BlockPos abovePos = this.blockPosition().above();
        boolean nearCeiling = !this.level.isEmptyBlock(abovePos) && this.level.getBlockState(abovePos).getMaterial().isSolid();
        int face = FACE_FLOOR;
        boolean climb = hitWall;
        if (nearCeiling && (this.getState() == STATE_STALK_CEILING || this.verticalCollision)) {
            face = FACE_CEILING;
            climb = true;
            if (this.getState() == STATE_STALK_CEILING && this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().x, Math.max(0.02D, this.getDeltaMovement().y), this.getDeltaMovement().z);
            }
        } else if (hitWall) {
            if (!this.level.isEmptyBlock(this.blockPosition().north())) face = FACE_NORTH;
            else if (!this.level.isEmptyBlock(this.blockPosition().south())) face = FACE_SOUTH;
            else if (!this.level.isEmptyBlock(this.blockPosition().west())) face = FACE_WEST;
            else if (!this.level.isEmptyBlock(this.blockPosition().east())) face = FACE_EAST;
        }
        this.entityData.set(DATA_CLIMBING, climb);
        this.entityData.set(DATA_CLIMB_FACE, face);

        // Crawl sound rhythm
        Vector3d dmServer = this.getDeltaMovement();
        if (this.tickCount % 16 == 0 && (dmServer.x * dmServer.x + dmServer.z * dmServer.z) > 0.002D) {
            this.level.playSound(null, this.getX(), this.getY() + 0.3D, this.getZ(),
                    ModSounds.CRAWLER_CRAWL.get(), SoundCategory.HOSTILE, 0.72F, 0.85F + this.random.nextFloat() * 0.3F);
        }

        // Despawn cleanly if far from all players
        if (this.tickCount % 40 == 0) {
            PlayerEntity nearest = this.level.getNearestPlayer(this, 64.0D);
            if (nearest == null) {
                this.idleLifeTicks += 40;
                if (this.idleLifeTicks > 1800) {
                    this.remove();
                }
            } else {
                this.idleLifeTicks = 0;
                // Retreat from very bright direct sunlight outdoors
                if (this.level.isDay() && this.level.canSeeSky(this.blockPosition()) && !this.isPersistenceRequired()) {
                    this.triggerRetreat(100);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        this.entityData.set(DATA_ATTACK_TICKS, 14);
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean ok = entity.hurt(ModDamageSources.crawlerAmbush(this), dmg);
        if (ok && entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) entity;
            sp.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 0, false, true));
            SanityManager.adjustSanity(sp, -4.5F);
            this.level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                    ModSounds.CRAWLER_AMBUSH.get(), SoundCategory.HOSTILE, 1.8F, 0.9F);
        }
        return ok;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!Float.isFinite(amount) || amount <= 0.0F) {
            return false;
        }
        boolean hit = super.hurt(source, amount);
        if (hit && !this.level.isClientSide && this.getHealth() < this.getMaxHealth() * 0.25F && this.random.nextInt(3) == 0) {
            this.triggerRetreat(80);
        }
        return hit;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (!this.level.isClientSide && this.deathTime == 1) {
            this.level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                    ModSounds.CRAWLER_DEATH.get(), SoundCategory.HOSTILE, 1.8F, 0.92F);
        }
        if (this.level.isClientSide) {
            for (int i = 0; i < 4; i++) {
                this.level.addParticle(ModParticles.SHADOW_SMOKE.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        this.getY() + 0.3D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        0.0D, 0.04D, 0.0D);
            }
        }
        if (this.deathTime >= 20) {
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
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target instanceof PlayerEntity && super.canAttack(target);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CRAWLER_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CRAWLER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CRAWLER_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CrawlerState", this.getState());
        tag.putInt("ClimbFace", this.getClimbFace());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CrawlerState")) {
            this.setState(tag.getInt("CrawlerState"));
        }
        if (tag.contains("ClimbFace")) {
            this.entityData.set(DATA_CLIMB_FACE, MathHelper.clamp(tag.getInt("ClimbFace"), 0, 5));
        }
    }

    private static final class CrawlerAmbushAndChaseGoal extends Goal {
        private final CrawlerEntity crawler;
        private int pathTimer = 0;

        private CrawlerAmbushAndChaseGoal(CrawlerEntity crawler) {
            this.crawler = crawler;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!(this.crawler.level instanceof ServerWorld) || this.crawler.getState() == STATE_RETREAT) {
                return false;
            }
            LivingEntity tgt = this.crawler.getTarget();
            if (tgt instanceof ServerPlayerEntity && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) tgt)
                    && this.crawler.distanceToSqr(tgt) <= 32.0D * 32.0D) {
                return true;
            }
            PlayerEntity near = this.crawler.level.getNearestPlayer(this.crawler, 20.0D);
            if (near instanceof ServerPlayerEntity && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) near)) {
                double maxDist = near.isShiftKeyDown() ? 10.0D : 20.0D;
                if (this.crawler.distanceToSqr(near) <= maxDist * maxDist && this.crawler.canSee(near)) {
                    this.crawler.setTarget(near);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity tgt = this.crawler.getTarget();
            return this.crawler.getState() != STATE_RETREAT
                    && tgt instanceof ServerPlayerEntity
                    && HorrorEventHandler.isValidHorrorTarget((ServerPlayerEntity) tgt)
                    && this.crawler.distanceToSqr(tgt) <= 36.0D * 36.0D;
        }

        @Override
        public void start() {
            this.crawler.setState(STATE_CHASE);
            this.pathTimer = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.crawler.getTarget();
            if (!(target instanceof ServerPlayerEntity)) {
                return;
            }
            this.crawler.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dSq = this.crawler.distanceToSqr(target);

            // Leap ambush when closing in from mid-range
            if (this.crawler.ambushCooldown <= 0 && dSq > 9.0D && dSq <= 42.0D && this.crawler.canSee(target)) {
                Vector3d diff = target.position().subtract(this.crawler.position());
                double hLen = Math.max(0.01D, Math.sqrt(diff.x * diff.x + diff.z * diff.z));
                double vx = MathHelper.clamp((diff.x / hLen) * 0.78D, -1.2D, 1.2D);
                double vz = MathHelper.clamp((diff.z / hLen) * 0.78D, -1.2D, 1.2D);
                double vy = (this.crawler.getClimbFace() == FACE_CEILING) ? -0.18D : 0.42D;
                if (Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz)) {
                    this.crawler.setDeltaMovement(vx, vy, vz);
                    this.crawler.setState(STATE_AMBUSH_DROP);
                    this.crawler.ambushCooldown = 140;
                    this.crawler.level.playSound(null, this.crawler.getX(), this.crawler.getY() + 0.5D, this.crawler.getZ(),
                            ModSounds.CRAWLER_AMBUSH.get(), SoundCategory.HOSTILE, 1.9F, 0.95F);
                }
            } else if (this.crawler.getState() == STATE_AMBUSH_DROP && this.crawler.isOnGround()) {
                this.crawler.setState(STATE_CHASE);
            }

            if (--this.pathTimer <= 0) {
                this.pathTimer = 6;
                this.crawler.getNavigation().moveTo(target, 1.28D);
            }

            if (dSq <= 2.3D * 2.3D && this.crawler.attackCooldown <= 0 && this.crawler.canSee(target)) {
                this.crawler.doHurtTarget(target);
                this.crawler.attackCooldown = 22;
            }
        }

        @Override
        public void stop() {
            this.crawler.setTarget(null);
            if (this.crawler.getState() != STATE_RETREAT) {
                this.crawler.setState(STATE_IDLE);
            }
        }
    }

    private static final class CrawlerInvestigateGoal extends Goal {
        private final CrawlerEntity crawler;
        private int pathTimer = 0;

        private CrawlerInvestigateGoal(CrawlerEntity crawler) {
            this.crawler = crawler;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.crawler.investigateTarget != null
                    && this.crawler.investigateTicks > 0
                    && this.crawler.getState() == STATE_INVESTIGATE;
        }

        @Override
        public void tick() {
            this.crawler.investigateTicks--;
            if (this.crawler.investigateTarget == null) {
                return;
            }
            if (--this.pathTimer <= 0) {
                this.pathTimer = 8;
                this.crawler.getNavigation().moveTo(
                        this.crawler.investigateTarget.getX() + 0.5D,
                        this.crawler.investigateTarget.getY(),
                        this.crawler.investigateTarget.getZ() + 0.5D,
                        1.0D
                );
            }
            if (this.crawler.blockPosition().distSqr(this.crawler.investigateTarget) <= 4.0D
                    || this.crawler.investigateTicks <= 0) {
                this.crawler.investigateTarget = null;
                this.crawler.setState(STATE_STALK_CEILING);
            }
        }
    }
}
