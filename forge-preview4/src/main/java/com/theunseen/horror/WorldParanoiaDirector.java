package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Директор психологического газлайтинга базы игрока:
 * - работает строго вне поля зрения за спиной игрока (dot < -0.2),
 * - категорически запрещено трогать/ломать любые блоки с BlockEntity (сундуки, печи, механизмы других модов).
 */
public final class WorldParanoiaDirector {

    private static final double BEHIND_DOT_THRESHOLD = -0.20D;

    private WorldParanoiaDirector() {
    }

    public static boolean triggerParanoiaEvent(ServerPlayerEntity player, boolean force) {
        if (player == null || !player.isAlive() || (!force && !HorrorEventHandler.isValidHorrorTarget(player))) {
            return false;
        }
        ServerWorld world = player.getLevel();
        if (world == null || world.isClientSide || NightmareRealmManager.isInNightmareRealm(player)) {
            return false;
        }
        if (!HorrorEventHandler.canModifyWorldBlocks(world, null)) {
            return false;
        }
        if (!force && !world.isNight() && HorrorEventHandler.getEffectiveLightLevel(world, player) >= 8) {
            return false;
        }

        Random random = player.getRandom();
        int start = random.nextInt(3);
        for (int i = 0; i < 3; i++) {
            int action = (start + i) % 3;
            boolean ok;
            if (action == 0) {
                ok = toggleDoorBehind(player);
            } else if (action == 1) {
                ok = snuffTorchesBehind(player);
            } else {
                ok = placeParanoiaSignBehind(player);
            }
            if (ok) {
                return true;
            }
        }
        return false;
    }

