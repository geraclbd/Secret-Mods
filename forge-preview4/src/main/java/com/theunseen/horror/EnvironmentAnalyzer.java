package com.theunseen.horror;

import com.theunseen.init.ModTags;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Полноценный геометрический анализатор окружения игрока в радиусе 10 блоков (серверный, без клиентских импортов):
 * - расчёт покрытия крыши (5x5 над головой) и высоты потолка;
 * - 8-лучевой скан стен для вычисления коэффициента замкнутости помещения (enclosureRatio 0..1);
 * - поиск ближайших оконных стёкол, дверей и кроватей в радиусе 10 блоков;
 * - вычисление глубины шахты и плотности окружающей породы;
 * - реальная освещённость (с учётом MainHand / Offhand факелов и фонарей);
 * - расчёт стелса при приседании на Shift (-40% к радиусу обнаружения монстрами).
 */
public final class EnvironmentAnalyzer {

    public static final int SCAN_RADIUS = 10;
    public static final double CROUCH_STEALTH_MULTIPLIER = 0.60D;

    public enum ZoneType {
        DEEP_MINE,
        ENCLOSED_HOUSE,
        NIGHT_FOREST,
        OPEN_PLAINS
    }

    public static final class ContextSnapshot {
        public final ZoneType zone;
        public final int ambientLight;
        public final int effectiveLight;
        public final boolean holdingLight;
        public final boolean isNight;
        public final boolean isAlone;
        public final boolean isCrouching;
        public final float stealthMultiplier;

        public final float roofCoverage;
        public final int ceilingHeight;
        public final float enclosureRatio;
        public final float nearestWallDist;
        public final int windowCount;
        public final int doorCount;
        public final boolean hasBedNearby;
        public final int mineDepth;
        public final float stoneDensityRatio;

        @Nullable
        public final BlockPos nearestWindowPos;
        @Nullable
        public final BlockPos nearestDoorPos;
        @Nullable
        public final BlockPos nearestBedPos;

        public ContextSnapshot(ZoneType zone, int ambientLight, int effectiveLight, boolean holdingLight,
                               boolean isNight, boolean isAlone, boolean isCrouching,
                               float roofCoverage, int ceilingHeight, float enclosureRatio, float nearestWallDist,
                               int windowCount, int doorCount, boolean hasBedNearby,
                               int mineDepth, float stoneDensityRatio,
                               @Nullable BlockPos nearestWindowPos,
                               @Nullable BlockPos nearestDoorPos,
                               @Nullable BlockPos nearestBedPos) {
            this.zone = zone;
            this.ambientLight = ambientLight;
            this.effectiveLight = effectiveLight;
            this.holdingLight = holdingLight;
            this.isNight = isNight;
            this.isAlone = isAlone;
            this.isCrouching = isCrouching;
            this.stealthMultiplier = isCrouching ? (float) CROUCH_STEALTH_MULTIPLIER : 1.0F;
            this.roofCoverage = MathHelper.clamp(roofCoverage, 0.0F, 1.0F);
            this.ceilingHeight = ceilingHeight;
            this.enclosureRatio = MathHelper.clamp(enclosureRatio, 0.0F, 1.0F);
            this.nearestWallDist = nearestWallDist;
            this.windowCount = windowCount;
            this.doorCount = doorCount;
            this.hasBedNearby = hasBedNearby;
            this.mineDepth = Math.max(0, mineDepth);
            this.stoneDensityRatio = MathHelper.clamp(stoneDensityRatio, 0.0F, 1.0F);
            this.nearestWindowPos = (nearestWindowPos != null) ? nearestWindowPos.immutable() : null;
            this.nearestDoorPos = (nearestDoorPos != null) ? nearestDoorPos.immutable() : null;
            this.nearestBedPos = (nearestBedPos != null) ? nearestBedPos.immutable() : null;
        }

        public boolean isClosedCabin() {
            return this.roofCoverage >= 0.48F && this.enclosureRatio >= 0.50F;
        }
    }

    private static final int[][] RAY_DIRS_8 = new int[][]{
            { 1,  0}, {-1,  0}, { 0,  1}, { 0, -1},
            { 1,  1}, { 1, -1}, {-1,  1}, {-1, -1}
    };

    private static final int CACHE_TTL_TICKS = 15;

    private static final class CachedSnapshot {
        final RegistryKey<World> dimension;
        final long gameTime;
        final int bx, by, bz;
        final ContextSnapshot snapshot;

        CachedSnapshot(RegistryKey<World> dimension, long gameTime, int bx, int by, int bz, ContextSnapshot snapshot) {
            this.dimension = dimension;
            this.gameTime = gameTime;
            this.bx = bx;
            this.by = by;
            this.bz = bz;
            this.snapshot = snapshot;
        }
    }

    private static final Map<UUID, CachedSnapshot> CACHE = new ConcurrentHashMap<UUID, CachedSnapshot>();

