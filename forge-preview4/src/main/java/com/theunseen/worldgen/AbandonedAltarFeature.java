package com.theunseen.worldgen;

import com.mojang.serialization.Codec;
import com.theunseen.TheUnseenMod;
import com.theunseen.block.WardTotemBlock;
import com.theunseen.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

public class AbandonedAltarFeature extends Feature<NoFeatureConfig> {

    private static final ResourceLocation ALTAR_CHEST_LOOT =
            new ResourceLocation(TheUnseenMod.MOD_ID, "chests/abandoned_altar");

    public AbandonedAltarFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(
            ISeedReader world,
            ChunkGenerator generator,
            Random random,
            BlockPos origin,
            NoFeatureConfig config
    ) {
        if (origin == null) {
            return false;
        }

        // Resolve real ground below forest/taiga canopy using MOTION_BLOCKING_NO_LEAVES
        int baseY = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin.getX(), origin.getZ()) - 1;
        if (baseY < 62 || baseY > 210) {
            return false;
        }

        // Validate 5x5 natural surface clearing
        int minY = baseY;
        int maxY = baseY;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos ground = findSurfaceBlock(world, origin.getX() + dx, baseY, origin.getZ() + dz);
                if (ground == null) {
                    return false;
                }
                int gy = ground.getY();
                minY = Math.min(minY, gy);
                maxY = Math.max(maxY, gy);
                if (maxY - minY > 2) {
                    return false;
                }
            }
        }

        BlockPos center = new BlockPos(origin.getX(), minY, origin.getZ());

        // 5x5 weathered ritual foundation + clearing airspace above
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos floorPos = center.offset(dx, 0, dz);
                boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;

                BlockState floorState;
                if (dx == 0 && dz == 0) {
                    floorState = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
                } else if (corner) {
                    floorState = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                } else if (edge) {
                    floorState = (random.nextInt(3) == 0)
                            ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                            : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                } else {
                    floorState = (random.nextInt(4) == 0)
                            ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                            : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                }
                world.setBlock(floorPos, floorState, 2);

                // Solidify directly underneath to prevent floating edges
                BlockPos under = floorPos.below();
                if (world.getBlockState(under).getMaterial().isReplaceable()) {
                    world.setBlock(under, Blocks.COBBLESTONE.defaultBlockState(), 2);
                }

                // Clear 4 blocks of air above the ritual platform
                for (int dy = 1; dy <= 4; dy++) {
                    world.setBlock(floorPos.above(dy), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // 4 ruined corner pillars with soul lanterns / redstone torches
        int[][] corners = new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
        for (int i = 0; i < corners.length; i++) {
            BlockPos base = center.offset(corners[i][0], 1, corners[i][1]);
            int pillarHeight = 1 + random.nextInt(3);
            for (int h = 0; h < pillarHeight; h++) {
                BlockState pState = (h == 1 && random.nextBoolean())
                        ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                        : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                world.setBlock(base.above(h), pState, 2);
            }
            if (i % 2 == 0) {
                world.setBlock(base.above(pillarHeight), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
            } else if (random.nextBoolean()) {
                world.setBlock(base.above(pillarHeight), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
            }
        }

        // Central Unseen Altar
        world.setBlock(center.above(), ModBlocks.UNSEEN_ALTAR.get().defaultBlockState(), 2);

        // Weathered Ward Totem (integrity 1 or 2)
        BlockPos totemPos = center.offset(-1, 1, -1);
        int integrity = 1 + random.nextInt(2);
        world.setBlock(
                totemPos,
                ModBlocks.WARD_TOTEM.get().defaultBlockState().setValue(WardTotemBlock.INTEGRITY, integrity),
                2
        );

        // Loot chest with lore notes and ritual reagents
        BlockPos chestPos = center.offset(1, 1, 1);
        world.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        LockableLootTileEntity.setLootTable(world, random, chestPos, ALTAR_CHEST_LOOT);

        return true;
    }

    private static BlockPos findSurfaceBlock(ISeedReader world, int x, int approxY, int z) {
        int colY = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        if (Math.abs(colY - approxY) > 3) {
            return null;
        }
        for (int dy = 1; dy >= -4; dy--) {
            BlockPos pos = new BlockPos(x, colY + dy, z);
            BlockState state = world.getBlockState(pos);
            Material mat = state.getMaterial();
            if (mat == Material.WATER || mat == Material.LAVA) {
                return null;
            }
            if (mat == Material.LEAVES || mat == Material.WOOD || state.is(BlockTags.LOGS)
                    || mat == Material.PLANT || mat == Material.REPLACEABLE_PLANT) {
                continue;
            }
            BlockState above = world.getBlockState(pos.above());
            Material aboveMat = above.getMaterial();
            boolean aboveClear = aboveMat.isReplaceable() || aboveMat == Material.LEAVES
                    || aboveMat == Material.PLANT || aboveMat == Material.REPLACEABLE_PLANT;
            if (mat.isSolid() && aboveClear) {
                return pos;
            }
        }
        return null;
    }
}