    public static boolean toggleDoorBehind(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        BlockPos origin = player.blockPosition();
        List<BlockPos> candidates = new ArrayList<BlockPos>();

        for (int dx = -14; dx <= 14; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -14; dz <= 14; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!HorrorEventHandler.isSafeBreakableBlock(world, pos, null)
                            || !isStrictlyBehindPlayer(player, pos)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(pos);
                    if (!state.is(ModTags.STALKER_INTERACTABLE_DOORS)) {
                        continue;
                    }
                    if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) {
                        continue;
                    }
                    candidates.add(pos.immutable());
                }
            }
        }

        if (candidates.isEmpty()) {
            return false;
        }

        BlockPos chosen = candidates.get(player.getRandom().nextInt(candidates.size()));
        if (!HorrorEventHandler.isSafeBreakableBlock(world, chosen, null)) {
            return false;
        }
        BlockState state = world.getBlockState(chosen);
        if (state.getBlock() instanceof DoorBlock) {
            boolean open = !state.getValue(DoorBlock.OPEN);
            ((DoorBlock) state.getBlock()).setOpen(world, state, chosen, open);
            world.playSound(
                    null,
                    chosen.getX() + 0.5D, chosen.getY() + 1.0D, chosen.getZ() + 0.5D,
                    open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundCategory.BLOCKS,
                    0.55F,
                    0.62F
            );
            return true;
        }
        if (state.getBlock() instanceof FenceGateBlock) {
            boolean open = !state.getValue(FenceGateBlock.OPEN);
            world.setBlock(chosen, state.setValue(FenceGateBlock.OPEN, open), 10);
            world.playSound(
                    null,
                    chosen.getX() + 0.5D, chosen.getY() + 0.5D, chosen.getZ() + 0.5D,
                    open ? SoundEvents.FENCE_GATE_OPEN : SoundEvents.FENCE_GATE_CLOSE,
                    SoundCategory.BLOCKS,
                    0.55F,
                    0.62F
            );
            return true;
        }
        if (state.getBlock() instanceof TrapDoorBlock) {
            boolean open = !state.getValue(TrapDoorBlock.OPEN);
            world.setBlock(chosen, state.setValue(TrapDoorBlock.OPEN, open), 10);
            world.playSound(
                    null,
                    chosen.getX() + 0.5D, chosen.getY() + 0.5D, chosen.getZ() + 0.5D,
                    open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                    SoundCategory.BLOCKS,
                    0.55F,
                    0.62F
            );
            return true;
        }
        return false;
    }

    public static boolean snuffTorchesBehind(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        BlockPos origin = player.blockPosition();
        List<BlockPos> torches = new ArrayList<BlockPos>();

        for (int dx = -16; dx <= 16; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -16; dz <= 16; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!HorrorEventHandler.canModifyWorldBlocksAt(world, pos, null)
                            || !world.isLoaded(pos) || !isStrictlyBehindPlayer(player, pos)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(pos);
                    boolean silentLit = HorrorEventHandler.isSilentlyExtinguishableLitBlock(state);
                    boolean safeTorch = state.is(ModTags.STALKER_BREAKABLE_LIGHTS) && isSafeNonBlockEntity(world, pos);
                    if (silentLit || safeTorch) {
                        torches.add(pos.immutable());
                    }
                }
            }
        }

        if (torches.isEmpty()) {
            return false;
        }

        Collections.shuffle(torches, player.getRandom());
        float ratio = 0.30F + player.getRandom().nextFloat() * 0.20F; // 30%–50%
        int toSnuff = Math.max(1, Math.min(6, Math.round(torches.size() * ratio)));

        for (int i = 0; i < toSnuff; i++) {
            BlockPos pos = torches.get(i);
            if (!HorrorEventHandler.canModifyWorldBlocksAt(world, pos, null) || !world.isLoaded(pos)) {
                continue;
            }
            BlockState state = world.getBlockState(pos);
            if (HorrorEventHandler.isSilentlyExtinguishableLitBlock(state)) {
                HorrorEventHandler.trySilentlySnuffLitBlock(world, pos, null);
                continue;
            }
            if (!HorrorEventHandler.isSafeBreakableBlock(world, pos, null)) {
                continue;
            }
            world.destroyBlock(pos, true);
            world.sendParticles(
                    ModParticles.SHADOW_SMOKE.get(),
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    6, 0.2D, 0.2D, 0.2D, 0.02D
            );
            world.playSound(
                    null,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.FIRE_EXTINGUISH,
                    SoundCategory.BLOCKS,
                    0.45F,
                    0.65F
            );
        }
        return true;
    }

    public static boolean placeParanoiaSignBehind(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        Random random = player.getRandom();
        Vector3d look = player.getViewVector(1.0F);
        double backAngle = Math.atan2(-look.z, -look.x);

        for (int attempt = 0; attempt < 24; attempt++) {
            double dist = 14.0D + random.nextDouble() * 12.0D;
            double angle = backAngle + (random.nextDouble() - 0.5D) * Math.toRadians(70.0D);
            int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
            int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);

            BlockPos ground = HorrorEventHandler.findSafeGroundPos(world, sx, MathHelper.floor(player.getY()), sz, 5);
            if (ground == null || !isStrictlyBehindPlayer(player, ground)) {
                continue;
            }
            // Никогда не заменяем не-воздух или блоки с BlockEntity
            BlockPos below = ground.below();
            if (!HorrorEventHandler.canModifyWorldBlocksAt(world, ground, null)
                    || !isSafeNonBlockEntity(world, below) || !world.isEmptyBlock(ground) || !isSafeNonBlockEntity(world, ground)) {
                continue;
            }

            float yawToPlayer = (float) (MathHelper.atan2(
                    player.getZ() - (ground.getZ() + 0.5D),
                    player.getX() - (ground.getX() + 0.5D)
            ) * (180.0D / Math.PI)) - 90.0F;
            int rot = MathHelper.floor((double) ((yawToPlayer + 180.0F) * 16.0F / 360.0F) + 0.5D) & 15;

            BlockState signState = Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
            world.setBlock(ground, signState, 3);
            TileEntity te = world.getBlockEntity(ground);
            if (te instanceof SignTileEntity) {
                SignTileEntity sign = (SignTileEntity) te;
                String playerName = player.getName().getString();
                sign.setMessage(0, new TranslationTextComponent("sign.theunseen.paranoia.0").withStyle(TextFormatting.DARK_RED));
                sign.setMessage(1, new TranslationTextComponent("sign.theunseen.paranoia.1").withStyle(TextFormatting.DARK_RED));
                sign.setMessage(2, new TranslationTextComponent("sign.theunseen.paranoia.2", playerName).withStyle(TextFormatting.DARK_RED));
                sign.setMessage(3, new TranslationTextComponent("sign.theunseen.paranoia.3").withStyle(TextFormatting.DARK_RED));
                sign.setChanged();
                world.sendBlockUpdated(ground, signState, signState, 3);
            }
            world.playSound(
                    null,
                    ground.getX() + 0.5D, ground.getY() + 0.5D, ground.getZ() + 0.5D,
                    ModSounds.WHISPER.get(),
                    SoundCategory.HOSTILE,
                    0.75F,
                    0.55F
            );
            return true;
        }
        return false;
    }

    private static boolean isStrictlyBehindPlayer(ServerPlayerEntity player, BlockPos pos) {
        Vector3d rawLook = player.getViewVector(1.0F);
        Vector3d rawToPos = new Vector3d(
                (pos.getX() + 0.5D) - player.getX(),
                (pos.getY() + 0.5D) - player.getEyeY(),
                (pos.getZ() + 0.5D) - player.getZ()
        );
        double lSq = rawLook.lengthSqr();
        double tSq = rawToPos.lengthSqr();
        if (lSq <= 1.0E-6D || tSq <= 1.0E-6D) {
            return false;
        }
        double dot = rawLook.dot(rawToPos) / Math.sqrt(lSq * tSq);
        return Double.isFinite(dot) && dot < BEHIND_DOT_THRESHOLD;
    }

    private static boolean isSafeNonBlockEntity(ServerWorld world, BlockPos pos) {
        if (world == null || pos == null || !world.isLoaded(pos)) {
            return false;
        }
        if (world.getBlockEntity(pos) != null) {
            return false;
        }
        return !world.getBlockState(pos).hasTileEntity();
    }
}
