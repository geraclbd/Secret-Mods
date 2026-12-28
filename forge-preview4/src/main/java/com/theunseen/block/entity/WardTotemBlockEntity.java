package com.theunseen.block.entity;

import com.theunseen.block.WardTotemBlock;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModBlockEntities;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

/**
 * TileEntity Защитного Тотема:
 * - каждые 20 тиков сканирует FrenziedEntity и UnseenEntity в радиусе 16 блоков;
 * - отталкивает и замедляет их ценой потери собственного заряда прочности;
 * - плавно переключает блокстейт INTEGRITY (3 -> 2 -> 1 -> разрушение).
 */
public class WardTotemBlockEntity extends TileEntity implements ITickableTileEntity {

    public static final int MAX_CHARGE = 12;
    private static final int SCAN_INTERVAL_TICKS = 20;
    private static final double WARD_RADIUS = 16.0D;
    private static final double CLOSE_SLAM_RADIUS_SQ = 6.5D * 6.5D;

    private int scanTicker = 0;
    private int charge = MAX_CHARGE;

    public WardTotemBlockEntity() {
        super(ModBlockEntities.WARD_TOTEM.get());
    }

    public int getCharge() {
        return this.charge;
    }

    public int getIntegrityForCharge() {
        if (this.charge >= 9) {
            return 3;
        }
        if (this.charge >= 5) {
            return 2;
        }
        return 1;
    }

    public void repairToFull() {
        this.charge = MAX_CHARGE;
        if (this.level != null && !this.level.isClientSide) {
            BlockState st = this.getBlockState();
            if (st.hasProperty(WardTotemBlock.INTEGRITY) && st.getValue(WardTotemBlock.INTEGRITY) != 3) {
                this.level.setBlock(this.worldPosition, st.setValue(WardTotemBlock.INTEGRITY, 3), 3);
            }
        }
        syncToClients();
    }

    public void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    @Override
    public void tick() {
        if (this.level == null || this.level.isClientSide || !(this.level instanceof ServerWorld)) {
            return;
        }
        if (++this.scanTicker < SCAN_INTERVAL_TICKS) {
            return;
        }
        this.scanTicker = 0;

        ServerWorld sw = (ServerWorld) this.level;
        double cx = this.worldPosition.getX() + 0.5D;
        double cy = this.worldPosition.getY() + 0.85D;
        double cz = this.worldPosition.getZ() + 0.5D;

        AxisAlignedBB wardBox = new AxisAlignedBB(this.worldPosition).inflate(WARD_RADIUS);
        List<FrenziedEntity> frenziedList = sw.getEntitiesOfClass(FrenziedEntity.class, wardBox, FrenziedEntity::isAlive);
        List<UnseenEntity> unseenList = sw.getEntitiesOfClass(
                UnseenEntity.class,
                wardBox,
                e -> e.isAlive() && (e.isAggressiveMode() || e.isCreepingMode() || e.isStalkingMode())
        );

        boolean triggered = false;
        boolean closeSlam = false;
        double maxRadSq = WARD_RADIUS * WARD_RADIUS;

        for (FrenziedEntity f : frenziedList) {
            double dSq = f.distanceToSqr(cx, cy, cz);
            if (dSq > maxRadSq) {
                continue;
            }
            repelEntity(f, cx, cz, 1.25D);
            f.triggerRetreat(new Vector3d(cx, cy, cz), 45);
            f.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 50, 1, false, true));
            f.addEffect(new EffectInstance(Effects.WEAKNESS, 50, 0, false, true));
            triggered = true;
            if (dSq <= CLOSE_SLAM_RADIUS_SQ) {
                closeSlam = true;
            }
        }

        for (UnseenEntity u : unseenList) {
            double dSq = u.distanceToSqr(cx, cy, cz);
            if (dSq > maxRadSq) {
                continue;
            }
            if (u.isStalkingMode()) {
                u.vanishWithSmoke(false);
            } else {
                repelEntity(u, cx, cz, 1.05D);
                u.triggerRetreat(new Vector3d(cx, cy, cz), 40);
                u.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 50, 1, false, true));
            }
            triggered = true;
        }

        if (!triggered) {
            return;
        }

        sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy + 0.45D, cz, 14, 0.7D, 0.55D, 0.7D, 0.05D);
        sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), cx, cy + 0.3D, cz, 10, 0.8D, 0.45D, 0.8D, 0.03D);
        sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.BLOCKS, 1.15F, 1.42F);

        int prevIntegrity = getIntegrityForCharge();
        this.charge -= (closeSlam ? 2 : 1);
        this.setChanged();

        List<ServerPlayerEntity> nearbyPlayers = sw.getEntitiesOfClass(
                ServerPlayerEntity.class, wardBox.inflate(4.0D), ServerPlayerEntity::isAlive
        );

        if (this.charge <= 0) {
            sw.destroyBlock(this.worldPosition, false);
            sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), cx, cy, cz, 26, 0.65D, 0.75D, 0.65D, 0.06D);
            sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 20, 0.55D, 0.65D, 0.55D, 0.07D);
            sw.playSound(null, cx, cy, cz, ModSounds.STATIC_HIT.get(), SoundCategory.BLOCKS, 1.85F, 0.65F);
            for (ServerPlayerEntity p : nearbyPlayers) {
                p.sendMessage(
                        new TranslationTextComponent("message.theunseen.totem_shattered")
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
            }
            return;
        }

        int newIntegrity = getIntegrityForCharge();
        if (newIntegrity != prevIntegrity) {
            BlockState st = this.getBlockState();
            if (st.hasProperty(WardTotemBlock.INTEGRITY)) {
                sw.setBlock(this.worldPosition, st.setValue(WardTotemBlock.INTEGRITY, newIntegrity), 3);
            }
            sw.playSound(null, cx, cy, cz, SoundEvents.WOOD_BREAK, SoundCategory.BLOCKS, 1.4F, 0.75F);
            sw.playSound(null, cx, cy, cz, SoundEvents.GLASS_BREAK, SoundCategory.BLOCKS, 1.15F, 0.85F);
            for (ServerPlayerEntity p : nearbyPlayers) {
                p.sendMessage(
                        new TranslationTextComponent("message.theunseen.totem_cracking", newIntegrity)
                                .withStyle(TextFormatting.GOLD),
                        Util.NIL_UUID
                );
            }
        }
        syncToClients();
    }

    private static void repelEntity(Entity entity, double cx, double cz, double power) {
        Vector3d away = new Vector3d(entity.getX() - cx, 0.0D, entity.getZ() - cz);
        double lenSq = away.lengthSqr();
        double nx = 1.0D;
        double nz = 0.0D;
        if (lenSq > 1.0E-6D) {
            double inv = 1.0D / Math.sqrt(lenSq);
            nx = away.x * inv;
            nz = away.z * inv;
        }
        entity.setDeltaMovement(nx * power, 0.38D, nz * power);
        entity.hurtMarked = true;
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Charge", this.charge);
        tag.putInt("ScanTicker", this.scanTicker);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.charge = tag.contains("Charge") ? Math.max(0, Math.min(MAX_CHARGE, tag.getInt("Charge"))) : MAX_CHARGE;
        this.scanTicker = Math.max(0, Math.min(SCAN_INTERVAL_TICKS, tag.getInt("ScanTicker")));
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
