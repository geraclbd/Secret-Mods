package com.theunseen.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * Dead Village — abandoned cluster of 3 decaying timber huts around a dried cobblestone well
 * laced with cobwebs, extinguished lanterns, and a scavenger chest.
 */
public class DeadVillageFeature extends Feature<NoFeatureConfig> {

    public DeadVillageFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 7, 7, 3);
        if (center == null) {
            return false;
        }
        // Central dried well
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean rim = (dx != 0 || dz != 0);
                world.setBlock(center.offset(dx, 0, dz), rim ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState(), 2);
                world.setBlock(center.offset(dx, 1, dz), rim ? Blocks.COBBLESTONE_WALL.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    world.setBlock(center.offset(dx, 2, dz), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                }
                world.setBlock(center.offset(dx, 3, dz), Blocks.SPRUCE_SLAB.defaultBlockState(), 2);
            }
        }
        world.setBlock(center.offset(0, 2, 0), Blocks.CHAIN.defaultBlockState(), 2);
        // 3 ruined huts positioned around the well
        int[][] huts = {{-5, -4}, {5, -3}, {0, 5}};
        for (int i = 0; i < huts.length; i++) {
            BlockPos hc = center.offset(huts[i][0], 0, huts[i][1]);
            CursedStructureHelper.fillFoundationAndClear(world, hc, 2, 2, 4,
                    Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), rng);
            CursedStructureHelper.setBoxWalls(world, hc, 2, 2, 3,
                    Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.AIR.defaultBlockState(), rng);
            world.setBlock(hc.offset(0, 1, -2), Blocks.AIR.defaultBlockState(), 2);
            world.setBlock(hc.offset(0, 2, -2), Blocks.AIR.defaultBlockState(), 2);
            world.setBlock(hc.offset(1, 1, 1), Blocks.COBWEB.defaultBlockState(), 2);
            if (i == 0) {
                CursedStructureHelper.placeLootChest(world, rng, hc.offset(-1, 1, 1), "dead_village");
            }
        }
        CursedStructureHelper.recordMarker("dead_village", center);
        return true;
    }
}
