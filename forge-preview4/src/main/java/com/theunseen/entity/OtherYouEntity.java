package com.theunseen.entity;

import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ModDamageSources;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

/**
 * THE OTHER YOU — secret doppelgänger entity.
 * Signature Mechanic: "You Are Not Alone" — mirrors target player's skin UUID and cosmetic gear
 * (0.0F drop chance — NEVER duplicates items!), replays bounded recent route positions from
 * PlayerEncounterMemory, then transforms into elongated horror form when confronted closely.
 */
public class OtherYouEntity extends AbstractAdvancedHorrorEntity {

    private static final DataParameter<Optional<UUID>> DATA_MIMIC_UUID =
            EntityDataManager.defineId(OtherYouEntity.class, DataSerializers.OPTIONAL_UUID);
    private static final DataParameter<String> DATA_MIMIC_NAME =
            EntityDataManager.defineId(OtherYouEntity.class, DataSerializers.STRING);

    private int replayIndex = 0;
    private int replayTimer = 0;

    public OtherYouEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 35;
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            this.setDropChance(slot, 0.0F);
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 74.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 44.0D);
    }

    public static boolean canNaturalSpawn(EntityType<OtherYouEntity> type, IServerWorld world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return false; // Secret encounter only
    }

    @Override
    public String getHorrorId() {
        return "other_you";
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MIMIC_UUID, Optional.empty());
        this.entityData.define(DATA_MIMIC_NAME, "");
    }

    @Nullable
    public UUID getMimicUuid() {
        return this.entityData.get(DATA_MIMIC_UUID).orElse(null);
    }

    public String getMimicName() {
        return this.entityData.get(DATA_MIMIC_NAME);
    }

    public void copyAppearanceFrom(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        this.entityData.set(DATA_MIMIC_UUID, Optional.of(player.getUUID()));
        this.entityData.set(DATA_MIMIC_NAME, player.getGameProfile().getName());
        // Cosmetic-only stack copies with 0.0F drop chance (never duplicates player inventory!)
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            ItemStack copy = player.getItemBySlot(slot).copy();
            if (!copy.isEmpty()) {
                copy.setCount(1);
            }
            this.setItemSlot(slot, copy);
            this.setDropChance(slot, 0.0F);
        }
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
        if (getMimicUuid() == null) {
            copyAppearanceFrom(target);
        }
        double dist = this.distanceTo(target);
        int tr = getTransformTicks();

        if (tr < 100) {
            if (dist < 8.5D || this.hurtTime > 0) {
                if (tr == 0) {
                    this.level.playSound(null, this.getX(), this.getY() + 1.5D, this.getZ(),
                            ModSounds.OTHER_YOU_SHIFT.get(), SoundCategory.HOSTILE, 1.5F, 0.86F);
                    SanityManager.adjustSanity(target, -10.0F);
                }
                setTransformTicks(Math.min(100, tr + intervalTicks * 5));
                setAIState(HorrorAIState.AMBUSHING);
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                return;
            }
            // Replay bounded player route peacefully while watching
            setAIState(HorrorAIState.OBSERVING);
            this.replayTimer += intervalTicks;
            if (this.replayTimer >= 40) {
                this.replayTimer = 0;
                List<PlayerEncounterMemory.RouteSample> route = PlayerEncounterMemory.snapshotRoute(target);
                if (!route.isEmpty()) {
                    PlayerEncounterMemory.RouteSample s = route.get(this.replayIndex % route.size());
                    this.replayIndex++;
                    this.getNavigation().moveTo(s.pos.getX() + 0.5D, s.pos.getY(), s.pos.getZ() + 0.5D, 0.82D);
                }
            }
            this.getLookControl().setLookAt(target, 18.0F, 18.0F);
            return;
        }

        // Transformed hostile phase
        setAIState(HorrorAIState.HUNTING);
        this.getNavigation().moveTo(target, 1.25D);
        if (dist <= 2.3D && this.attackCooldown <= 0) {
            setAIState(HorrorAIState.ATTACKING);
            triggerActionTicks(15);
            this.attackCooldown = 24;
            target.hurt(ModDamageSources.otherYouBetrayal(this), 8.0F);
            SanityManager.adjustSanity(target, -6.0F);
        }
    }

    @Override
    protected void dropEquipment() {
        // Strictly empty — never drop cosmetic copied gear!
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OTHER_YOU_SHIFT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNSEEN_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        UUID u = getMimicUuid();
        if (u != null) {
            tag.putUUID("MimicUuid", u);
        }
        tag.putString("MimicName", getMimicName());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("MimicUuid")) {
            this.entityData.set(DATA_MIMIC_UUID, Optional.of(tag.getUUID("MimicUuid")));
        }
        if (tag.contains("MimicName")) {
            this.entityData.set(DATA_MIMIC_NAME, tag.getString("MimicName"));
        }
    }
}
