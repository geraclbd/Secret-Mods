package com.theunseen.dimension;

import com.theunseen.TheUnseenMod;
import com.theunseen.block.UnseenAltarBlock;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ISeeYouTracker;
import com.theunseen.init.ModBlocks;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalInfo;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.DamageSource;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Карманное измерение Кошмара (theunseen:nightmare_realm):
 * - безопасный перенос с предзагрузкой чанков и без создания ванильных порталов (ITeleporter),
 * - перехват смерти во время кошмара 15–19 дней с сохранением инвентаря и точки возврата,
 * - процедурный коридор/паркур с преследованием от Бога Ужаса и порталом-выходом.
 */
public final class NightmareRealmManager {

    public static final RegistryKey<World> NIGHTMARE_REALM = RegistryKey.create(
            Registry.DIMENSION_REGISTRY,
            new ResourceLocation(TheUnseenMod.MOD_ID, "nightmare_realm")
    );

    public static final int CORRIDOR_Y = 80;
    public static final int EXIT_Z = 92;
    private static final int MIDPOINT_Z = 48;
    private static final int GATE_Z = 79;
    private static final double VOID_FALL_Y = 62.0D;
    private static final Set<UUID> DIED_IN_NIGHTMARE = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> CAPTURING_PLAYERS = ConcurrentHashMap.newKeySet();
    // Per-player Nightmare 2.0 state (UUID-only, cleared on logout/exit/server stop)
    private static final Set<UUID> SHIFT_DOOR_CLOSED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> FALSE_EXIT_TRIGGERED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> MIDPOINT_REACHED = ConcurrentHashMap.newKeySet();
    private static final java.util.Map<UUID, Integer> RUNE_PUZZLE_MASK = new ConcurrentHashMap<UUID, Integer>();

    private NightmareRealmManager() {
    }

    public static void clearPlayerRuntime(@Nullable UUID playerId) {
        if (playerId != null) {
            DIED_IN_NIGHTMARE.remove(playerId);
            CAPTURING_PLAYERS.remove(playerId);
            SHIFT_DOOR_CLOSED.remove(playerId);
            FALSE_EXIT_TRIGGERED.remove(playerId);
            MIDPOINT_REACHED.remove(playerId);
            RUNE_PUZZLE_MASK.remove(playerId);
        }
    }

    public static void clearAllRuntimeCaches() {
        DIED_IN_NIGHTMARE.clear();
        CAPTURING_PLAYERS.clear();
        SHIFT_DOOR_CLOSED.clear();
        FALSE_EXIT_TRIGGERED.clear();
        MIDPOINT_REACHED.clear();
        RUNE_PUZZLE_MASK.clear();
    }

    /**
     * Cleans up entities in a disconnecting player's Nightmare Realm lane only if no
     * other alive player currently shares that lane slot.
     */
    public static void cleanupLaneForLogout(@Nullable MinecraftServer server, @Nullable UUID playerId) {
        if (server == null || playerId == null) {
            return;
        }
        ServerWorld realm = server.getLevel(NIGHTMARE_REALM);
        if (realm == null) {
            return;
        }
        int laneX = getLaneOriginX(playerId);
        for (ServerPlayerEntity other : realm.players()) {
            if (!other.getUUID().equals(playerId) && other.isAlive()
                    && getLaneOriginX(other.getUUID()) == laneX) {
                return;
            }
        }
        cleanupLaneEntities(realm, laneX);
    }

    public static void cleanupPlayerSession(@Nullable MinecraftServer server, @Nullable ServerPlayerEntity player) {
        if (server == null || player == null) {
            return;
        }
        UUID playerId = player.getUUID();
        FalseAwakeningManager.clearPlayer(playerId);
        player.getPersistentData().remove("TheUnseenFalseRoom");
        DIED_IN_NIGHTMARE.remove(playerId);
        ServerWorld realm = server.getLevel(NIGHTMARE_REALM);
        if (realm != null) {
            cleanupLaneEntities(realm, getLaneOriginX(playerId));
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld != null) {
            HorrorWorldData data = HorrorWorldData.get(overworld);
            if (!data.isParkourActive()) {
                data.removeReturnPosition(playerId);
            }
        }
        HorrorEventHandler.syncPlayer(player, true);
    }

    public static int getLaneOriginX(UUID playerId) {
        return Math.floorMod(playerId.hashCode(), 64) * 96;
    }

    public static boolean isInNightmareRealm(@Nullable Entity entity) {
        return entity != null && entity.level != null && NIGHTMARE_REALM.equals(entity.level.dimension());
    }

