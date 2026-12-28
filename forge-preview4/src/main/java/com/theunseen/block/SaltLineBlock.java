package com.theunseen.block;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

/**
 * Дорожка из каменной соли:
 * - Выдерживает 3 отпугивания (charges=3 -> 2 -> 1 -> исчезает);
 * - Обжигает и отбрасывает UnseenEntity и FrenziedEntity при попытке переступить порог.
 */
public class SaltLineBlock extends Block {

    public static final IntegerProperty CHARGES = IntegerProperty.create("charges", 1, 3);
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    public SaltLineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGES, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(CHARGES);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        BlockPos below = pos.below();
        return world.getBlockState(below).isFaceSturdy(world, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                  IWorld world, BlockPos currentPos, BlockPos facingPos) {
        if (facing == Direction.DOWN && !state.canSurvive(world, currentPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, world, currentPos, facingPos);
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (world.isClientSide || !(world instanceof ServerWorld)) {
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
        if (horror.hurtTime > 2) {
            return;
        }

        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.25D;
        double cz = pos.getZ() + 0.5D;

        Vector3d away = new Vector3d(horror.getX() - cx, 0.0D, horror.getZ() - cz);
        double lenSq = away.lengthSqr();
        double nx = 0.0D;
        double nz = 1.0D;
        if (lenSq > 1.0E-6D) {
            double inv = 1.0D / Math.sqrt(lenSq);
            nx = away.x * inv;
            nz = away.z * inv;
        }
        horror.setDeltaMovement(nx * 1.15D, 0.34D, nz * 1.15D);
        horror.hurtMarked = true;
        horror.hurt(DamageSource.MAGIC, 3.0F);
        horror.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 45, 2, false, true));

        if (horror instanceof FrenziedEntity) {
            ((FrenziedEntity) horror).interruptFrenzyRush(40);
        }

        sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 12, 0.35D, 0.25D, 0.35D, 0.05D);
        sw.sendParticles(ModParticles.SHADOW_SMOKE.get(), cx, cy + 0.2D, cz, 8, 0.35D, 0.3D, 0.35D, 0.03D);
        sw.playSound(null, cx, cy, cz, ModSounds.SALT_BURN.get(), SoundCategory.BLOCKS, 1.4F, 1.0F);

        List<ServerPlayerEntity> nearbyPlayers = sw.getEntitiesOfClass(
                ServerPlayerEntity.class, new AxisAlignedBB(pos).inflate(20.0D), ServerPlayerEntity::isAlive
        );
        for (ServerPlayerEntity p : nearbyPlayers) {
            HorrorEventHandler.grantAdvancement(p, HorrorEventHandler.ADV_SALT_DEFENSE);
        }

        int charges = state.getValue(CHARGES);
        if (charges > 1) {
            sw.setBlock(pos, state.setValue(CHARGES, charges - 1), 3);
        } else {
            sw.destroyBlock(pos, false);
        }
    }
}
