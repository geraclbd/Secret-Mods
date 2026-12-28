package com.theunseen.entity;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorParkourManager;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.ForcedLookPacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

public class HorrorGodEntity extends MonsterEntity {
    private boolean deathRewardsHandled;

    public static final int PHASE_SUPPRESSION = 1;  // Phase 1: Awakening (100%–75% HP)
    public static final int PHASE_DARK_HUNT = 2;    // Phase 2: Space Warp (75%–50% HP)
    public static final int PHASE_HUNT_SHATTER = 3; // Phase 3: Hunt & Arena Shatter (50%–25% HP)
    public static final int PHASE_GOD_AGONY = 4;    // Phase 4: Final Form (<25% HP)

    public static final int CAST_NONE = 0;
    public static final int CAST_SHOCKWAVE = 1;
    public static final int CAST_SUMMON = 2;
    public static final int CAST_GAZE_LIGHTNING = 3;
    public static final int CAST_SPACE_WARP = 4;
    public static final int CAST_ARENA_SHATTER = 5;
    public static final int CAST_CATACLYSM = 6;
    public static final int CAST_WINDUP_TICKS = 18;

    private static final float MAX_DAMAGE_PER_HIT = 25.0F;
    private static final int MAX_CUSTOM_DEATH_TICKS = 54;
    private static final int MAX_IDLE_DESPAWN_TICKS = 3600;

    private static final DataParameter<Integer> DATA_ROAR_TICKS =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_PHASE =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_CAST_TYPE =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_CAST_TICKS =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_ATTACK_ANIM_TICKS =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_SPAWN_ANIM_TICKS =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_INTRO_TICKS =
            EntityDataManager.defineId(HorrorGodEntity.class, DataSerializers.INT);

    // Client-side zero-allocation smooth animation blend weights
    public float animRoarBlend = 0.0F;
    public float animCastBlend = 0.0F;
    public float animAttackBlend = 0.0F;
    public float animHurtBlend = 0.0F;

    private static final String[] BOSS_TAUNTS = new String[]{
            "§4§l[БОГ УЖАСА]: §cТы действительно думал, что сможешь убежать?",
            "§4§l[БОГ УЖАСА]: §cТвои Сердца бьются громче с каждой секундой...",
            "§4§l[БОГ УЖАСА]: §cПосмотри мне в глаза.",
            "§4§l[БОГ УЖАСА]: §cДвадцать дней привели тебя в мою бездну."
    };

    private final ServerBossInfo bossEvent = (ServerBossInfo) new ServerBossInfo(
            new TranslationTextComponent("entity.theunseen.horror_god")
                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
            BossInfo.Color.RED,
            BossInfo.Overlay.NOTCHED_6
    ).setDarkenScreen(true).setCreateWorldFog(true);

    @Nullable
    private BlockPos altarAnchor;
    private int tauntCooldown = 140;
    private int shieldHintCooldown = 0;
    private int combatGraceTicks = 0;
    private int meleeCooldown = 25;
    private int shadowStepCooldown = 110;
    private int shockwaveCooldown = 140;
    private int summonCooldown = 220;
    private int gazeLightningCooldown = 140;
    private int darknessAuraCooldown = 60;
    private int spaceWarpCooldown = 180;
    private int arenaShatterCooldown = 220;
    private int cataclysmCooldown = 200;
    private int idleWithoutTargetTicks = 0;

