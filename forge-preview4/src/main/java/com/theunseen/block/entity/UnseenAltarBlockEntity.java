package com.theunseen.block.entity;

import com.theunseen.block.UnseenAltarBlock;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ISeeYouTracker;
import com.theunseen.init.ModBlockEntities;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * TileEntity алтаря Незримого:
 * - хранит помещённый EyeOfHorrorGodItem или AbyssalHeartItem и синхронизирует его с клиентом для 3D-рендера;
 * - проигрывает 100-тиковый ритуал со спиральным стягиванием SHADOW_SMOKE и BLOOD_MIST к центру,
 *   нарастающим гулом eye_activate.ogg, безопасной молнией без поджога и призывом/изгнанием HorrorGodEntity.
 */
public class UnseenAltarBlockEntity extends TileEntity implements ITickableTileEntity {

    public static final int TOTAL_RITUAL_TICKS = 100;
    public static final int MODE_EYE_SUMMON_OR_BANISH = 1;
    public static final int MODE_HEART_BANISH = 2;
    public static final int MODE_EYE_WARD_CALM = 3;

    private ItemStack ritualItem = ItemStack.EMPTY;
    private int ritualTicks = 0;
    private int ritualMode = 0;
    private int cooldownTicks = 0;
    @Nullable
    private UUID initiatorId = null;

    public UnseenAltarBlockEntity() {
        super(ModBlockEntities.UNSEEN_ALTAR.get());
    }

    public ItemStack getRitualItem() {
        return this.ritualItem;
    }

    public int getRitualTicks() {
        return this.ritualTicks;
    }

    public int getRitualMode() {
        return this.ritualMode;
    }

    public boolean isRitualRunning() {
        return this.ritualTicks > 0;
    }

    public boolean isCoolingDown() {
        return this.cooldownTicks > 0;
    }

    public boolean startRitual(ServerPlayerEntity player, ItemStack offeredStack, int mode) {
        if (this.level == null || this.level.isClientSide || isRitualRunning() || isCoolingDown()) {
            return false;
        }
        if (offeredStack == null || offeredStack.isEmpty()) {
            return false;
        }
        this.ritualItem = offeredStack.copy();
        this.ritualItem.setCount(1);
        this.ritualTicks = 1;
        this.ritualMode = mode;
        this.initiatorId = player.getUUID();

        BlockState state = this.getBlockState();
        if (state.hasProperty(UnseenAltarBlock.ACTIVATED) && !Boolean.TRUE.equals(state.getValue(UnseenAltarBlock.ACTIVATED))) {
            this.level.setBlock(this.worldPosition, state.setValue(UnseenAltarBlock.ACTIVATED, true), 3);
        }
        syncToClients();
        return true;
    }

    @Override
    public void tick() {
        if (this.level == null) {
            return;
        }
        if (this.level.isClientSide) {
            if (this.ritualTicks > 0 && this.ritualTicks < TOTAL_RITUAL_TICKS) {
                this.ritualTicks++;
            }
            return;
        }
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld sw = (ServerWorld) this.level;

        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        }

        if (this.ritualTicks <= 0) {
            return;
        }

        double cx = this.worldPosition.getX() + 0.5D;
        double cy = this.worldPosition.getY() + 1.45D;
        double cz = this.worldPosition.getZ() + 0.5D;

