package com.theunseen.worldgen;

import com.theunseen.TheUnseenMod;
import com.theunseen.horror.StructureEventDirector;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.Heightmap;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Shared safe terrain, foundation, loot chest, and marker helpers for all 8 v1.1.0 cursed structures.
 * Runs exclusively during new chunk generation (Feature.place), never modifying existing player builds.
 */
public final class CursedStructureHelper {

    private CursedStructureHelper() {
    }

    @Nullable
    public static BlockPos findFlatClearing(ISeedReader world, BlockPos origin, int halfX, int halfZ, int maxSlope) {
        int baseY = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin.getX(), origin.getZ()) - 1;
        if (baseY < 62 || baseY > 190) {
            return null;
        }
        int minY = baseY;
        int maxY = baseY;
        for (int dx = -halfX; dx <= halfX; dx += Math.max(1, halfX)) {
            for (int dz = -halfZ; dz <= halfZ; dz += Math.max(1, halfZ)) {
                int gy = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin.getX() + dx, origin.getZ() + dz) - 1;
                BlockPos sample = new BlockPos(origin.getX() + dx, gy, origin.getZ() + dz);
                Material mat = world.getBlockState(sample).getMaterial();
                if (mat == Material.WATER || mat == Material.LAVA || mat == Material.ICE || !mat.isSolid()) {
                    return null;
                }
                if (world.getBlockState(sample).is(BlockTags.LOGS) || mat == Material.LEAVES) {
                    return null;
                }
                minY = Math.min(minY, gy);
                maxY = Math.max(maxY, gy);
                if (maxY - minY > maxSlope) {
                    return null;
                }
            }
        }
        return new BlockPos(origin.getX(), minY, origin.getZ());
    }

    public static void fillFoundationAndClear(ISeedReader world, BlockPos center, int halfX, int halfZ,
                                              int clearHeight, BlockState floorA, BlockState floorB, Random rng) {
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                m.set(center.getX() + dx, center.getY(), center.getZ() + dz);
                world.setBlock(m, rng.nextInt(4) == 0 ? floorB : floorA, 2);
                for (int down = 1; down <= 3; down++) {
                    m.set(center.getX() + dx, center.getY() - down, center.getZ() + dz);
                    if (world.getBlockState(m).getMaterial().isReplaceable() || !world.getBlockState(m).getMaterial().isSolid()) {
                        world.setBlock(m, Blocks.COBBLESTONE.defaultBlockState(), 2);
                    }
                }
                for (int dy = 1; dy <= clearHeight; dy++) {
                    m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    world.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    public static void placeLootChest(ISeedReader world, Random rng, BlockPos pos, String lootTableName) {
        world.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
        LockableLootTileEntity.setLootTable(world, rng, pos, new ResourceLocation(TheUnseenMod.MOD_ID, "chests/" + lootTableName));
    }

    public static void recordMarker(String structureId, BlockPos center) {
        StructureEventDirector.recordGeneratedMarker(structureId, center);
    }

    public static void setBoxWalls(ISeedReader world, BlockPos center, int hx, int hz, int height,
                                   BlockState wallA, BlockState wallB, Random rng) {
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = -hx; dx <= hx; dx++) {
                for (int dz = -hz; dz <= hz; dz++) {
                    if (Math.abs(dx) == hx || Math.abs(dz) == hz) {
                        world.setBlock(center.offset(dx, dy, dz), rng.nextInt(5) == 0 ? wallB : wallA, 2);
                    }
                }
            }
        }
    }
}