    private static boolean isHazardBlock(ServerWorld world, BlockPos pos) {
        if (!world.isLoaded(pos)) {
            return true;
        }
        BlockState state = world.getBlockState(pos);
        if (state.getFluidState().is(FluidTags.LAVA)) {
            return true;
        }
        return state.is(Blocks.FIRE)
                || state.is(Blocks.SOUL_FIRE)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.CAMPFIRE)
                || state.is(Blocks.SOUL_CAMPFIRE)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.WITHER_ROSE);
    }

    private static boolean isSafeStandSpot(ServerWorld world, double x, double y, double z, boolean requireSolidBelow) {
        int bx = MathHelper.floor(x);
        int by = MathHelper.floor(y);
        int bz = MathHelper.floor(z);
        BlockPos feet = new BlockPos(bx, by, bz);
        BlockPos head = feet.above();
        BlockPos below = feet.below();
        if (!world.isLoaded(feet) || !world.isLoaded(head) || !world.isLoaded(below)) {
            return false;
        }
        if (isHazardBlock(world, feet) || isHazardBlock(world, head) || isHazardBlock(world, below)) {
            return false;
        }
        if (requireSolidBelow && world.getBlockState(below).getCollisionShape(world, below).isEmpty()) {
            return false;
        }
        AxisAlignedBB playerBox = new AxisAlignedBB(
                x - 0.35D, y, z - 0.35D,
                x + 0.35D, y + 1.85D, z + 0.35D
        );
        return world.noCollision(playerBox);
    }

    private static boolean hasSafeSupportBelow(ServerWorld world, int bx, int by, int bz) {
        for (int dy = 1; dy <= 6; dy++) {
            int cy = by - dy;
            if (cy <= 1) {
                return false;
            }
            BlockPos check = new BlockPos(bx, cy, bz);
            if (!world.isLoaded(check)) {
                return false;
            }
            if (isHazardBlock(world, check)) {
                return false;
            }
            if (!world.getBlockState(check).getCollisionShape(world, check).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static Vector3d tryResolveSafeReturnPos(ServerWorld world, double rawX, double rawY, double rawZ) {
        double x = Double.isFinite(rawX) ? rawX : 0.5D;
        double z = Double.isFinite(rawZ) ? rawZ : 0.5D;
        double maxY = world.dimensionType().hasCeiling() ? 120.0D : 250.0D;
        double startY = Double.isFinite(rawY) ? MathHelper.clamp(rawY, 4.0D, maxY) : 64.0D;

        int cx = MathHelper.floor(x) >> 4;
        int cz = MathHelper.floor(z) >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.getChunk(cx + dx, cz + dz);
            }
        }

        int baseX = MathHelper.floor(x);
        int baseY = MathHelper.floor(startY);
        int baseZ = MathHelper.floor(z);

        if (isSafeStandSpot(world, x, startY, z, true)
                || (isSafeStandSpot(world, x, startY, z, false) && hasSafeSupportBelow(world, baseX, baseY, baseZ))) {
            return new Vector3d(x, startY, z);
        }

        // Сканируем вверх на предмет выхода из блоков/лавы
        for (int dy = 1; dy <= 20; dy++) {
            double candidateY = startY + dy;
            if (candidateY > (world.dimensionType().hasCeiling() ? 122.0D : 252.0D)) {
                break;
            }
            if (isSafeStandSpot(world, x, candidateY, z, false)
                    && hasSafeSupportBelow(world, baseX, MathHelper.floor(candidateY), baseZ)) {
                return new Vector3d(x, candidateY, z);
            }
        }

        // Спиральный поиск ближайшей безопасной твёрдой площадки
        for (int r = 1; r <= 6; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    double tx = baseX + dx + 0.5D;
                    double tz = baseZ + dz + 0.5D;
                    for (int dy = -3; dy <= 8; dy++) {
                        double ty = MathHelper.clamp(baseY + dy, 4.0D, maxY);
                        if (isSafeStandSpot(world, tx, ty, tz, true)) {
                            return new Vector3d(tx, ty, tz);
                        }
                    }
                }
            }
        }

        // Запасной вариант: поверхность heightmap (если мир без потолка)
        if (!world.dimensionType().hasCeiling()) {
            int surfY = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, baseX, baseZ);
            if (surfY > 2) {
                for (int dy = 0; dy <= 12; dy++) {
                    double ty = MathHelper.clamp(surfY + dy, 4.0D, 252.0D);
                    if (isSafeStandSpot(world, baseX + 0.5D, ty, baseZ + 0.5D, false)
                            && hasSafeSupportBelow(world, baseX, MathHelper.floor(ty), baseZ)) {
                        return new Vector3d(baseX + 0.5D, ty, baseZ + 0.5D);
                    }
                }
            }
        }

        return null;
    }

    public static Vector3d resolveSafeReturnPos(ServerWorld world, double rawX, double rawY, double rawZ) {
        Vector3d resolved = tryResolveSafeReturnPos(world, rawX, rawY, rawZ);
        if (resolved != null) {
            return resolved;
        }
        double x = Double.isFinite(rawX) ? rawX : 0.5D;
        double z = Double.isFinite(rawZ) ? rawZ : 0.5D;
        if (!world.dimensionType().hasCeiling()) {
            int baseX = MathHelper.floor(x);
            int baseZ = MathHelper.floor(z);
            int surfY = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, baseX, baseZ);
            return new Vector3d(baseX + 0.5D, MathHelper.clamp(Math.max(64.0D, surfY + 1.0D), 4.0D, 252.0D), baseZ + 0.5D);
        }
        double maxY = 120.0D;
        double startY = Double.isFinite(rawY) ? MathHelper.clamp(rawY, 4.0D, maxY) : 64.0D;
        return new Vector3d(x, Math.min(startY + 2.0D, 122.0D), z);
    }

    @Nullable
    public static ServerPlayerEntity returnPlayerFromSavedPosition(
            MinecraftServer server,
            ServerPlayerEntity player,
            @Nullable HorrorWorldData.SavedReturnPosition ret
    ) {
        if (server == null || player == null) {
            return null;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return null;
        }

        if (ret != null && ret.dimension != null && !NIGHTMARE_REALM.equals(ret.dimension)) {
            ServerWorld savedWorld = server.getLevel(ret.dimension);
            if (savedWorld != null) {
                Vector3d safeSaved = tryResolveSafeReturnPos(savedWorld, ret.x, ret.y, ret.z);
                if (safeSaved != null) {
                    return returnPlayerSafely(player, savedWorld, safeSaved.x, safeSaved.y, safeSaved.z, ret.yaw, ret.pitch);
                }
            }
        }

        // Если измерение удалено/недоступно или безопасная опора не найдена — безопасный откат в Overworld (кровать/спавн)
        BlockPos bed = World.OVERWORLD.equals(player.getRespawnDimension()) ? player.getRespawnPosition() : null;
        BlockPos fallback = (bed != null) ? bed : overworld.getSharedSpawnPos();
        double fx = fallback.getX() + 0.5D;
        double fy = (bed != null) ? (fallback.getY() + 0.6D) : Math.max(64.0D, fallback.getY() + 1.0D);
        double fz = fallback.getZ() + 0.5D;
        return returnPlayerSafely(player, overworld, fx, fy, fz, player.yRot, 0.0F);
    }

    @Nullable
    public static ServerPlayerEntity returnPlayerSafely(
            ServerPlayerEntity player,
            ServerWorld targetWorld,
            double rawX, double rawY, double rawZ,
            float yaw, float pitch
    ) {
        if (player == null || targetWorld == null) {
            return null;
        }
        Vector3d safePos = resolveSafeReturnPos(targetWorld, rawX, rawY, rawZ);
        ServerPlayerEntity moved = safeTeleport(player, targetWorld, safePos.x, safePos.y, safePos.z, yaw, pitch);
        if (moved == null) {
            return null;
        }
        moved.fallDistance = 0.0F;
        moved.setDeltaMovement(Vector3d.ZERO);
        moved.hurtMarked = true;
        moved.clearFire();
        moved.invulnerableTime = Math.max(moved.invulnerableTime, 60);
        moved.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 60, 4, false, true));
        moved.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 60, 0, false, false));
        moved.addEffect(new EffectInstance(Effects.SLOW_FALLING, 100, 0, false, true));
        return moved;
    }

    @Nullable
    public static ServerPlayerEntity safeTeleport(
            ServerPlayerEntity player,
            ServerWorld targetWorld,
            double x, double y, double z,
            float yaw, float pitch
    ) {
        if (player == null || targetWorld == null) {
            return null;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            return null;
        }

        double safeY = MathHelper.clamp(y, 5.0D, 250.0D);
        float safePitch = MathHelper.clamp(pitch, -90.0F, 90.0F);

        // Предзагружаем сетку 3x3 чанков до переноса, чтобы исключить падение в пустоту
        int cx = MathHelper.floor(x) >> 4;
        int cz = MathHelper.floor(z) >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                targetWorld.getChunk(cx + dx, cz + dz);
            }
        }

        if (player.isSleeping()) {
            player.stopSleeping();
        }
        if (player.getPose() == Pose.SLEEPING) {
            player.setPose(Pose.STANDING);
        }
        if (player.isPassenger()) {
            player.stopRiding();
        }
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        }

        if (player.getLevel() == targetWorld) {
            player.teleportTo(targetWorld, x, safeY, z, yaw, safePitch);
        } else {
            Entity moved = player.changeDimension(targetWorld, new ExactPortalTeleporter(x, safeY, z, yaw, safePitch));
            if (!(moved instanceof ServerPlayerEntity)) {
                return null;
            }
            player = (ServerPlayerEntity) moved;
        }

        player.fallDistance = 0.0F;
        player.setDeltaMovement(Vector3d.ZERO);
        player.hurtMarked = true;
        player.addEffect(new EffectInstance(Effects.SLOW_FALLING, 40, 0, false, false));
        player.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 20, 4, false, false));
        return player;
    }

    public static boolean capturePlayerIntoNightmare(ServerPlayerEntity player) {
        return capturePlayerIntoNightmareInternal(player, false) != null;
    }

    @Nullable
    private static ServerPlayerEntity capturePlayerIntoNightmareInternal(ServerPlayerEntity player, boolean healAfterCapture) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return null;
        }
        UUID playerId = player.getUUID();
        if (!CAPTURING_PLAYERS.add(playerId)) {
            return null;
        }
        try {
            MinecraftServer server = player.getLevel().getServer();
            ServerWorld realm = server.getLevel(NIGHTMARE_REALM);
            if (realm == null) {
                return null;
            }

            HorrorWorldData data = HorrorWorldData.get(player.getLevel());
            if (!isInNightmareRealm(player)) {
                HorrorWorldData.SavedReturnPosition existing = data.getReturnPosition(playerId);
                if (existing == null || NIGHTMARE_REALM.equals(existing.dimension)) {
                    data.saveReturnPosition(
                            playerId,
                            player.getLevel().dimension(),
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            player.yRot,
                            player.xRot
                    );
                }
            }

            ISeeYouTracker.stopForPlayer(playerId, server);

            int laneX = getLaneOriginX(playerId);
            clearPlayerRuntime(playerId);
            cleanupLaneEntities(realm, laneX);
            buildNightmareCorridor(realm, laneX);
            spawnLanePursuers(realm, laneX, player);

            if (player.isSleeping()) {
                player.stopSleeping();
            }
            if (player.getPose() == Pose.SLEEPING) {
                player.setPose(Pose.STANDING);
            }
            if (player.isPassenger()) {
                player.stopRiding();
            }
            if (player.containerMenu != player.inventoryMenu) {
                player.closeContainer();
            }
            if (healAfterCapture) {
                player.setHealth(Math.max(8.0F, player.getMaxHealth() * 0.5F));
                player.clearFire();
            }
            ServerPlayerEntity moved = safeTeleport(player, realm, laneX + 0.5D, CORRIDOR_Y + 1.1D, 0.5D, 0.0F, 0.0F);
            if (moved == null) {
                return null;
            }
            player = moved;
            if (healAfterCapture) {
                player.setHealth(Math.max(8.0F, player.getMaxHealth() * 0.5F));
                player.clearFire();
            }

            player.addEffect(new EffectInstance(Effects.BLINDNESS, 50, 0, false, true));
            player.sendMessage(
                    new TranslationTextComponent("message.theunseen.nightmare_captured")
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
            realm.playSound(
                    null,
                    laneX + 0.5D, CORRIDOR_Y + 1.5D, 0.5D,
                    ModSounds.GOD_ROAR.get(),
                    SoundCategory.HOSTILE,
                    2.2F,
                    0.55F
            );
            HorrorEventHandler.syncPlayer(player);
            return player;
        } finally {
            CAPTURING_PLAYERS.remove(playerId);
        }
    }

    public static void releasePlayerFromNightmare(ServerPlayerEntity player) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        MinecraftServer server = player.getLevel().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }

        ServerWorld realm = server.getLevel(NIGHTMARE_REALM);
        if (realm != null) {
            cleanupLaneEntities(realm, getLaneOriginX(player.getUUID()));
        }
        clearPlayerRuntime(player.getUUID());

        HorrorWorldData data = HorrorWorldData.get(overworld);
        HorrorWorldData.SavedReturnPosition ret = data.getReturnPosition(player.getUUID());
        ServerPlayerEntity returned = returnPlayerFromSavedPosition(server, player, ret);
        if (returned == null || isInNightmareRealm(returned)) return;
        data.removeReturnPosition(player.getUUID());
        if (returned != null) {
            player = returned;
        }

        ServerWorld soundWorld = player.getLevel();
        soundWorld.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.HEARTBEAT.get(), SoundCategory.HOSTILE, 2.0F, 0.72F);
        soundWorld.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WHISPER.get(), SoundCategory.HOSTILE, 1.4F, 0.6F);
        player.sendMessage(
                new TranslationTextComponent("message.theunseen.nightmare_escaped")
                        .withStyle(TextFormatting.AQUA, TextFormatting.BOLD),
                Util.NIL_UUID
        );
        HorrorEventHandler.syncPlayer(player);
    }

    public static void releaseAllFromNightmare(MinecraftServer server) {
        if (server == null) {
            return;
        }
        List<ServerPlayerEntity> snapshot = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : snapshot) {
            if (isInNightmareRealm(player)) {
                releasePlayerFromNightmare(player);
            }
        }
    }

    private static void buildNightmareCorridor(ServerWorld realm, int laneX) {
        // Preload corridor chunks (Z = -16..112)
        int minCx = (laneX - 16) >> 4;
        int maxCx = (laneX + 16) >> 4;
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = -1; cz <= 7; cz++) {
                realm.getChunk(cx, cz);
            }
        }

        // Clear volume before rebuild
        BlockPos.Mutable clearPos = new BlockPos.Mutable();
        for (int z = -5; z <= EXIT_Z + 8; z++) {
            for (int x = laneX - 7; x <= laneX + 7; x++) {
                for (int y = CORRIDOR_Y - 4; y <= CORRIDOR_Y + 9; y++) {
                    clearPos.set(x, y, z);
                    if (!realm.isEmptyBlock(clearPos)) {
                        realm.setBlock(clearPos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // CHAMBER 1: Entry Sanctum (Z = -3..4)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                BlockPos p = new BlockPos(laneX + dx, CORRIDOR_Y, dz);
                boolean border = Math.abs(dx) == 3 || dz == -3 || dz == 4;
                boolean cross = (dx == 0 || dz == 0);
                realm.setBlock(p, border
                        ? Blocks.OBSIDIAN.defaultBlockState()
                        : (cross ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                                : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()), 2);
            }
        }
        for (int side : new int[]{-3, 3}) {
            for (int h = 1; h <= 5; h++) {
                realm.setBlock(new BlockPos(laneX + side, CORRIDOR_Y + h, -2), Blocks.POLISHED_BASALT.defaultBlockState(), 2);
            }
            realm.setBlock(new BlockPos(laneX + side, CORRIDOR_Y + 2, 3), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        }
        for (int dx = -3; dx <= 3; dx++) {
            realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + 5, -2), Blocks.OBSIDIAN.defaultBlockState(), 2);
        }

        // CHAMBER 2: Shifting Mirror Corridor (Z = 5..22) — door slams behind at Z=8 once crossed Z>=18
        for (int z = 5; z <= 22; z++) {
            for (int dx = -2; dx <= 2; dx++) {
                boolean rim = Math.abs(dx) == 2;
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, z), rim
                        ? Blocks.BASALT.defaultBlockState()
                        : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
            }
            if (z % 6 == 0) {
                for (int side : new int[]{-3, 3}) {
                    for (int h = 0; h <= 5; h++) {
                        realm.setBlock(new BlockPos(laneX + side, CORRIDOR_Y + h, z),
                                h == 4 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.POLISHED_BASALT.defaultBlockState(), 2);
                    }
                    realm.setBlock(new BlockPos(laneX + side, CORRIDOR_Y + 6, z), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                }
            }
        }

        // CHAMBER 3: Abandoned Room Echo (Z = 23..34) — flickering memory room
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 23; dz <= 34; dz++) {
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, dz),
                        (Math.abs(dx) == 3) ? Blocks.WHITE_TERRACOTTA.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
                if (Math.abs(dx) == 3 && dz % 3 == 0) {
                    for (int h = 1; h <= 4; h++) {
                        realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + h, dz), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 2);
                    }
                    realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + 2, dz), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
                }
            }
        }
        realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y + 1, 28), Blocks.COBWEB.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y + 1, 30), Blocks.SOUL_LANTERN.defaultBlockState(), 2);

        // CHAMBER 4: False Exit Trap Chamber (Z = 35..45) — decoy unlit altar + ambush
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = 35; dz <= 45; dz++) {
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, dz),
                        (dz == 40 && dx == 0) ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
            }
        }
        realm.setBlock(new BlockPos(laneX, CORRIDOR_Y + 1, 40), ModBlocks.UNSEEN_ALTAR.get().defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y + 1, 40), Blocks.IRON_BARS.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y + 1, 40), Blocks.IRON_BARS.defaultBlockState(), 2);

        // CHAMBER 5: Midpoint Checkpoint Shrine (Z = 46..52)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 46; dz <= 52; dz++) {
                boolean rim = (Math.abs(dx) == 3 || dz == 46 || dz == 52);
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, dz),
                        rim ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
            }
        }
        realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y + 1, MIDPOINT_Z), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y + 1, MIDPOINT_Z), Blocks.SOUL_LANTERN.defaultBlockState(), 2);

        // CHAMBER 6: Rune Resonance Puzzle Chamber (Z = 53..78) — 3 rune nodes unlock iron-bar gate at GATE_Z
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 53; dz <= 78; dz++) {
                boolean rim = Math.abs(dx) == 3;
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, dz),
                        rim ? Blocks.BASALT.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
            }
        }
        // 3 Rune beacon pads at (-2, 60), (2, 66), (0, 72)
        realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y, 60), Blocks.REDSTONE_BLOCK.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y + 1, 60), Blocks.SOUL_FIRE.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y, 66), Blocks.REDSTONE_BLOCK.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y + 1, 66), Blocks.SOUL_FIRE.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX, CORRIDOR_Y, 72), Blocks.REDSTONE_BLOCK.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX, CORRIDOR_Y + 1, 72), Blocks.SOUL_FIRE.defaultBlockState(), 2);

        // Sealed iron-bar gate at Z = GATE_Z (79) until all 3 runes are resonated
        for (int dx = -3; dx <= 3; dx++) {
            for (int h = 1; h <= 4; h++) {
                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + h, GATE_Z),
                        (Math.abs(dx) == 3 || h == 4) ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState(), 2);
            }
            realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y, GATE_Z), Blocks.OBSIDIAN.defaultBlockState(), 2);
        }

        // CHAMBER 7: Monumental Exit Sanctum (Z = 80..96)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -12; dz <= 4; dz++) {
                BlockPos p = new BlockPos(laneX + dx, CORRIDOR_Y, EXIT_Z + dz);
                boolean rim = (Math.abs(dx) == 4 || dz == -12 || dz == 4);
                boolean ring = (Math.abs(dx) == 2 && Math.abs(dz) <= 2) || (Math.abs(dz) == 2 && Math.abs(dx) <= 2);
                realm.setBlock(p, rim
                        ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                        : (ring ? Blocks.NETHER_BRICKS.defaultBlockState()
                                : Blocks.POLISHED_BLACKSTONE.defaultBlockState()), 2);
            }
        }
        for (int side : new int[]{-3, 3}) {
            for (int h = 1; h <= 5; h++) {
                realm.setBlock(new BlockPos(laneX + side, CORRIDOR_Y + h, EXIT_Z), Blocks.OBSIDIAN.defaultBlockState(), 2);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + 5, EXIT_Z), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
        }
        realm.setBlock(
                new BlockPos(laneX, CORRIDOR_Y + 1, EXIT_Z),
                ModBlocks.UNSEEN_ALTAR.get().defaultBlockState().setValue(UnseenAltarBlock.ACTIVATED, true),
                2
        );
        realm.setBlock(new BlockPos(laneX - 3, CORRIDOR_Y + 1, EXIT_Z - 3), Blocks.SOUL_CAMPFIRE.defaultBlockState(), 2);
        realm.setBlock(new BlockPos(laneX + 3, CORRIDOR_Y + 1, EXIT_Z - 3), Blocks.SOUL_CAMPFIRE.defaultBlockState(), 2);
    }

    private static void spawnLanePursuers(ServerWorld realm, int laneX, ServerPlayerEntity player) {
        HorrorGodEntity boss = ModEntities.HORROR_GOD.get().create(realm);
        if (boss != null) {
            BlockPos anchor = new BlockPos(laneX, CORRIDOR_Y + 2, EXIT_Z - 10);
            boss.setAltarAnchor(anchor);
            boss.moveTo(laneX + 0.5D, CORRIDOR_Y + 3.0D, EXIT_Z - 10.0D, 180.0F, 0.0F);
            realm.addFreshEntity(boss);
        }

        UnseenEntity hunter = ModEntities.UNSEEN.get().create(realm);
        if (hunter != null) {
            hunter.moveTo(laneX + 0.5D, CORRIDOR_Y + 1.0D, 18.5D, 180.0F, 0.0F);
            hunter.setMode(UnseenEntity.MODE_AGGRESSIVE_DAY15);
            hunter.setTargetPlayer(player);
            realm.addFreshEntity(hunter);
        }

        com.theunseen.entity.WatcherEntity watcher = ModEntities.WATCHER.get().create(realm);
        if (watcher != null) {
            watcher.moveTo(laneX + 2.5D, CORRIDOR_Y + 1.0D, 31.5D, 180.0F, 0.0F);
            watcher.setState(com.theunseen.entity.WatcherEntity.STATE_WINDOW_PEEK);
            realm.addFreshEntity(watcher);
        }
    }

    private static void cleanupLaneEntities(ServerWorld realm, int laneX) {
        AxisAlignedBB laneBox = new AxisAlignedBB(laneX - 36, 40, -24, laneX + 36, 150, EXIT_Z + 32);
        List<Entity> list = realm.getEntitiesOfClass(Entity.class, laneBox,
                e -> e instanceof HorrorGodEntity || e instanceof UnseenEntity || e instanceof FrenziedEntity
                        || e instanceof com.theunseen.entity.CrawlerEntity
                        || e instanceof com.theunseen.entity.WatcherEntity
                        || e instanceof com.theunseen.entity.MimicEntity);
        for (Entity e : list) {
            e.remove();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDamagePreTotem(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.isCreative() || player.isSpectator()
                || player.getLevel() == null || player.getLevel().getServer() == null
                || player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        float incoming = event.getAmount();
        float effectiveHp = player.getHealth() + Math.max(0.0F, player.getAbsorptionAmount());
        if (!Float.isFinite(incoming) || (effectiveHp - incoming) > 0.0F) {
            return;
        }

        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);

        if (isInNightmareRealm(player)) {
            DamageSource src = event.getSource();
            if (!data.isParkourActive() && (src == DamageSource.OUT_OF_WORLD || src == DamageSource.FALL)) {
                event.setAmount(0.0F);
                event.setCanceled(true);
                player.setHealth(Math.max(6.0F, player.getHealth()));
                player.fallDistance = 0.0F;
                player.clearFire();
                int laneX = getLaneOriginX(player.getUUID());
                safeTeleport(player, player.getLevel(), laneX + 0.5D, CORRIDOR_Y + 1.1D, 0.5D, 0.0F, 0.0F);
            }
            return;
        }

        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        int nightmareStart = ModConfig.getNightmareDayInterval();
        if (data.isCurseCleared() || data.isParkourActive()
                || effectiveDay < nightmareStart || effectiveDay >= ModConfig.getFinalParkourDay()) {
            return;
        }

        Entity killer = event.getSource().getEntity();
        boolean horrorHit = killer instanceof UnseenEntity
                || killer instanceof FrenziedEntity
                || killer instanceof HorrorGodEntity
                || ISeeYouTracker.isActiveFor(player.getUUID());
        if (!horrorHit || CAPTURING_PLAYERS.contains(player.getUUID())) {
            return;
        }

        ServerWorld realm = player.getLevel().getServer().getLevel(NIGHTMARE_REALM);
        if (realm == null) {
            return;
        }

        event.setAmount(0.0F);
        event.setCanceled(true);
        ServerPlayerEntity moved = capturePlayerIntoNightmareInternal(player, true);
        if (moved == null) {
            event.setCanceled(false);
            event.setAmount(incoming);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.isCreative() || player.isSpectator() || isInNightmareRealm(player)
                || player.getLevel() == null || player.getLevel().getServer() == null
                || player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }

        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        int nightmareStart = ModConfig.getNightmareDayInterval();
        if (data.isCurseCleared() || data.isParkourActive()
                || effectiveDay < nightmareStart || effectiveDay >= ModConfig.getFinalParkourDay()) {
            return;
        }

        Entity killer = event.getSource().getEntity();
        boolean horrorDeath = killer instanceof UnseenEntity
                || killer instanceof FrenziedEntity
                || killer instanceof HorrorGodEntity
                || ISeeYouTracker.isActiveFor(player.getUUID());
        if (!horrorDeath || CAPTURING_PLAYERS.contains(player.getUUID())) {
            return;
        }

        ServerWorld realm = player.getLevel().getServer().getLevel(NIGHTMARE_REALM);
        if (realm == null) {
            return;
        }

        event.setCanceled(true);
        ServerPlayerEntity moved = capturePlayerIntoNightmareInternal(player, true);
        if (moved == null) {
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeathInNightmare(LivingDeathEvent event) {
        if (!event.isCanceled()
                && event.getEntityLiving() instanceof ServerPlayerEntity
                && isInNightmareRealm(event.getEntityLiving())) {
            DIED_IN_NIGHTMARE.add(event.getEntityLiving().getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (DIED_IN_NIGHTMARE.remove(player.getUUID())
                && player.getLevel() != null && player.getLevel().getServer() != null) {
            cleanupPlayerSession(player.getLevel().getServer(), player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        if (NIGHTMARE_REALM.equals(event.getFrom()) && !NIGHTMARE_REALM.equals(event.getTo())) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            if (player.getLevel() != null && player.getLevel().getServer() != null) {
                cleanupPlayerSession(player.getLevel().getServer(), player);
            }
        }
    }

    @SubscribeEvent
    public static void onNightmareCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        if (!NIGHTMARE_REALM.equals(world.dimension())) {
            return;
        }
        if (!HorrorEventHandler.isHorrorEntity(event.getEntityLiving())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerWorld realm = server.getLevel(NIGHTMARE_REALM);
        if (realm == null) {
            return;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld != null && HorrorWorldData.get(overworld).isParkourActive()) {
            // Day 20 parkour inside Nightmare Realm is managed by HorrorParkourManager
            return;
        }

        List<ServerPlayerEntity> realmPlayers = new ArrayList<ServerPlayerEntity>(realm.players());
        for (ServerPlayerEntity player : realmPlayers) {
            if (!player.isAlive()) {
                continue;
            }
            if (FalseAwakeningManager.isInFalseAwakening(player.getUUID())) continue;
            if (player.getPersistentData().getBoolean("TheUnseenFalseRoom")) {
                if (server.getTickCount() % 20 == 0) releasePlayerFromNightmare(player);
                continue;
            }
            int laneX = getLaneOriginX(player.getUUID());
            BlockPos exitPos = new BlockPos(laneX, CORRIDOR_Y + 1, EXIT_Z);

            if (player.blockPosition().distSqr(exitPos) <= 9.0D) {
                releasePlayerFromNightmare(player);
                continue;
            }

            UUID pid = player.getUUID();
            double pz = player.getZ();

            // Chamber 2: Shifting corridor slams shut behind player
            if (pz >= 18.0D && SHIFT_DOOR_CLOSED.add(pid)) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int h = 1; h <= 4; h++) {
                        realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + h, 8), Blocks.OBSIDIAN.defaultBlockState(), 2);
                    }
                }
                realm.playSound(null, laneX + 0.5D, CORRIDOR_Y + 2.0D, 8.5D,
                        ModSounds.GOD_ROAR.get(), SoundCategory.BLOCKS, 1.8F, 0.55F);
            }

            // Chamber 4: False Exit Trap ambush
            if (pz >= 38.0D && pz <= 42.0D && FALSE_EXIT_TRIGGERED.add(pid)) {
                com.theunseen.entity.CrawlerEntity ambush = ModEntities.CRAWLER.get().create(realm);
                if (ambush != null) {
                    ambush.moveTo(laneX + 0.5D, CORRIDOR_Y + 1.0D, 42.5D, 180.0F, 0.0F);
                    ambush.setTarget(player);
                    realm.addFreshEntity(ambush);
                }
                realm.playSound(null, laneX + 0.5D, CORRIDOR_Y + 1.5D, 40.5D,
                        ModSounds.CRAWLER_AMBUSH.get(), SoundCategory.HOSTILE, 1.8F, 0.85F);
            }

            // Chamber 5: Midpoint Checkpoint Shrine
            if (pz >= MIDPOINT_Z - 1.5D && MIDPOINT_REACHED.add(pid)) {
                player.sendMessage(new TranslationTextComponent("message.theunseen.checkpoint")
                        .withStyle(TextFormatting.AQUA), Util.NIL_UUID);
                realm.playSound(null, laneX + 0.5D, CORRIDOR_Y + 1.0D, MIDPOINT_Z + 0.5D,
                        ModSounds.RITUAL_COMPLETE.get(), SoundCategory.PLAYERS, 1.1F, 1.2F);
            }

            // Chamber 6: Rune Resonance Puzzle (3 rune pads at (-2,60), (2,66), (0,72))
            int mask = RUNE_PUZZLE_MASK.getOrDefault(pid, 0);
            if (mask != 0x7) {
                int nextMask = mask;
                if ((mask & 1) == 0 && player.blockPosition().distSqr(new BlockPos(laneX - 2, CORRIDOR_Y + 1, 60)) <= 6.25D) {
                    nextMask |= 1;
                    realm.setBlock(new BlockPos(laneX - 2, CORRIDOR_Y + 1, 60), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                }
                if ((mask & 2) == 0 && player.blockPosition().distSqr(new BlockPos(laneX + 2, CORRIDOR_Y + 1, 66)) <= 6.25D) {
                    nextMask |= 2;
                    realm.setBlock(new BlockPos(laneX + 2, CORRIDOR_Y + 1, 66), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                }
                if ((mask & 4) == 0 && player.blockPosition().distSqr(new BlockPos(laneX, CORRIDOR_Y + 1, 72)) <= 6.25D) {
                    nextMask |= 4;
                    realm.setBlock(new BlockPos(laneX, CORRIDOR_Y + 1, 72), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                }
                if (nextMask != mask) {
                    RUNE_PUZZLE_MASK.put(pid, nextMask);
                    realm.playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                            ModSounds.EYE_ACTIVATE.get(), SoundCategory.BLOCKS, 1.4F, 1.15F);
                    if (nextMask == 0x7) {
                        for (int dx = -2; dx <= 2; dx++) {
                            for (int h = 1; h <= 3; h++) {
                                realm.setBlock(new BlockPos(laneX + dx, CORRIDOR_Y + h, GATE_Z), Blocks.AIR.defaultBlockState(), 2);
                            }
                        }
                        player.sendMessage(new TranslationTextComponent("message.theunseen.nightmare_gate_open")
                                .withStyle(TextFormatting.AQUA, TextFormatting.BOLD), Util.NIL_UUID);
                        realm.playSound(null, laneX + 0.5D, CORRIDOR_Y + 2.0D, GATE_Z + 0.5D,
                                ModSounds.RITUAL_COMPLETE.get(), SoundCategory.BLOCKS, 1.9F, 0.9F);
                    }
                }
            }

            if (!player.isCreative() && !player.isSpectator()) {
                if (player.hasEffect(Effects.NIGHT_VISION)) {
                    player.removeEffect(Effects.NIGHT_VISION);
                }
                if (player.isFallFlying()) {
                    player.stopFallFlying();
                }
            }

            if (player.getY() < VOID_FALL_Y) {
                double respawnZ = MIDPOINT_REACHED.contains(pid) ? (MIDPOINT_Z + 0.5D) : 0.5D;
                safeTeleport(player, realm, laneX + 0.5D, CORRIDOR_Y + 1.1D, respawnZ, 0.0F, 0.0F);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.cannot_escape")
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
                realm.playSound(
                        null,
                        laneX + 0.5D, CORRIDOR_Y + 1.0D, 0.5D,
                        ModSounds.SCREAMER.get(),
                        SoundCategory.HOSTILE,
                        2.0F,
                        0.72F
                );
                int realDay = (overworld != null)
                        ? HorrorEventHandler.getEffectiveProgressionDay(overworld)
                        : 1;
                ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                        realDay, false, 65.0F, false, true, false,
                        7, 10, 1, true, false, ""
                ), false);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity && !event.getPlayer().isCreative()
                && isInNightmareRealm(event.getPlayer())) {
            MinecraftServer server = event.getPlayer().getServer();
            if (server != null) {
                ServerWorld overworld = server.getLevel(World.OVERWORLD);
                if (overworld != null) {
                    HorrorWorldData data = HorrorWorldData.get(overworld);
                    if (data.isParkourActive() && data.isHeartPosition(event.getPos())) {
                        return;
                    }
                }
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayerEntity && !((ServerPlayerEntity) event.getEntity()).isCreative()
                && isInNightmareRealm(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static boolean isForbiddenNightmareItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == Items.ENDER_PEARL
                || item == Items.CHORUS_FRUIT
                || item == Items.FIREWORK_ROCKET
                || (item == Items.TRIDENT && EnchantmentHelper.getRiptide(stack) > 0);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!event.getWorld().isClientSide
                && event.getPlayer() instanceof ServerPlayerEntity
                && !event.getPlayer().isCreative()
                && isInNightmareRealm(event.getPlayer())
                && isForbiddenNightmareItem(event.getItemStack())) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    new TranslationTextComponent("message.theunseen.abyss_rejects").withStyle(TextFormatting.DARK_RED),
                    true
            );
        }
    }

    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity
                && !((ServerPlayerEntity) event.getEntityLiving()).isCreative()
                && isInNightmareRealm(event.getEntityLiving())
                && isForbiddenNightmareItem(event.getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative() && isInNightmareRealm(player) && isForbiddenNightmareItem(event.getItem())) {
                event.setCanceled(true);
                player.stopUsingItem();
            }
        }
    }

    @SubscribeEvent
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative() && isInNightmareRealm(player) && isForbiddenNightmareItem(event.getItem())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEnderPearl(EntityTeleportEvent.EnderPearl event) {
        if (event.getPlayer() != null && !event.getPlayer().isCreative() && isInNightmareRealm(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onChorusFruit(EntityTeleportEvent.ChorusFruit event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity
                && !((ServerPlayerEntity) event.getEntityLiving()).isCreative()
                && isInNightmareRealm(event.getEntityLiving())) {
            event.setCanceled(true);
        }
    }

    private static final class ExactPortalTeleporter implements ITeleporter {
        private final double x, y, z;
        private final float yaw, pitch;

        private ExactPortalTeleporter(double x, double y, double z, float yaw, float pitch) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        @Override
        public Entity placeEntity(
                Entity entity,
                ServerWorld currentWorld,
                ServerWorld destWorld,
                float yaw,
                Function<Boolean, Entity> repositionEntity
        ) {
            return repositionEntity.apply(false);
        }

        @Nullable
        @Override
        public PortalInfo getPortalInfo(
                Entity entity,
                ServerWorld destWorld,
                Function<ServerWorld, PortalInfo> defaultPortalInfo
        ) {
            return new PortalInfo(new Vector3d(this.x, this.y, this.z), Vector3d.ZERO, this.yaw, this.pitch);
        }

        @Override
        public boolean playTeleportSound(ServerPlayerEntity player, ServerWorld sourceWorld, ServerWorld destWorld) {
            return false;
        }
    }
}