    public HorrorGodEntity(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
        this.xpReward = 250;
        this.setNoGravity(true);
        this.bossEvent.setVisible(false);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new GodCombatFlightGoal(this));
        this.goalSelector.addGoal(2, new ShadowStepGoal(this));
        this.goalSelector.addGoal(3, new ShockwaveRoarGoal(this));
        this.goalSelector.addGoal(4, new SummonHorrorsGoal(this));
        this.goalSelector.addGoal(5, new SpaceWarpGoal(this));
        this.goalSelector.addGoal(6, new ArenaShatterGoal(this));
        this.goalSelector.addGoal(7, new CataclysmBarrageGoal(this));
        this.goalSelector.addGoal(8, new GazePullAndLightningGoal(this));
    }

    public void setAltarAnchor(BlockPos pos) {
        this.altarAnchor = pos.immutable();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ROAR_TICKS, 0);
        this.entityData.define(DATA_PHASE, PHASE_SUPPRESSION);
        this.entityData.define(DATA_CAST_TYPE, CAST_NONE);
        this.entityData.define(DATA_CAST_TICKS, 0);
        this.entityData.define(DATA_ATTACK_ANIM_TICKS, 0);
        this.entityData.define(DATA_SPAWN_ANIM_TICKS, 30);
        this.entityData.define(DATA_INTRO_TICKS, 55);
    }

    public int getRoarTicks() {
        return this.entityData.get(DATA_ROAR_TICKS);
    }

    public int getBossPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public int getCastType() {
        return this.entityData.get(DATA_CAST_TYPE);
    }

    public int getCastTicks() {
        return this.entityData.get(DATA_CAST_TICKS);
    }

    public int getAttackAnimTicks() {
        return this.entityData.get(DATA_ATTACK_ANIM_TICKS);
    }

    public int getSpawnAnimTicks() {
        return this.entityData.get(DATA_SPAWN_ANIM_TICKS);
    }

    public int getIntroTicks() {
        return this.entityData.get(DATA_INTRO_TICKS);
    }

    private void beginCast(int castType, int ticks) {
        if (!this.level.isClientSide) {
            this.entityData.set(DATA_CAST_TYPE, castType);
            this.entityData.set(DATA_CAST_TICKS, Math.max(1, ticks));
        }
    }

    private void endCast() {
        if (!this.level.isClientSide) {
            this.entityData.set(DATA_CAST_TYPE, CAST_NONE);
            this.entityData.set(DATA_CAST_TICKS, 0);
        }
    }

    private void setBossPhase(int phase) {
        this.entityData.set(DATA_PHASE, MathHelper.clamp(phase, PHASE_SUPPRESSION, PHASE_GOD_AGONY));
    }

    public void triggerRoarAnim(int ticks) {
        if (!this.level.isClientSide) {
            this.entityData.set(DATA_ROAR_TICKS, Math.max(this.getRoarTicks(), ticks));
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Nullable
    private ServerPlayerEntity findPrimaryFocus(ServerWorld serverWorld, double range) {
        List<ServerPlayerEntity> nearbyPlayers = serverWorld.getEntitiesOfClass(
                ServerPlayerEntity.class,
                this.getBoundingBox().inflate(range),
                p -> p.isAlive() && !p.isSpectator()
        );
        if (nearbyPlayers.isEmpty()) {
            return null;
        }
        ServerPlayerEntity bestSurvival = null;
        double bestSq = Double.MAX_VALUE;
        for (ServerPlayerEntity p : nearbyPlayers) {
            if (!p.isCreative()) {
                double dSq = this.distanceToSqr(p);
                if (dSq < bestSq) {
                    bestSq = dSq;
                    bestSurvival = p;
                }
            }
        }
        return (bestSurvival != null) ? bestSurvival : nearbyPlayers.get(0);
    }

    private void updateBossPhase(ServerWorld serverWorld, List<ServerPlayerEntity> nearbyPlayers) {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        int current = this.getBossPhase();
        int desired = (ratio <= 0.25F) ? PHASE_GOD_AGONY
                : ((ratio <= 0.50F) ? PHASE_HUNT_SHATTER
                : ((ratio <= 0.75F) ? PHASE_DARK_HUNT : PHASE_SUPPRESSION));

        if (desired > current) {
            this.setBossPhase(desired);
            if (desired == PHASE_DARK_HUNT) {
                this.bossEvent.setColor(BossInfo.Color.PURPLE);
                this.bossEvent.setOverlay(BossInfo.Overlay.NOTCHED_10);
                this.triggerRoarAnim(40);
                this.spaceWarpCooldown = 30;
                this.darknessAuraCooldown = 15;
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 3.0D, this.getZ(),
                        ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 3.0F, 0.58F
                );
                for (ServerPlayerEntity p : nearbyPlayers) {
                    p.sendMessage(
                            new TranslationTextComponent("message.theunseen.boss_phase_2")
                                    .withStyle(TextFormatting.DARK_PURPLE, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                    if (HorrorEventHandler.isValidHorrorTarget(p)) {
                        p.addEffect(new EffectInstance(Effects.BLINDNESS, 45, 0, false, true));
                    }
                }
            } else if (desired == PHASE_HUNT_SHATTER) {
                this.bossEvent.setColor(BossInfo.Color.YELLOW);
                this.bossEvent.setOverlay(BossInfo.Overlay.NOTCHED_12);
                this.triggerRoarAnim(42);
                this.summonCooldown = 30;
                this.arenaShatterCooldown = 25;
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 3.0D, this.getZ(),
                        ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 3.2F, 0.52F
                );
                for (ServerPlayerEntity p : nearbyPlayers) {
                    p.sendMessage(
                            new TranslationTextComponent("message.theunseen.boss_phase_3")
                                    .withStyle(TextFormatting.GOLD, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                }
            } else if (desired == PHASE_GOD_AGONY) {
                this.bossEvent.setColor(BossInfo.Color.RED);
                this.bossEvent.setOverlay(BossInfo.Overlay.PROGRESS);
                this.triggerRoarAnim(50);
                this.shockwaveCooldown = 30;
                this.shadowStepCooldown = 45;
                this.cataclysmCooldown = 25;
                serverWorld.playSound(
                        null, this.getX(), this.getY() + 3.0D, this.getZ(),
                        ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 3.4F, 0.45F
                );
                serverWorld.sendParticles(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX(), this.getY() + 3.2D, this.getZ(),
                        55, 2.5D, 2.8D, 2.5D, 0.14D
                );
                for (ServerPlayerEntity p : nearbyPlayers) {
                    p.sendMessage(
                            new TranslationTextComponent("message.theunseen.boss_phase_4")
                                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                }
            }
        }
    }

    @Override
    public void aiStep() {
        // Гарантируем валидный якорь и фазу даже при прямом /summon без finalizeSpawn
        if (!this.level.isClientSide) {
            if (this.altarAnchor == null) {
                this.altarAnchor = this.blockPosition();
            }
            if (this.getBossPhase() < PHASE_SUPPRESSION || this.getBossPhase() > PHASE_GOD_AGONY) {
                this.setBossPhase(PHASE_SUPPRESSION);
            }
        }
        super.aiStep();
        this.setNoGravity(true);
        this.fallDistance = 0.0F;

        if (this.level.isClientSide) {
            this.animRoarBlend = MathHelper.lerp(0.24F, this.animRoarBlend, (this.getRoarTicks() > 0) ? 1.0F : 0.0F);
            this.animCastBlend = MathHelper.lerp(0.24F, this.animCastBlend, (this.getCastType() != CAST_NONE) ? 1.0F : 0.0F);
            this.animAttackBlend = MathHelper.lerp(0.32F, this.animAttackBlend, (this.getAttackAnimTicks() > 0) ? 1.0F : 0.0F);
            this.animHurtBlend = MathHelper.lerp(0.32F, this.animHurtBlend, (this.hurtTime > 0) ? 1.0F : 0.0F);
            return;
        }

        ServerWorld serverWorld = (ServerWorld) this.level;
        this.bossEvent.setPercent(MathHelper.clamp(this.getHealth() / Math.max(1.0F, this.getMaxHealth()), 0.0F, 1.0F));

        int roar = this.getRoarTicks();
        if (roar > 0) {
            this.entityData.set(DATA_ROAR_TICKS, roar - 1);
        }
        int atkAnim = this.getAttackAnimTicks();
        if (atkAnim > 0) {
            this.entityData.set(DATA_ATTACK_ANIM_TICKS, atkAnim - 1);
        }
        int spnAnim = this.getSpawnAnimTicks();
        if (spnAnim > 0) {
            this.entityData.set(DATA_SPAWN_ANIM_TICKS, spnAnim - 1);
        }
        int intro = this.getIntroTicks();
        if (intro > 0) {
            this.entityData.set(DATA_INTRO_TICKS, intro - 1);
        }
        int castTicks = this.getCastTicks();
        if (castTicks > 0) {
            this.entityData.set(DATA_CAST_TICKS, castTicks - 1);
        }
        if (this.shieldHintCooldown > 0) this.shieldHintCooldown--;
        if (this.meleeCooldown > 0) this.meleeCooldown--;
        if (this.shadowStepCooldown > 0) this.shadowStepCooldown--;
        if (this.shockwaveCooldown > 0) this.shockwaveCooldown--;
        if (this.summonCooldown > 0) this.summonCooldown--;
        if (this.gazeLightningCooldown > 0) this.gazeLightningCooldown--;
        if (this.darknessAuraCooldown > 0) this.darknessAuraCooldown--;
        if (this.spaceWarpCooldown > 0) this.spaceWarpCooldown--;
        if (this.arenaShatterCooldown > 0) this.arenaShatterCooldown--;
        if (this.cataclysmCooldown > 0) this.cataclysmCooldown--;

        if (this.altarAnchor == null) {
            this.altarAnchor = this.blockPosition();
        }

        // Постоянный шлейф частиц (усиливается в Фазе 3 — Агония Бога)
        int phase = this.getBossPhase();
        if (this.tickCount % 2 == 0) {
            serverWorld.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    this.getX(), this.getY() + 3.0D, this.getZ(),
                    phase >= PHASE_GOD_AGONY ? 7 : 4, 1.1D, 2.2D, 1.1D, 0.02D
            );
            serverWorld.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    this.getX(), this.getY() + 3.8D, this.getZ(),
                    phase >= PHASE_GOD_AGONY ? 10 : 6, 1.5D, 2.4D, 1.5D, 0.04D
            );
            if (phase >= PHASE_GOD_AGONY) {
                serverWorld.sendParticles(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX(), this.getY() + 3.0D, this.getZ(),
                        4, 1.4D, 2.0D, 1.4D, 0.04D
                );
            } else {
                serverWorld.sendParticles(
                        ParticleTypes.ASH,
                        this.getX(), this.getY() + 2.5D, this.getZ(),
                        5, 1.5D, 2.0D, 1.5D, 0.02D
                );
            }
        }

        // Жёсткий кап: максимум 1 живой HorrorGodEntity на активный бой
        HorrorWorldData worldData = HorrorWorldData.get(serverWorld);
        if (this.tickCount % 40 == 0) {
            List<HorrorGodEntity> duplicates = serverWorld.getEntitiesOfClass(
                    HorrorGodEntity.class,
                    this.getBoundingBox().inflate(64.0D),
                    e -> e != this && e.isAlive()
            );
            if (!duplicates.isEmpty()) {
                boolean thisIsTracked = this.getUUID().equals(worldData.getHorrorGodUuid());
                for (HorrorGodEntity other : duplicates) {
                    boolean otherIsTracked = other.getUUID().equals(worldData.getHorrorGodUuid());
                    if (otherIsTracked && !thisIsTracked) {
                        this.bossEvent.removeAllPlayers();
                        this.remove();
                        return;
                    }
                    if (!otherIsTracked && !thisIsTracked && this.tickCount < other.tickCount) {
                        this.bossEvent.removeAllPlayers();
                        this.remove();
                        return;
                    }
                }
            }
        }

        List<ServerPlayerEntity> nearbyPlayers = serverWorld.getEntitiesOfClass(
                ServerPlayerEntity.class,
                this.getBoundingBox().inflate(32.0D),
                p -> p.isAlive() && !p.isSpectator()
        );
        if (!nearbyPlayers.isEmpty()) {
            this.idleWithoutTargetTicks = 0;
            this.combatGraceTicks = 120;
            if (!this.bossEvent.isVisible()) {
                this.bossEvent.setVisible(true);
            }
            updateBossPhase(serverWorld, nearbyPlayers);
            phase = this.getBossPhase();
        } else {
            this.idleWithoutTargetTicks++;
            boolean isParkourBoss = worldData.isParkourActive() && this.getUUID().equals(worldData.getHorrorGodUuid());
            if (!isParkourBoss && this.idleWithoutTargetTicks >= MAX_IDLE_DESPAWN_TICKS) {
                this.bossEvent.removeAllPlayers();
                this.remove();
                return;
            }
            if (this.combatGraceTicks > 0) {
                this.combatGraceTicks--;
            }
            if (this.combatGraceTicks <= 0 && this.bossEvent.isVisible()) {
                this.bossEvent.setVisible(false);
            }
            // Плавное ожидание над алтарём вне боя
            double hoverY = this.altarAnchor.getY() + 2.2D + Math.sin(this.tickCount * 0.06D) * 0.75D;
            double targetX = this.altarAnchor.getX() + 0.5D + Math.cos(this.tickCount * 0.025D) * 2.0D;
            double targetZ = this.altarAnchor.getZ() + 0.5D + Math.sin(this.tickCount * 0.025D) * 2.0D;
            double hx = (targetX - this.getX()) * 0.08D;
            double hy = (hoverY - this.getY()) * 0.08D;
            double hz = (targetZ - this.getZ()) * 0.08D;
            if (Double.isFinite(hx) && Double.isFinite(hy) && Double.isFinite(hz)) {
                this.setDeltaMovement(
                        MathHelper.clamp(hx, -2.5D, 2.5D),
                        MathHelper.clamp(hy, -2.5D, 2.5D),
                        MathHelper.clamp(hz, -2.5D, 2.5D)
                );
            }
            return;
        }

        // Подавляем Night Vision рядом с Богом Ужаса
        for (ServerPlayerEntity p : nearbyPlayers) {
            if (p.hasEffect(Effects.NIGHT_VISION)) {
                p.removeEffect(Effects.NIGHT_VISION);
            }
        }

        // Фаза 2+: пульсирующая аура Тьмы в радиусе 32 блоков
        if (phase >= PHASE_DARK_HUNT && this.darknessAuraCooldown <= 0) {
            for (ServerPlayerEntity p : nearbyPlayers) {
                if (HorrorEventHandler.isValidHorrorTarget(p)) {
                    p.addEffect(new EffectInstance(Effects.BLINDNESS, 55, 0, false, true));
                }
            }
            this.darknessAuraCooldown = (phase >= PHASE_GOD_AGONY) ? 90 : 120;
        }

        // Обращения в чат
        if (--this.tauntCooldown <= 0) {
            String taunt = BOSS_TAUNTS[this.random.nextInt(BOSS_TAUNTS.length)];
            for (ServerPlayerEntity p : nearbyPlayers) {
                p.sendMessage(new StringTextComponent(taunt), Util.NIL_UUID);
            }
            serverWorld.playSound(
                    null, this.getX(), this.getY() + 3.0D, this.getZ(),
                    ModSounds.GOD_AMBIENT.get(), SoundCategory.HOSTILE, 2.1F, 0.72F
            );
            this.tauntCooldown = (phase >= PHASE_GOD_AGONY) ? 140 : (190 + this.random.nextInt(100));
        }

        ServerPlayerEntity focus = findPrimaryFocus(serverWorld, 32.0D);
        if (focus != null) {
            faceEntitySafe(focus);
        }
    }

    private void faceEntitySafe(Entity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz > 1.0E-6D) {
            float computedYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            if (Float.isFinite(computedYaw)) {
                this.yRot = computedYaw;
                this.yHeadRot = computedYaw;
                this.yBodyRot = computedYaw;
            }
        }
    }

    @Override
    public void knockback(float strength, double ratioX, double ratioZ) {
        if (this.getBossPhase() >= PHASE_GOD_AGONY) {
            return;
        }
        super.knockback(strength, ratioX, ratioZ);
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
        // Бог Ужаса не застревает в паутине и кустах ягод
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        }
        if (Float.isNaN(amount) || Float.isInfinite(amount) || amount <= 0.0F) {
            return false;
        }

        // Неуязвим к молниям, падению, утоплению, удушью, взрывам, огню, лаве, наковальням и ловушкам
        if (source == DamageSource.LIGHTNING_BOLT || source == DamageSource.FALL
                || source.isFire() || source == DamageSource.DROWN || source == DamageSource.IN_WALL
                || source == DamageSource.CRAMMING || source == DamageSource.ANVIL
                || source == DamageSource.FALLING_BLOCK || source == DamageSource.SWEET_BERRY_BUSH
                || source == DamageSource.CACTUS || source == DamageSource.HOT_FLOOR
                || "thorns".equals(source.getMsgId())
                || source.isExplosion()) {
            return false;
        }

        ServerWorld serverWorld = (ServerWorld) this.level;
        // Фаза 3 (Агония Бога): полное игнорирование стрел и снарядов
        if (this.getBossPhase() >= PHASE_GOD_AGONY && source.isProjectile()) {
            serverWorld.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    this.getX(), this.getY() + 3.0D, this.getZ(),
                    10, 0.8D, 1.4D, 0.8D, 0.05D
            );
            serverWorld.sendParticles(
                    ParticleTypes.CRIT,
                    this.getX(), this.getY() + 3.0D, this.getZ(),
                    8, 0.6D, 1.2D, 0.6D, 0.08D
            );
            serverWorld.playSound(
                    null, this.getX(), this.getY() + 2.8D, this.getZ(),
                    SoundEvents.SHIELD_BLOCK, SoundCategory.HOSTILE, 1.6F, 0.45F
            );
            return false;
        }

        HorrorWorldData data = HorrorWorldData.get(serverWorld);
        // Пока целы 3 Сердца Ужаса на колоннах активного паркура — Бог Ужаса неуязвим
        if (source != DamageSource.OUT_OF_WORLD
                && data.isParkourActive()
                && this.getUUID().equals(data.getHorrorGodUuid())
                && data.getRemainingHeartsCount() > 0) {
            if (source.getEntity() instanceof ServerPlayerEntity && this.shieldHintCooldown <= 0) {
                ServerPlayerEntity attacker = (ServerPlayerEntity) source.getEntity();
                attacker.sendMessage(
                        new TranslationTextComponent("message.theunseen.boss_invulnerable", data.getRemainingHeartsCount())
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
                this.shieldHintCooldown = 30;
            }
            serverWorld.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    this.getX(), this.getY() + 3.0D, this.getZ(),
                    15, 1.4D, 2.0D, 1.4D, 0.08D
            );
            return false;
        }

        // Лимит урона за один удар (максимум 25 ед.) против ваншота
        float cappedAmount = (source == DamageSource.OUT_OF_WORLD)
                ? amount
                : Math.min(amount, MAX_DAMAGE_PER_HIT);

        boolean hurt = super.hurt(source, cappedAmount);
        if (hurt) {
            this.combatGraceTicks = 120;
            this.bossEvent.setVisible(true);
            this.triggerRoarAnim(20);
        }
        return hurt;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (!this.level.isClientSide && this.deathTime == 1) {
            this.level.playSound(
                    null,
                    this.getX(), this.getY() + 3.0D, this.getZ(),
                    ModSounds.GOD_DEATH.get(), SoundCategory.HOSTILE, 3.2F, 0.90F
            );
        }
        if (this.level.isClientSide) {
            for (int i = 0; i < 8; i++) {
                this.level.addParticle(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 2.2D,
                        this.getY() + 0.4D + this.random.nextDouble() * 5.8D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 2.2D,
                        (this.random.nextDouble() - 0.5D) * 0.12D,
                        0.06D + this.random.nextDouble() * 0.06D,
                        (this.random.nextDouble() - 0.5D) * 0.12D
                );
            }
            for (int i = 0; i < 5; i++) {
                this.level.addParticle(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D,
                        this.getY() + 0.8D + this.random.nextDouble() * 5.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D,
                        (this.random.nextDouble() - 0.5D) * 0.09D,
                        0.05D,
                        (this.random.nextDouble() - 0.5D) * 0.09D
                );
            }
        }
        if (this.deathTime >= MAX_CUSTOM_DEATH_TICKS) {
            if (!this.level.isClientSide && this.level instanceof ServerWorld) {
                ServerWorld sw = (ServerWorld) this.level;
                sw.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.getX(), this.getY() + 3.2D, this.getZ(),
                        65, 1.6D, 2.6D, 1.6D, 0.08D
                );
                sw.sendParticles(
                        ModParticles.BLOOD_MIST.get(),
                        this.getX(), this.getY() + 3.2D, this.getZ(),
                        40, 1.4D, 2.2D, 1.4D, 0.06D
                );
            }
            this.remove(false);
        }
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level.isClientSide && this.level instanceof ServerWorld && !deathRewardsHandled) {
            deathRewardsHandled = true;
            this.bossEvent.removeAllPlayers();
            ServerWorld serverWorld = (ServerWorld) this.level;
            ServerWorld overworld = serverWorld.getServer().getLevel(World.OVERWORLD);
            boolean wasActiveParkourBoss = false;
            if (overworld != null) {
                HorrorWorldData data = HorrorWorldData.get(overworld);
                if (data.isParkourActive() && this.getUUID().equals(data.getHorrorGodUuid())) {
                    wasActiveParkourBoss = true;
                    HorrorParkourManager.onHorrorGodDefeated(overworld, this);
                }
            }
            if (!wasActiveParkourBoss && cause.getEntity() instanceof ServerPlayerEntity) {
                this.spawnAtLocation(ModItems.EYE_OF_HORROR_GOD.get());
            }
        }
    }

    @Override
    public void remove(boolean keepData) {
        super.remove(keepData);
        if (!this.level.isClientSide) {
            this.bossEvent.removeAllPlayers();
        }
    }

    @Override
    public boolean canSee(Entity target) {
        return super.canSee(target)
                || HorrorEventHandler.hasDualRayLineOfSight(this, target, net.minecraft.util.math.RayTraceContext.BlockMode.COLLIDER);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeAffected(EffectInstance effect) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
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

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GOD_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.GOD_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GOD_DEATH.get();
    }

    @Override
    protected float getVoicePitch() {
        return 0.85F + this.random.nextFloat() * 0.14F;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BossPhase", this.getBossPhase());
        if (this.altarAnchor != null) {
            tag.putInt("AnchorX", this.altarAnchor.getX());
            tag.putInt("AnchorY", this.altarAnchor.getY());
            tag.putInt("AnchorZ", this.altarAnchor.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BossPhase")) {
            this.setBossPhase(tag.getInt("BossPhase"));
        }
        if (tag.contains("AnchorX") && tag.contains("AnchorY") && tag.contains("AnchorZ")) {
            this.altarAnchor = new BlockPos(
                    tag.getInt("AnchorX"),
                    tag.getInt("AnchorY"),
                    tag.getInt("AnchorZ")
            );
        }
    }

    // ==================== МНОГОФАЗНЫЕ ЦЕЛИ ИИ БОГА УЖАСА ====================

    /**
     * Плавное 3D-преследование и зависание вокруг цели (ускоряется в Фазе 3 — Агония Бога).
     */
    private static final class GodCombatFlightGoal extends Goal {
        private final HorrorGodEntity boss;

        private GodCombatFlightGoal(HorrorGodEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.boss.level instanceof ServerWorld && this.boss.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            if (!this.boss.isAlive()) {
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 34.0D);
            if (focus == null || !focus.isAlive() || this.boss.altarAnchor == null) {
                return;
            }

            int phase = this.boss.getBossPhase();
            boolean parkourActive = HorrorWorldData.get(world).isParkourActive();
            double speedFactor = (phase >= PHASE_GOD_AGONY) ? 0.16D : ((phase == PHASE_DARK_HUNT) ? 0.10D : 0.075D);
            double orbitRadius = (phase >= PHASE_GOD_AGONY) ? 1.8D : 3.2D;

            double desiredX = focus.getX() + Math.cos(this.boss.tickCount * 0.04D) * orbitRadius;
            double desiredZ = focus.getZ() + Math.sin(this.boss.tickCount * 0.04D) * orbitRadius;
            double desiredY = focus.getY() + (phase >= PHASE_GOD_AGONY ? 1.1D : 2.1D)
                    + Math.sin(this.boss.tickCount * 0.08D) * 0.6D;

            if (parkourActive) {
                desiredX = MathHelper.clamp(desiredX, this.boss.altarAnchor.getX() - 6.0D, this.boss.altarAnchor.getX() + 7.0D);
                desiredZ = MathHelper.clamp(desiredZ, this.boss.altarAnchor.getZ() - 6.0D, this.boss.altarAnchor.getZ() + 7.0D);
                desiredY = MathHelper.clamp(desiredY, this.boss.altarAnchor.getY() + 0.5D, this.boss.altarAnchor.getY() + 5.5D);
            }

            double vx = (desiredX - this.boss.getX()) * speedFactor;
            double vy = (desiredY - this.boss.getY()) * speedFactor;
            double vz = (desiredZ - this.boss.getZ()) * speedFactor;
            if (Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz)) {
                double maxSpeed = (phase >= PHASE_GOD_AGONY) ? 0.52D : 0.30D;
                this.boss.setDeltaMovement(
                        MathHelper.clamp(vx, -maxSpeed, maxSpeed),
                        MathHelper.clamp(vy, -maxSpeed, maxSpeed),
                        MathHelper.clamp(vz, -maxSpeed, maxSpeed)
                );
            }

            // Ближняя атака при сближении
            if (this.boss.meleeCooldown <= 0 && HorrorEventHandler.isValidHorrorTarget(focus)
                    && this.boss.distanceToSqr(focus) <= 3.6D * 3.6D) {
                float dmg = (phase >= PHASE_GOD_AGONY) ? 11.0F : 7.5F;
                this.boss.entityData.set(DATA_ATTACK_ANIM_TICKS, 14);
                focus.hurt(ModDamageSources.horrorGodWrath(this.boss), dmg);
                focus.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 45, 0, false, true));
                world.playSound(
                        null, this.boss.getX(), this.boss.getY() + 2.4D, this.boss.getZ(),
                        ModSounds.UNSEEN_ATTACK.get(), SoundCategory.HOSTILE, 2.0F, 0.62F
                );
                this.boss.meleeCooldown = (phase >= PHASE_GOD_AGONY) ? 18 : 30;
            }
        }
    }

    /**
     * Фаза 1+: телепортация за спину игрока, если тот пытается разорвать дистанцию.
     */
    private static final class ShadowStepGoal extends Goal {
        private final HorrorGodEntity boss;

        private ShadowStepGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            if (!(this.boss.level instanceof ServerWorld) || this.boss.shadowStepCooldown > 0) {
                return false;
            }
            ServerPlayerEntity focus = this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 36.0D);
            if (focus == null || !HorrorEventHandler.isValidHorrorTarget(focus)) {
                return false;
            }
            double triggerDist = (this.boss.getBossPhase() >= PHASE_GOD_AGONY) ? 8.0D : 11.0D;
            return this.boss.distanceToSqr(focus) >= triggerDist * triggerDist;
        }

        @Override
        public void start() {
            if (!this.boss.isAlive()) {
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 36.0D);
            if (focus == null || !focus.isAlive() || !HorrorEventHandler.isValidHorrorTarget(focus)) {
                return;
            }

            Vector3d look = focus.getLookAngle();
            double lx = look.x;
            double lz = look.z;
            double hLenSq = lx * lx + lz * lz;
            if (hLenSq <= 1.0E-6D) {
                lx = 0.0D;
                lz = 1.0D;
            } else {
                double inv = 1.0D / Math.sqrt(hLenSq);
                lx *= inv;
                lz *= inv;
            }

            double tx = focus.getX() - lx * 3.0D;
            double tz = focus.getZ() - lz * 3.0D;
            double ty = MathHelper.clamp(focus.getY() + 0.6D, 4.0D, 250.0D);
            if (HorrorWorldData.get(world).isParkourActive() && this.boss.altarAnchor != null) {
                tx = MathHelper.clamp(tx, this.boss.altarAnchor.getX() - 5.5D, this.boss.altarAnchor.getX() + 6.5D);
                tz = MathHelper.clamp(tz, this.boss.altarAnchor.getZ() - 5.5D, this.boss.altarAnchor.getZ() + 6.5D);
                ty = MathHelper.clamp(ty, this.boss.altarAnchor.getY() + 0.5D, this.boss.altarAnchor.getY() + 4.5D);
            }
            if (!Double.isFinite(tx) || !Double.isFinite(ty) || !Double.isFinite(tz)
                    || !world.isLoaded(new BlockPos(tx, ty, tz))) {
                return;
            }

            world.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    this.boss.getX(), this.boss.getY() + 2.8D, this.boss.getZ(),
                    28, 1.2D, 2.0D, 1.2D, 0.06D
            );
            this.boss.teleportTo(tx, ty, tz);
            this.boss.faceEntitySafe(focus);
            world.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    tx, ty + 2.5D, tz,
                    24, 1.2D, 1.8D, 1.2D, 0.08D
            );
            world.playSound(
                    null, tx, ty + 2.5D, tz,
                    ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE, 2.5F, 0.50F
            );
            this.boss.shadowStepCooldown = (this.boss.getBossPhase() >= PHASE_GOD_AGONY) ? 85 : 150;
        }
    }

    /**
     * Фаза 1+: телеграфируемая (18 тиков) ударная волна с рёвом god_roar, отбрасыванием и пробитием щита игрока.
     */
    private static final class ShockwaveRoarGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;

        private ShockwaveRoarGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            if (!(this.boss.level instanceof ServerWorld) || this.boss.shockwaveCooldown > 0
                    || this.boss.getCastType() != CAST_NONE) {
                return false;
            }
            ServerPlayerEntity focus = this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 12.0D);
            return focus != null && HorrorEventHandler.isValidHorrorTarget(focus);
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer = CAST_WINDUP_TICKS;
            this.boss.beginCast(CAST_SHOCKWAVE, CAST_WINDUP_TICKS);
            this.boss.triggerRoarAnim(CAST_WINDUP_TICKS + 20);
            world.playSound(
                    null, this.boss.getX(), this.boss.getY() + 3.0D, this.boss.getZ(),
                    ModSounds.EYE_ACTIVATE.get(), SoundCategory.HOSTILE, 2.2F, 0.55F
            );
        }

        @Override
        public void tick() {
            if (!this.boss.isAlive() || !(this.boss.level instanceof ServerWorld)) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (this.castTimer % 3 == 0) {
                    world.sendParticles(
                            ParticleTypes.SOUL_FIRE_FLAME,
                            this.boss.getX(), this.boss.getY() + 2.5D, this.boss.getZ(),
                            10, 1.8D, 1.2D, 1.8D, 0.04D
                    );
                }
                return;
            }
            executeShockwave(world);
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_SHOCKWAVE) {
                this.boss.endCast();
            }
        }

        private void executeShockwave(ServerWorld world) {
            int phase = this.boss.getBossPhase();
            world.playSound(
                    null, this.boss.getX(), this.boss.getY() + 3.0D, this.boss.getZ(),
                    ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.8F, (phase >= PHASE_GOD_AGONY) ? 0.55F : 0.65F
            );
            world.sendParticles(
                    ModParticles.BLOOD_MIST.get(),
                    this.boss.getX(), this.boss.getY() + 2.0D, this.boss.getZ(),
                    36, 3.2D, 1.0D, 3.2D, 0.14D
            );
            world.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    this.boss.getX(), this.boss.getY() + 1.5D, this.boss.getZ(),
                    28, 3.0D, 0.8D, 3.0D, 0.10D
            );

            List<ServerPlayerEntity> victims = world.getEntitiesOfClass(
                    ServerPlayerEntity.class,
                    this.boss.getBoundingBox().inflate(9.5D),
                    HorrorEventHandler::isValidHorrorTarget
            );
            for (ServerPlayerEntity victim : victims) {
                Vector3d away = victim.position().subtract(this.boss.position());
                double hSq = away.x * away.x + away.z * away.z;
                double nx = 0.0D;
                double nz = 1.0D;
                if (hSq > 1.0E-6D) {
                    double inv = 1.0D / Math.sqrt(hSq);
                    nx = away.x * inv;
                    nz = away.z * inv;
                }
                if (victim.isBlocking()) {
                    if (!(victim.getUseItem().getItem() instanceof com.theunseen.item.WardShieldItem)) {
                        victim.disableShield(true);
                        world.playSound(
                                null, victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                                SoundEvents.SHIELD_BREAK, SoundCategory.PLAYERS, 1.8F, 0.8F
                        );
                    } else {
                        victim.getUseItem().hurtAndBreak(4, victim, p -> p.broadcastBreakEvent(victim.getUsedItemHand()));
                    }
                }
                com.theunseen.network.ModNetworking.sendCinematicCue(
                        victim, com.theunseen.network.packet.CinematicCuePacket.CUE_SCREAMER_VARIANT, 30, 1.0F, 2
                );
                double pushX = MathHelper.clamp(nx * 1.15D, -2.5D, 2.5D);
                double pushZ = MathHelper.clamp(nz * 1.15D, -2.5D, 2.5D);
                if (Double.isFinite(pushX) && Double.isFinite(pushZ)) {
                    victim.setDeltaMovement(pushX, 0.42D, pushZ);
                    victim.hurtMarked = true;
                }
                victim.hurt(ModDamageSources.horrorGodWrath(this.boss), (phase >= PHASE_GOD_AGONY) ? 8.0F : 5.5F);
            }

            this.boss.shockwaveCooldown = (phase >= PHASE_GOD_AGONY) ? 120 : 190;
            this.boss.endCast();
        }
    }

    /**
     * Фаза 2+ (60%–0% HP): телеграфируемый призыв 1–2 теневых прислужников (Frenzied / Unseen) раз в 25 секунд.
     */
    private static final class SummonHorrorsGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;

        private SummonHorrorsGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            if (!(this.boss.level instanceof ServerWorld) || this.boss.summonCooldown > 0
                    || this.boss.getCastType() != CAST_NONE) {
                return false;
            }
            if (this.boss.getBossPhase() < PHASE_HUNT_SHATTER) {
                return false;
            }
            return this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 34.0D) != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer = CAST_WINDUP_TICKS;
            this.boss.beginCast(CAST_SUMMON, CAST_WINDUP_TICKS);
            world.playSound(
                    null, this.boss.getX(), this.boss.getY() + 2.8D, this.boss.getZ(),
                    ModSounds.GOD_AMBIENT.get(), SoundCategory.HOSTILE, 2.2F, 1.15F
            );
        }

        @Override
        public void tick() {
            if (!this.boss.isAlive() || !(this.boss.level instanceof ServerWorld)) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (this.castTimer % 3 == 0) {
                    world.sendParticles(
                            ModParticles.SHADOW_SMOKE.get(),
                            this.boss.getX(), this.boss.getY() + 1.2D, this.boss.getZ(),
                            10, 2.4D, 0.8D, 2.4D, 0.04D
                    );
                }
                return;
            }
            executeSummon(world);
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_SUMMON) {
                this.boss.endCast();
            }
        }

        private void executeSummon(ServerWorld world) {
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 34.0D);
            if (focus == null || !focus.isAlive() || !HorrorEventHandler.isValidHorrorTarget(focus)
                    || this.boss.altarAnchor == null) {
                this.boss.endCast();
                return;
            }

            List<UnseenEntity> existingUnseen = world.getEntitiesOfClass(
                    UnseenEntity.class, this.boss.getBoundingBox().inflate(24.0D), UnseenEntity::isAlive);
            List<FrenziedEntity> existingFrenzied = world.getEntitiesOfClass(
                    FrenziedEntity.class, this.boss.getBoundingBox().inflate(24.0D), FrenziedEntity::isAlive);

            if (existingUnseen.size() + existingFrenzied.size() < 3) {
                int toSpawn = 1 + this.boss.random.nextInt(2);
                for (int i = 0; i < toSpawn; i++) {
                    double angle = this.boss.random.nextDouble() * Math.PI * 2.0D;
                    double sx = this.boss.altarAnchor.getX() + 0.5D + Math.cos(angle) * 4.2D;
                    double sz = this.boss.altarAnchor.getZ() + 0.5D + Math.sin(angle) * 4.2D;
                    double sy = MathHelper.clamp(this.boss.altarAnchor.getY() + 0.5D, 4.0D, 250.0D);
                    if (!world.isLoaded(new BlockPos(sx, sy, sz))) {
                        continue;
                    }

                    if (i == 0 && existingFrenzied.isEmpty() && this.boss.random.nextInt(3) == 0) {
                        FrenziedEntity frenzied = ModEntities.FRENZIED.get().create(world);
                        if (frenzied != null) {
                            frenzied.moveTo(sx, sy, sz, this.boss.yRot, 0.0F);
                            world.addFreshEntity(frenzied);
                            if (HorrorEventHandler.isValidHorrorTarget(focus)) {
                                frenzied.triggerAlertOnPlayer(focus, false);
                            }
                        }
                    } else if (i == 1 && this.boss.random.nextBoolean()) {
                        CrawlerEntity crawler = ModEntities.CRAWLER.get().create(world);
                        if (crawler != null) {
                            crawler.moveTo(sx, sy, sz, this.boss.yRot, 0.0F);
                            crawler.setTarget(focus);
                            world.addFreshEntity(crawler);
                        }
                    } else {
                        UnseenEntity minion = ModEntities.UNSEEN.get().create(world);
                        if (minion != null) {
                            minion.moveTo(sx, sy, sz, this.boss.yRot, 0.0F);
                            minion.setMode(UnseenEntity.MODE_BOSS_MINION);
                            minion.setTargetPlayer(focus);
                            world.addFreshEntity(minion);
                        }
                    }
                }
                world.sendParticles(
                        ModParticles.SHADOW_SMOKE.get(),
                        this.boss.getX(), this.boss.getY() + 1.8D, this.boss.getZ(),
                        24, 3.0D, 1.0D, 3.0D, 0.05D
                );
            }

            this.boss.summonCooldown = (this.boss.getBossPhase() >= PHASE_GOD_AGONY) ? 360 : 500;
            this.boss.endCast();
        }
    }

    /**
     * Телеграфируемые (18 тиков) удары молний с кольцом предупреждения на земле и захват взгляда игрока.
     */
    private static final class GazePullAndLightningGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;
        private boolean willGazePull = false;
        private double strikeX = 0.0D;
        private double strikeY = 80.0D;
        private double strikeZ = 0.0D;

        private GazePullAndLightningGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            if (!(this.boss.level instanceof ServerWorld) || !this.boss.isAlive()
                    || this.boss.gazeLightningCooldown > 0
                    || this.boss.getCastType() != CAST_NONE) {
                return false;
            }
            ServerPlayerEntity focus = this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 30.0D);
            return focus != null && focus.isAlive() && HorrorEventHandler.isValidHorrorTarget(focus);
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            ServerWorld world = (ServerWorld) this.boss.level;
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 30.0D);
            if (focus == null || !focus.isAlive() || !HorrorEventHandler.isValidHorrorTarget(focus)) {
                this.castTimer = 0;
                return;
            }
            int phase = this.boss.getBossPhase();
            this.willGazePull = (phase >= PHASE_DARK_HUNT && this.boss.random.nextBoolean());
            this.strikeX = focus.getX() + (this.boss.random.nextDouble() - 0.5D) * 4.5D;
            this.strikeZ = focus.getZ() + (this.boss.random.nextDouble() - 0.5D) * 4.5D;
            this.strikeY = MathHelper.clamp(
                    (this.boss.altarAnchor != null) ? this.boss.altarAnchor.getY() : focus.getY(),
                    2.0D, 250.0D
            );
            this.castTimer = CAST_WINDUP_TICKS;
            this.boss.beginCast(CAST_GAZE_LIGHTNING, CAST_WINDUP_TICKS);
            world.playSound(
                    null, this.strikeX, this.strikeY + 0.5D, this.strikeZ,
                    ModSounds.EYE_ACTIVATE.get(), SoundCategory.HOSTILE, 1.8F, this.willGazePull ? 0.65F : 1.35F
            );
        }

        @Override
        public void tick() {
            if (!this.boss.isAlive() || !(this.boss.level instanceof ServerWorld)) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (!this.willGazePull && this.castTimer % 2 == 0) {
                    world.sendParticles(
                            ParticleTypes.CRIMSON_SPORE,
                            this.strikeX, this.strikeY + 0.2D, this.strikeZ,
                            6, 0.85D, 0.15D, 0.85D, 0.02D
                    );
                    world.sendParticles(
                            ParticleTypes.SOUL_FIRE_FLAME,
                            this.strikeX, this.strikeY + 0.15D, this.strikeZ,
                            3, 0.65D, 0.1D, 0.65D, 0.01D
                    );
                }
                return;
            }
            executeCast(world);
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_GAZE_LIGHTNING) {
                this.boss.endCast();
            }
        }

        private void executeCast(ServerWorld world) {
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 30.0D);
            int phase = this.boss.getBossPhase();
            if (this.willGazePull) {
                if (focus != null && focus.isAlive() && HorrorEventHandler.isValidHorrorTarget(focus)) {
                    ModNetworking.sendToPlayer(focus, new ForcedLookPacket(
                            this.boss.getX(),
                            this.boss.getY() + 5.0D,
                            this.boss.getZ(),
                            10
                    ));
                    focus.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 45, 0, false, true));
                    HorrorEventHandler.playPrivateSound(
                            focus, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                            focus.getX(), focus.getY(), focus.getZ(), 1.6F, 0.55F
                    );
                }
            } else if (Double.isFinite(this.strikeX) && Double.isFinite(this.strikeZ)
                    && world.isLoaded(new BlockPos(this.strikeX, this.strikeY, this.strikeZ))) {
                LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.moveTo(this.strikeX, this.strikeY, this.strikeZ);
                    bolt.setVisualOnly(true);
                    world.addFreshEntity(bolt);
                }
                if (focus != null && HorrorEventHandler.isValidHorrorTarget(focus)) {
                    double ddx = focus.getX() - this.strikeX;
                    double ddz = focus.getZ() - this.strikeZ;
                    double ddy = focus.getY() - this.strikeY;
                    if (ddx * ddx + ddz * ddz <= 2.6D * 2.6D && Math.abs(ddy) <= 3.5D) {
                        focus.hurt(ModDamageSources.horrorGodWrath(this.boss), (phase >= PHASE_GOD_AGONY) ? 8.0F : 6.0F);
                    }
                }
            }

            this.boss.gazeLightningCooldown = (phase >= PHASE_GOD_AGONY) ? 75 : (105 + this.boss.random.nextInt(45));
            this.boss.endCast();
        }
    }

    /**
     * Phase 2+ (Space Warp): 20-tick ring telegraph -> briefly warps space around the target with glitch pulse.
     */
    private static final class SpaceWarpGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;

        private SpaceWarpGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            return this.boss.level instanceof ServerWorld
                    && this.boss.getBossPhase() >= PHASE_DARK_HUNT
                    && this.boss.spaceWarpCooldown <= 0
                    && this.boss.getCastType() == CAST_NONE
                    && this.boss.getIntroTicks() <= 0
                    && this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 32.0D) != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            this.castTimer = 20;
            this.boss.beginCast(CAST_SPACE_WARP, 20);
            this.boss.level.playSound(null, this.boss.getX(), this.boss.getY() + 2.8D, this.boss.getZ(),
                    ModSounds.EYE_ACTIVATE.get(), SoundCategory.HOSTILE, 2.2F, 0.42F);
        }

        @Override
        public void tick() {
            if (!(this.boss.level instanceof ServerWorld) || !this.boss.isAlive()) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (this.castTimer % 3 == 0) {
                    world.sendParticles(ParticleTypes.PORTAL,
                            this.boss.getX(), this.boss.getY() + 2.8D, this.boss.getZ(),
                            14, 2.0D, 1.5D, 2.0D, 0.25D);
                }
                return;
            }
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 32.0D);
            if (focus != null && HorrorEventHandler.isValidHorrorTarget(focus)) {
                com.theunseen.network.ModNetworking.sendCinematicCue(
                        focus, com.theunseen.network.packet.CinematicCuePacket.CUE_GLITCH_BURST, 28, 0.85F, 0
                );
                Vector3d toBoss = this.boss.position().subtract(focus.position());
                double hSq = toBoss.x * toBoss.x + toBoss.z * toBoss.z;
                if (hSq > 1.0E-4D) {
                    double inv = 1.0D / Math.sqrt(hSq);
                    double vx = MathHelper.clamp(toBoss.x * inv * 0.72D, -1.6D, 1.6D);
                    double vz = MathHelper.clamp(toBoss.z * inv * 0.72D, -1.6D, 1.6D);
                    if (Double.isFinite(vx) && Double.isFinite(vz)) {
                        focus.setDeltaMovement(vx, 0.28D, vz);
                        focus.hurtMarked = true;
                    }
                }
                com.theunseen.horror.SanityManager.adjustSanity(focus, -4.0F);
                focus.addEffect(new EffectInstance(Effects.CONFUSION, 70, 0, false, false));
            }
            this.boss.spaceWarpCooldown = 260;
            this.boss.endCast();
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_SPACE_WARP) {
                this.boss.endCast();
            }
        }
    }

    /**
     * Phase 3+ (Hunt & Arena Shatter): cracks outer non-essential stone tiles inside Nightmare arena
     * while preserving central pillar footing & never touching Overworld player builds.
     */
    private static final class ArenaShatterGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;

        private ArenaShatterGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            return this.boss.level instanceof ServerWorld
                    && this.boss.getBossPhase() >= PHASE_HUNT_SHATTER
                    && this.boss.arenaShatterCooldown <= 0
                    && this.boss.getCastType() == CAST_NONE
                    && this.boss.altarAnchor != null
                    && com.theunseen.dimension.NightmareRealmManager.NIGHTMARE_REALM.equals(this.boss.level.dimension());
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            this.castTimer = 22;
            this.boss.beginCast(CAST_ARENA_SHATTER, 22);
            this.boss.triggerRoarAnim(26);
            this.boss.level.playSound(null, this.boss.getX(), this.boss.getY() + 2.5D, this.boss.getZ(),
                    ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.8F, 0.48F);
        }

        @Override
        public void tick() {
            if (!(this.boss.level instanceof ServerWorld) || !this.boss.isAlive() || this.boss.altarAnchor == null) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (this.castTimer % 4 == 0) {
                    world.sendParticles(ModParticles.BLOOD_MIST.get(),
                            this.boss.altarAnchor.getX() + 0.5D, this.boss.altarAnchor.getY() + 0.5D,
                            this.boss.altarAnchor.getZ() + 0.5D,
                            24, 6.0D, 0.5D, 6.0D, 0.08D);
                }
                return;
            }
            // Crack decorative blocks on outer ring (radius 5..6) while keeping inner arena safe
            BlockPos center = this.boss.altarAnchor;
            for (int i = 0; i < 4; i++) {
                double ang = this.boss.random.nextDouble() * Math.PI * 2.0D;
                int bx = center.getX() + MathHelper.floor(Math.cos(ang) * 5.8D);
                int bz = center.getZ() + MathHelper.floor(Math.sin(ang) * 5.8D);
                BlockPos targetPos = new BlockPos(bx, center.getY() - 1, bz);
                if (world.isLoaded(targetPos) && !world.isEmptyBlock(targetPos)) {
                    BlockState bs = world.getBlockState(targetPos);
                    if (bs.getBlock() == net.minecraft.block.Blocks.POLISHED_BLACKSTONE_BRICKS) {
                        world.setBlock(targetPos, net.minecraft.block.Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
                    } else if (bs.getBlock() == net.minecraft.block.Blocks.NETHER_BRICKS) {
                        world.setBlock(targetPos, net.minecraft.block.Blocks.CRACKED_NETHER_BRICKS.defaultBlockState(), 2);
                    }
                    world.sendParticles(ParticleTypes.LARGE_SMOKE, bx + 0.5D, center.getY() + 0.2D, bz + 0.5D, 6, 0.3D, 0.3D, 0.3D, 0.05D);
                }
            }
            this.boss.arenaShatterCooldown = 280;
            this.boss.endCast();
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_ARENA_SHATTER) {
                this.boss.endCast();
            }
        }
    }

    /**
     * Phase 4 (Final Form): 24-tick telegraph -> 3 staggered abyssal lightning strikes.
     */
    private static final class CataclysmBarrageGoal extends Goal {
        private final HorrorGodEntity boss;
        private int castTimer = 0;
        private final double[] bx = new double[3];
        private final double[] bz = new double[3];
        private double by = 80.0D;

        private CataclysmBarrageGoal(HorrorGodEntity boss) {
            this.boss = boss;
        }

        @Override
        public boolean canUse() {
            return this.boss.level instanceof ServerWorld
                    && this.boss.getBossPhase() >= PHASE_GOD_AGONY
                    && this.boss.cataclysmCooldown <= 0
                    && this.boss.getCastType() == CAST_NONE
                    && this.boss.findPrimaryFocus((ServerWorld) this.boss.level, 34.0D) != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.castTimer > 0 && this.boss.isAlive();
        }

        @Override
        public void start() {
            ServerWorld world = (ServerWorld) this.boss.level;
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 34.0D);
            if (focus == null) {
                this.castTimer = 0;
                return;
            }
            this.by = MathHelper.clamp((this.boss.altarAnchor != null) ? this.boss.altarAnchor.getY() : focus.getY(), 2.0D, 250.0D);
            for (int i = 0; i < 3; i++) {
                double a = (i * 2.094D) + this.boss.random.nextDouble() * 0.6D;
                this.bx[i] = focus.getX() + Math.cos(a) * (1.8D + i * 1.4D);
                this.bz[i] = focus.getZ() + Math.sin(a) * (1.8D + i * 1.4D);
            }
            this.castTimer = 24;
            this.boss.beginCast(CAST_CATACLYSM, 24);
            world.playSound(null, this.boss.getX(), this.boss.getY() + 3.2D, this.boss.getZ(),
                    ModSounds.EYE_ACTIVATE.get(), SoundCategory.HOSTILE, 2.8F, 0.35F);
        }

        @Override
        public void tick() {
            if (!(this.boss.level instanceof ServerWorld) || !this.boss.isAlive()) {
                this.castTimer = 0;
                return;
            }
            ServerWorld world = (ServerWorld) this.boss.level;
            this.castTimer--;
            if (this.castTimer > 0) {
                if (this.castTimer % 3 == 0) {
                    for (int i = 0; i < 3; i++) {
                        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                                this.bx[i], this.by + 0.15D, this.bz[i],
                                5, 0.7D, 0.1D, 0.7D, 0.02D);
                    }
                }
                return;
            }
            ServerPlayerEntity focus = this.boss.findPrimaryFocus(world, 34.0D);
            for (int i = 0; i < 3; i++) {
                if (!world.isLoaded(new BlockPos(this.bx[i], this.by, this.bz[i]))) {
                    continue;
                }
                LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.moveTo(this.bx[i], this.by, this.bz[i]);
                    bolt.setVisualOnly(true);
                    world.addFreshEntity(bolt);
                }
                if (focus != null && HorrorEventHandler.isValidHorrorTarget(focus)) {
                    double dx = focus.getX() - this.bx[i];
                    double dz = focus.getZ() - this.bz[i];
                    if (dx * dx + dz * dz <= 2.4D * 2.4D && Math.abs(focus.getY() - this.by) <= 3.5D) {
                        focus.hurt(ModDamageSources.horrorGodWrath(this.boss), 7.5F);
                    }
                }
            }
            this.boss.cataclysmCooldown = 210;
            this.boss.endCast();
        }

        @Override
        public void stop() {
            this.castTimer = 0;
            if (this.boss.getCastType() == CAST_CATACLYSM) {
                this.boss.endCast();
            }
        }
    }
}