    private EnvironmentAnalyzer() {
    }

    public static void clearPlayer(@Nullable UUID playerId) {
        if (playerId != null) {
            CACHE.remove(playerId);
        }
    }

    public static void clearAll() {
        CACHE.clear();
    }

    /**
     * Снижает радиус обнаружения монстрами на 40%, когда игрок крадётся на Shift.
     */
    public static double getStealthDetectionMultiplier(@Nullable PlayerEntity player) {
        if (player == null) {
            return 1.0D;
        }
        return (player.isShiftKeyDown() || player.isCrouching()) ? CROUCH_STEALTH_MULTIPLIER : 1.0D;
    }

    public static ContextSnapshot analyze(ServerPlayerEntity player) {
        if (player == null || player.getLevel() == null) {
            return analyzeFresh(player);
        }
        ServerWorld world = player.getLevel();
        BlockPos pos = player.blockPosition();
        long now = world.getGameTime();
        UUID playerId = player.getUUID();
        CachedSnapshot cached = CACHE.get(playerId);
        if (cached != null
                && cached.dimension.equals(world.dimension())
                && now >= cached.gameTime
                && (now - cached.gameTime) <= CACHE_TTL_TICKS
                && (Math.abs(pos.getX() - cached.bx) + Math.abs(pos.getY() - cached.by) + Math.abs(pos.getZ() - cached.bz)) < 2) {
            return cached.snapshot;
        }
        ContextSnapshot fresh = analyzeFresh(player);
        CACHE.put(playerId, new CachedSnapshot(world.dimension(), now, pos.getX(), pos.getY(), pos.getZ(), fresh));
        return fresh;
    }

    public static ContextSnapshot analyzeFresh(ServerPlayerEntity player) {
        if (player == null || player.getLevel() == null) {
            return new ContextSnapshot(
                    ZoneType.OPEN_PLAINS, 15, 15, false, false, true, false,
                    0.0F, -1, 0.0F, SCAN_RADIUS, 0, 0, false, 0, 0.0F,
                    null, null, null
            );
        }

        ServerWorld world = player.getLevel();
        BlockPos pos = player.blockPosition();
        boolean holdingLight = HorrorEventHandler.isHoldingLightSource(player);
        int ambientLight = world.isLoaded(pos) ? world.getMaxLocalRawBrightness(pos) : 15;
        int effectiveLight = HorrorEventHandler.getEffectiveLightLevel(world, player);
        boolean isNight = world.isNight() || !world.dimensionType().hasSkyLight();
        boolean isAlone = isPlayerAlone(world, player, 32.0D);
        boolean isCrouching = player.isShiftKeyDown() || player.isCrouching();

        if (!world.isLoaded(pos)) {
            return new ContextSnapshot(
                    ZoneType.OPEN_PLAINS, ambientLight, effectiveLight, holdingLight, isNight, isAlone, isCrouching,
                    0.0F, -1, 0.0F, SCAN_RADIUS, 0, 0, false, 0, 0.0F,
                    null, null, null
            );
        }

        BlockPos.Mutable cursor = new BlockPos.Mutable();

        // 1. Сканирование крыши (5x5 над игроком, шаг 2 блока, высота 2..8)
        int roofHits = 0;
        int roofSamples = 0;
        int minCeiling = -1;
        for (int dx = -4; dx <= 4; dx += 2) {
            for (int dz = -4; dz <= 4; dz += 2) {
                roofSamples++;
                for (int dy = 2; dy <= 8; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!world.isLoaded(cursor)) {
                        break;
                    }
                    if (world.getBlockState(cursor).getMaterial().isSolid()) {
                        roofHits++;
                        if (dx == 0 && dz == 0 && minCeiling < 0) {
                            minCeiling = dy;
                        }
                        break;
                    }
                }
            }
        }
        float roofCoverage = (roofSamples > 0) ? ((float) roofHits / (float) roofSamples) : 0.0F;

        // 2. 8-лучевой скан стен в радиусе 10 блоков на уровне глаз
        int wallHits = 0;
        float nearestWall = SCAN_RADIUS + 1.0F;
        int eyeX = pos.getX();
        int eyeY = pos.getY() + 1;
        int eyeZ = pos.getZ();
        for (int[] dir : RAY_DIRS_8) {
            for (int dist = 1; dist <= SCAN_RADIUS; dist++) {
                cursor.set(eyeX + dir[0] * dist, eyeY, eyeZ + dir[1] * dist);
                if (!world.isLoaded(cursor)) {
                    break;
                }
                BlockState st = world.getBlockState(cursor);
                if (st.getMaterial().isSolid() || isGlassBlock(st) || st.getBlock() instanceof DoorBlock) {
                    wallHits++;
                    float actualDist = (float) Math.hypot(dir[0] * dist, dir[1] * dist);
                    if (actualDist < nearestWall) {
                        nearestWall = actualDist;
                    }
                    break;
                }
            }
        }
        float enclosureRatio = (float) wallHits / (float) RAY_DIRS_8.length;

