package com.theunseen.block;

import com.theunseen.block.entity.WardTotemBlockEntity;
import com.theunseen.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Защитный тотем, делегирующий сканирование и заряд в WardTotemBlockEntity (20-тиковый серверный цикл).
 */
public class WardTotemBlock extends Block {

    public static final IntegerProperty INTEGRITY = IntegerProperty.create("integrity", 1, 3);
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);

    public WardTotemBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(INTEGRITY, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(INTEGRITY);
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new WardTotemBlockEntity();
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public ActionResultType use(
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            Hand hand,
            BlockRayTraceResult hit
    ) {
        if (world.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity)) {
            return ActionResultType.PASS;
        }

        int integrity = state.getValue(INTEGRITY);
        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() == Items.CRYING_OBSIDIAN && integrity < 3) {
            TileEntity te = world.getBlockEntity(pos);
            if (te instanceof WardTotemBlockEntity) {
                ((WardTotemBlockEntity) te).repairToFull();
            } else {
                world.setBlock(pos, state.setValue(INTEGRITY, 3), 3);
            }
            if (!player.isCreative()) {
                held.shrink(1);
            }
            world.playSound(
                    null,
                    pos.getX() + 0.5D, pos.getY() + 0.9D, pos.getZ() + 0.5D,
                    ModSounds.EYE_ACTIVATE.get(),
                    SoundCategory.BLOCKS,
                    1.2F,
                    1.35F
            );
            ((ServerWorld) world).sendParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D,
                    16, 0.35D, 0.35D, 0.35D, 0.04D
            );
            player.sendMessage(
                    new TranslationTextComponent("message.theunseen.totem_repaired")
                            .withStyle(TextFormatting.AQUA),
                    Util.NIL_UUID
            );
            return ActionResultType.CONSUME;
        }

        player.displayClientMessage(
                new TranslationTextComponent("message.theunseen.totem_integrity", integrity)
                        .withStyle(integrity > 1 ? TextFormatting.AQUA : TextFormatting.RED),
                true
        );
        return ActionResultType.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        int integrity = state.getValue(INTEGRITY);
        if (random.nextInt(4 - Math.min(2, integrity - 1)) != 0) {
            return;
        }
        double angle = (world.getGameTime() * 0.14D) + random.nextDouble() * Math.PI * 2.0D;
        double r = 0.28D + integrity * 0.08D;
        double px = pos.getX() + 0.5D + Math.cos(angle) * r;
        double py = pos.getY() + 0.92D + random.nextDouble() * 0.25D;
        double pz = pos.getZ() + 0.5D + Math.sin(angle) * r;
        world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 0.0D, 0.015D, 0.0D);
    }
}