        if (this.ritualTicks == 1 || this.ritualTicks == 35 || this.ritualTicks == 70) {
            float pitch = (this.ritualTicks == 1) ? 0.68F : ((this.ritualTicks == 35) ? 0.96F : 1.28F);
            sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.BLOCKS, 2.0F, pitch);
            sw.playSound(null, cx, cy, cz, ModSounds.HEARTBEAT.get(), SoundCategory.BLOCKS, 1.3F, pitch * 0.85F);
        }

        // Стягивающиеся к центру спиральные частицы SHADOW_SMOKE и BLOOD_MIST
        if (this.ritualTicks < TOTAL_RITUAL_TICKS) {
            float progress = (float) this.ritualTicks / (float) TOTAL_RITUAL_TICKS;
            double radius = 2.65D * (1.0D - progress * 0.88D);
            int count = 2 + (int) (progress * 3.0F);
            for (int i = 0; i < count; i++) {
                double angle = (this.ritualTicks * 0.34D) + (i * Math.PI * 2.0D / count);
                double px = cx + Math.cos(angle) * radius;
                double pz = cz + Math.sin(angle) * radius;
                double py = cy - 0.35D + Math.sin(angle * 2.0D) * 0.35D + progress * 0.35D;
                double vx = (cx - px) * 0.08D;
                double vy = (cy - py) * 0.06D;
                double vz = (cz - pz) * 0.08D;
                sw.sendParticles(
                        (i % 2 == 0) ? ModParticles.SHADOW_SMOKE.get() : ModParticles.BLOOD_MIST.get(),
                        px, py, pz, 0, vx, vy, vz, 1.0D
                );
            }
            if ((this.ritualTicks & 3) == 0) {
                sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy - 0.2D, cz, 2, 0.22D, 0.22D, 0.22D, 0.02D);
            }
            this.ritualTicks++;
            this.setChanged();
            return;
        }

        completeRitual(sw, cx, cy, cz);
    }

    private void completeRitual(ServerWorld sw, double cx, double cy, double cz) {
        // Безопасная визуальная молния без поджога базы и урона блокам
        LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
        if (bolt != null) {
            bolt.moveTo(cx, this.worldPosition.getY() + 1.0D, cz);
            bolt.setVisualOnly(true);
            sw.addFreshEntity(bolt);
        }

        sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), cx, cy, cz, 36, 1.1D, 0.9D, 1.1D, 0.08D);
        sw.sendParticles(ModParticles.BLOOD_MIST.get(), cx, cy, cz, 30, 1.3D, 0.7D, 1.3D, 0.06D);
        sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 24, 0.7D, 0.6D, 0.7D, 0.06D);

        ServerPlayerEntity initiator = (this.initiatorId != null && sw.getServer() != null)
                ? sw.getServer().getPlayerList().getPlayer(this.initiatorId)
                : null;

        if (this.ritualMode == MODE_EYE_SUMMON_OR_BANISH) {
            AxisAlignedBB godBox = new AxisAlignedBB(this.worldPosition).inflate(64.0D);
            List<HorrorGodEntity> existingGods = sw.getEntitiesOfClass(HorrorGodEntity.class, godBox, HorrorGodEntity::isAlive);
            if (!existingGods.isEmpty()) {
                for (HorrorGodEntity god : existingGods) {
                    sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), god.getX(), god.getY() + 3.0D, god.getZ(), 45, 2.0D, 2.0D, 2.0D, 0.1D);
                    god.remove();
                }
                sw.playSound(null, cx, cy, cz, ModSounds.GOD_DEATH.get(), SoundCategory.HOSTILE, 2.2F, 0.75F);
                if (initiator != null) {
                    initiator.sendMessage(
                            new TranslationTextComponent("message.theunseen.altar_banished_god")
                                    .withStyle(TextFormatting.GOLD, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                }
            } else {
                HorrorGodEntity boss = ModEntities.HORROR_GOD.get().create(sw);
                if (boss != null) {
                    boss.setAltarAnchor(this.worldPosition);
                    boss.moveTo(cx, this.worldPosition.getY() + 3.6D, cz, 0.0F, 0.0F);
                    sw.addFreshEntity(boss);
                }
                sw.playSound(null, cx, cy, cz, ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.6F, 0.60F);
                if (initiator != null) {
                    initiator.sendMessage(
                            new TranslationTextComponent("message.theunseen.altar_summoned_god")
                                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                }
            }
        } else if (this.ritualMode == MODE_HEART_BANISH) {
            AxisAlignedBB grandBox = new AxisAlignedBB(this.worldPosition).inflate(48.0D);
            for (HorrorGodEntity god : sw.getEntitiesOfClass(HorrorGodEntity.class, grandBox, HorrorGodEntity::isAlive)) {
                sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), god.getX(), god.getY() + 3.0D, god.getZ(), 50, 2.0D, 2.0D, 2.0D, 0.12D);
                god.remove();
            }
            for (UnseenEntity u : sw.getEntitiesOfClass(UnseenEntity.class, grandBox, UnseenEntity::isAlive)) {
                u.vanishWithSmoke(false);
            }
            for (FrenziedEntity f : sw.getEntitiesOfClass(FrenziedEntity.class, grandBox, FrenziedEntity::isAlive)) {
                repel(f, cx, cz, 1.85D);
                f.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 160, 2, false, true));
                f.addEffect(new EffectInstance(Effects.WEAKNESS, 160, 1, false, true));
            }
            if (initiator != null) {
                ISeeYouTracker.stopForPlayer(initiator.getUUID(), sw.getServer());
                initiator.removeEffect(ModEffects.DREAD_PARALYSIS.get());
                initiator.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 400, 1, false, true));
                initiator.sendMessage(
                        new TranslationTextComponent("message.theunseen.altar_heart_banish")
                                .withStyle(TextFormatting.LIGHT_PURPLE, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
            }
            sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.BLOCKS, 2.4F, 1.35F);
        } else {
            AxisAlignedBB wardBox = new AxisAlignedBB(this.worldPosition).inflate(32.0D);
            for (UnseenEntity u : sw.getEntitiesOfClass(UnseenEntity.class, wardBox, UnseenEntity::isAlive)) {
                u.vanishWithSmoke(false);
            }
            for (FrenziedEntity f : sw.getEntitiesOfClass(FrenziedEntity.class, wardBox, FrenziedEntity::isAlive)) {
                repel(f, cx, cz, 1.45D);
                f.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 120, 2, false, true));
            }
            if (initiator != null) {
                HorrorEventHandler.grantAdvancement(initiator, HorrorEventHandler.ADV_FIRST_ENCOUNTER);
                ISeeYouTracker.stopForPlayer(initiator.getUUID(), sw.getServer());
                initiator.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 600, 0, false, true));
                initiator.addEffect(new EffectInstance(Effects.REGENERATION, 300, 0, false, true));
                initiator.sendMessage(
                        new TranslationTextComponent("message.theunseen.altar_ritual_ward")
                                .withStyle(TextFormatting.DARK_PURPLE, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
            }
            sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.BLOCKS, 2.0F, 0.90F);
        }

        // Возвращаем реликвию игроку или выбрасываем над алтарём (без риска потери предмета!)
        if (!this.ritualItem.isEmpty()) {
            ItemStack refund = this.ritualItem.copy();
            if (initiator != null && initiator.isAlive() && initiator.inventory.add(refund)) {
                // Returned directly to inventory
            } else {
                dropStackAt(sw, refund, cx, cy, cz);
            }
            this.ritualItem = ItemStack.EMPTY;
        }

        this.ritualTicks = 0;
        this.ritualMode = 0;
        this.initiatorId = null;
        this.cooldownTicks = 120;

        BlockState state = this.getBlockState();
        if (state.hasProperty(UnseenAltarBlock.ACTIVATED)) {
            sw.setBlock(this.worldPosition, state.setValue(UnseenAltarBlock.ACTIVATED, false), 3);
        }
        syncToClients();
    }

    public void dropHeldItem() {
        if (this.level instanceof ServerWorld && !this.ritualItem.isEmpty()) {
            dropStackAt(
                    (ServerWorld) this.level,
                    this.ritualItem.copy(),
                    this.worldPosition.getX() + 0.5D,
                    this.worldPosition.getY() + 1.15D,
                    this.worldPosition.getZ() + 0.5D
            );
            this.ritualItem = ItemStack.EMPTY;
            this.ritualTicks = 0;
            this.setChanged();
            if (this.level.getBlockEntity(this.worldPosition) == this) {
                BlockState state = this.getBlockState();
                this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
            }
        }
    }

    private static void dropStackAt(ServerWorld sw, ItemStack stack, double x, double y, double z) {
        ItemEntity ie = new ItemEntity(sw, x, y, z, stack);
        ie.setDefaultPickUpDelay();
        sw.addFreshEntity(ie);
    }

    private static void repel(FrenziedEntity entity, double cx, double cz, double power) {
        Vector3d away = new Vector3d(entity.getX() - cx, 0.0D, entity.getZ() - cz);
        double lenSq = away.lengthSqr();
        double nx = 1.0D;
        double nz = 0.0D;
        if (lenSq > 1.0E-6D) {
            double inv = 1.0D / Math.sqrt(lenSq);
            nx = away.x * inv;
            nz = away.z * inv;
        }
        entity.setDeltaMovement(nx * power, 0.52D, nz * power);
        entity.hurtMarked = true;
    }

    public void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (!this.ritualItem.isEmpty()) {
            tag.put("RitualItem", this.ritualItem.save(new CompoundNBT()));
        }
        tag.putInt("RitualTicks", this.ritualTicks);
        tag.putInt("RitualMode", this.ritualMode);
        tag.putInt("CooldownTicks", this.cooldownTicks);
        if (this.initiatorId != null) {
            tag.putUUID("InitiatorId", this.initiatorId);
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("RitualItem", Constants.NBT.TAG_COMPOUND)) {
            this.ritualItem = ItemStack.of(tag.getCompound("RitualItem"));
        } else {
            this.ritualItem = ItemStack.EMPTY;
        }
        this.ritualTicks = Math.max(0, Math.min(TOTAL_RITUAL_TICKS, tag.getInt("RitualTicks")));
        this.ritualMode = tag.getInt("RitualMode");
        this.cooldownTicks = Math.max(0, tag.getInt("CooldownTicks"));
        this.initiatorId = tag.hasUUID("InitiatorId") ? tag.getUUID("InitiatorId") : null;
    }

    @Override
    public CompoundNBT getUpdateTag() {
        return this.save(new CompoundNBT());
    }

    @Override
    public void handleUpdateTag(BlockState state, CompoundNBT tag) {
        this.load(state, tag);
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(this.worldPosition, 0, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
        if (pkt != null && pkt.getTag() != null) {
            this.load(this.getBlockState(), pkt.getTag());
        }
    }
}