        // 3. Сканирование окон, дверей, кроватей и плотности породы в радиусе 10 блоков
        int windowCount = 0;
        int doorCount = 0;
        int stoneSamples = 0;
        int solidSamples = 0;
        BlockPos nearestWindow = null;
        BlockPos nearestDoor = null;
        BlockPos nearestBed = null;
        double bestWinSq = Double.MAX_VALUE;
        double bestDoorSq = Double.MAX_VALUE;
        double bestBedSq = Double.MAX_VALUE;

        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dy = -2; dy <= 4; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                    int hDistSq = dx * dx + dz * dz;
                    if (hDistSq > SCAN_RADIUS * SCAN_RADIUS) {
                        continue;
                    }
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!world.isLoaded(cursor)) {
                        continue;
                    }
                    BlockState st = world.getBlockState(cursor);
                    if (st.isAir(world, cursor)) {
                        continue;
                    }
                    if (((dx + dz + dy) & 1) == 0 && Math.abs(dy) <= 2) {
                        solidSamples++;
                        if (st.getMaterial() == Material.STONE) {
                            stoneSamples++;
                        }
                    }

                    Block block = st.getBlock();
                    if (isGlassBlock(st)) {
                        windowCount++;
                        if (hDistSq < bestWinSq) {
                            bestWinSq = hDistSq;
                            nearestWindow = cursor.immutable();
                        }
                    } else if (st.is(ModTags.STALKER_INTERACTABLE_DOORS) || block instanceof DoorBlock) {
                        doorCount++;
                        if (hDistSq < bestDoorSq) {
                            bestDoorSq = hDistSq;
                            nearestDoor = cursor.immutable();
                        }
                    } else if (block instanceof BedBlock) {
                        if (hDistSq < bestBedSq) {
                            bestBedSq = hDistSq;
                            nearestBed = cursor.immutable();
                        }
                    }
                }
            }
        }

        int mineDepth = Math.max(0, 62 - pos.getY());
        float stoneDensity = (solidSamples > 0) ? ((float) stoneSamples / (float) solidSamples) : 0.0F;
        boolean seesSky = world.canSeeSky(pos);

        ZoneType zone;
        if (!seesSky && pos.getY() < 35 && stoneDensity >= 0.30F) {
            zone = ZoneType.DEEP_MINE;
        } else if (!seesSky && pos.getY() < 35) {
            zone = ZoneType.DEEP_MINE;
        } else if (!seesSky && ((roofCoverage >= 0.44F && enclosureRatio >= 0.50F)
                || (enclosureRatio >= 0.38F && (nearestBed != null || doorCount > 0 || windowCount >= 2)))) {
            zone = ZoneType.ENCLOSED_HOUSE;
        } else if (isNight && isForestEnvironment(world, pos)) {
            zone = ZoneType.NIGHT_FOREST;
        } else {
            zone = ZoneType.OPEN_PLAINS;
        }

        ContextSnapshot snapshot = new ContextSnapshot(
                zone, ambientLight, effectiveLight, holdingLight, isNight, isAlone, isCrouching,
                roofCoverage, minCeiling, enclosureRatio,
                (nearestWall <= SCAN_RADIUS) ? nearestWall : -1.0F,
                windowCount, doorCount, nearestBed != null,
                mineDepth, stoneDensity,
                nearestWindow, nearestDoor, nearestBed
        );
        CACHE.put(player.getUUID(), new CachedSnapshot(world.dimension(), world.getGameTime(), pos.getX(), pos.getY(), pos.getZ(), snapshot));
        return snapshot;
    }

    public static boolean isGlassBlock(BlockState state) {
        ResourceLocation id = state.getBlock().getRegistryName();
        return id != null && id.getPath().contains("glass");
    }

    private static boolean isPlayerAlone(ServerWorld world, ServerPlayerEntity target, double radius) {
        double rSq = radius * radius;
        for (ServerPlayerEntity other : world.players()) {
            if (other == target || !other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (other.distanceToSqr(target) <= rSq) {
                return false;
            }
        }
        return true;
    }

    private static boolean isForestEnvironment(ServerWorld world, BlockPos center) {
        Biome biome = world.getBiome(center);
        Biome.Category cat = biome.getBiomeCategory();
        if (cat == Biome.Category.FOREST
                || cat == Biome.Category.TAIGA
                || cat == Biome.Category.JUNGLE
                || cat == Biome.Category.SWAMP) {
            return true;
        }
        int treeBlocks = 0;
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dx = -6; dx <= 6; dx += 3) {
            for (int dy = 0; dy <= 5; dy += 2) {
                for (int dz = -6; dz <= 6; dz += 3) {
                    p.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!world.isLoaded(p)) {
                        continue;
                    }
                    BlockState state = world.getBlockState(p);
                    if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) {
                        treeBlocks++;
                        if (treeBlocks >= 3) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
