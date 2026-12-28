package com.theunseen.block;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

/**
 * Светящийся медвежий капкан:
 * - При срабатывании на Unseen/Frenzied громко лязгает (alarm), фиксирует цель на 80 тиков и наносит урон;
 * - Повторно взводится правым кликом (armed=false -> true).
 */
public class LuminousBearTrapBlock extends Block {

    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    public static final DirectionProperty FACING = HorizontalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 3.0D, 15.0D);
    private static final int HOLD_TICKS = 80;

    public LuminousBearTrapBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ARMED, true)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ARMED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState()
                .setValue(ARMED, true)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                Hand hand, BlockRayTraceResult hit) {
        if (state.getValue(ARMED)) {
            return ActionResultType.PASS;
        }
        if (world.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        world.setBlock(pos, state.setValue(ARMED, true), 3);
        world.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D,
                SoundEvents.IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, 1.15F);
        return ActionResultType.CONSUME;
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (world.isClientSide || !(world instanceof ServerWorld) || !state.getValue(ARMED)) {
            return;
        }
        if (!(entity instanceof UnseenEntity) && !(entity instanceof FrenziedEntity)) {
            return;
        }
        if (!entity.isAlive()) {
            return;
        }

        ServerWorld sw = (ServerWorld) world;
        LivingEntity horror = (LivingEntity) entity;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.1D;
        double cz = pos.getZ() + 0.5D;

        sw.setBlock(pos, state.setValue(ARMED, false), 3);
        horror.teleportTo(cx, cy, cz);
        horror.setDeltaMovement(Vector3d.ZERO);
        horror.hurtMarked = true;
        horror.hurt(DamageSource.MAGIC, 6.0F);
        horror.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, HOLD_TICKS, 6, false, true));
        horror.addEffect(new EffectInstance(Effects.WEAKNESS, HOLD_TICKS, 1, false, true));

        if (horror instanceof FrenziedEntity) {
            ((FrenziedEntity) horror).interruptFrenzyRush(HOLD_TICKS);
        } else if (horror instanceof UnseenEntity) {
            ((UnseenEntity) horror).applyTeleportLock(HOLD_TICKS);
        }

        sw.sendParticles(ParticleTypes.CRIT, cx, cy + 0.4D, cz, 14, 0.3D, 0.25D, 0.3D, 0.12D);
        sw.playSound(null, cx, cy, cz, ModSounds.TRAP_SNAP.get(), SoundCategory.BLOCKS, 2.2F, 1.0F);

        List<ServerPlayerEntity> nearbyPlayers = sw.getEntitiesOfClass(
                ServerPlayerEntity.class, new AxisAlignedBB(pos).inflate(24.0D), ServerPlayerEntity::isAlive
        );
        for (ServerPlayerEntity p : nearbyPlayers) {
            HorrorEventHandler.grantAdvancement(p, HorrorEventHandler.ADV_TRAP_HORROR);
        }
    }
}
