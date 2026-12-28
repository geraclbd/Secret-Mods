package com.theunseen.block;

import com.theunseen.block.entity.UnseenAltarBlockEntity;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.BooleanProperty;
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

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Алтарь Незримого, связанный с UnseenAltarBlockEntity и 3D-рендерером UnseenAltarRenderer:
 * - ПКМ с Оком Бога Ужаса запускает 100-тиковый ритуал призыва/изгнания HorrorGodEntity;
 * - Shift+ПКМ с Оком Бога Ужаса очищает и отталкивает ближайших сталкеров;
 * - ПКМ с Сердцем Бездны изгоняет всех сущностей ужаса и снимает оцепенение.
 */
public class UnseenAltarBlock extends Block {

    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

    public UnseenAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new UnseenAltarBlockEntity();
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
        ItemStack held = player.getItemInHand(hand);
        boolean holdingEye = held.getItem() == ModItems.EYE_OF_HORROR_GOD.get();
        boolean holdingHeart = held.getItem() == ModItems.ABYSSAL_HEART.get();
        boolean holdingLantern = held.getItem() == ModItems.ABYSSAL_LANTERN.get();

        // v1.1.0 Protective Cleansing / Ending 2 (True Sealed) / Ending 3 (Abyssal Pact) / New Game+
        if (!world.isClientSide && player instanceof ServerPlayerEntity && world instanceof net.minecraft.world.server.ServerWorld) {
            net.minecraft.world.server.ServerWorld sw = (net.minecraft.world.server.ServerWorld) world;
            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            com.theunseen.data.HorrorWorldData hData = com.theunseen.data.HorrorWorldData.get(sw);
            int effDay = com.theunseen.horror.HorrorEventHandler.getEffectiveProgressionDay(sw);
            if (holdingEye && hData.isCurseCleared() && !hData.isDay21Active()) {
                com.theunseen.horror.RitualManager.startNewGamePlus(sw.getServer());
                return ActionResultType.CONSUME;
            }
            if (holdingLantern && com.theunseen.horror.RitualManager.isProtectedAltarSite(sw, pos)) {
                if (effDay >= 19 && com.theunseen.horror.SanityManager.getSanity(sp) >= 50.0F && !hData.isCurseCleared()) {
                    com.theunseen.horror.RitualManager.triggerEnding(sw.getServer(), "sealed");
                } else {
                    com.theunseen.horror.RitualManager.performCleansingRitual(sw, pos, sp);
                }
                return ActionResultType.CONSUME;
            }
            if (holdingHeart && effDay >= 19 && com.theunseen.horror.SanityManager.getSanity(sp) <= 35.0F && !hData.isCurseCleared()) {
                com.theunseen.horror.RitualManager.triggerEnding(sw.getServer(), "abyssal");
                return ActionResultType.CONSUME;
            }
        }

        if (!holdingEye && !holdingHeart) {
            if (!world.isClientSide && player instanceof ServerPlayerEntity) {
                world.playSound(
                        null,
                        pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                        ModSounds.WHISPER.get(),
                        SoundCategory.BLOCKS,
                        0.9F,
                        0.6F
                );
                player.displayClientMessage(
                        new TranslationTextComponent("message.theunseen.altar_needs_eye")
                                .withStyle(TextFormatting.DARK_RED),
                        true
                );
            }
            return ActionResultType.sidedSuccess(world.isClientSide);
        }

        if (world.isClientSide) {
            return ActionResultType.SUCCESS;
        }

        if (!(player instanceof ServerPlayerEntity)) {
            return ActionResultType.PASS;
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;

        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof UnseenAltarBlockEntity)) {
            return ActionResultType.PASS;
        }
        UnseenAltarBlockEntity altar = (UnseenAltarBlockEntity) te;

        if (altar.isRitualRunning() || altar.isCoolingDown()) {
            serverPlayer.sendMessage(
                    new TranslationTextComponent("message.theunseen.altar_recharging")
                            .withStyle(TextFormatting.GRAY),
                    Util.NIL_UUID
            );
            return ActionResultType.CONSUME;
        }

        int mode;
        if (holdingHeart) {
            mode = UnseenAltarBlockEntity.MODE_HEART_BANISH;
        } else if (serverPlayer.isShiftKeyDown()) {
            mode = UnseenAltarBlockEntity.MODE_EYE_WARD_CALM;
        } else {
            mode = UnseenAltarBlockEntity.MODE_EYE_SUMMON_OR_BANISH;
        }

        ItemStack offered = held.copy();
        offered.setCount(1);
        if (altar.startRitual(serverPlayer, offered, mode)) {
            if (!serverPlayer.isCreative()) {
                held.shrink(1);
            }
            serverPlayer.getCooldowns().addCooldown(held.getItem(), 110);
            serverPlayer.sendMessage(
                    new TranslationTextComponent("message.theunseen.altar_ritual_calm")
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
        }
        return ActionResultType.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            TileEntity te = world.getBlockEntity(pos);
            if (te instanceof UnseenAltarBlockEntity) {
                ((UnseenAltarBlockEntity) te).dropHeldItem();
            }
        }
        super.onRemove(state, world, pos, newState, isMoving);
    }

    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;

        if (random.nextInt(4) == 0) {
            world.addParticle(
                    ModParticles.SHADOW_SMOKE.get(),
                    cx + (random.nextDouble() - 0.5D) * 0.65D,
                    cy + random.nextDouble() * 0.25D,
                    cz + (random.nextDouble() - 0.5D) * 0.65D,
                    0.0D, 0.025D, 0.0D
            );
        }
        if (state.getValue(ACTIVATED) && random.nextInt(2) == 0) {
            world.addParticle(
                    ModParticles.BLOOD_MIST.get(),
                    cx + (random.nextDouble() - 0.5D) * 0.9D,
                    cy + 0.2D + random.nextDouble() * 0.45D,
                    cz + (random.nextDouble() - 0.5D) * 0.9D,
                    0.0D, 0.02D, 0.0D
            );
            world.addParticle(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    cx + (random.nextDouble() - 0.5D) * 0.55D,
                    cy + 0.15D,
                    cz + (random.nextDouble() - 0.5D) * 0.55D,
                    0.0D, 0.04D, 0.0D
            );
        }
    }
}
