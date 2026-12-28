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
 * Abandoned Radio Tower — small operator shack beside a 16-block lattice steel mast
 * crowned with a crimson warning beacon and redstone equipment chest.
 */
public class RadioTowerFeature extends Feature<NoFeatureConfig> {

    public RadioTowerFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 4, 4, 3);
        if (center == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(
                world, center, 4, 4, 18,
                Blocks.GRAVEL.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), rng
        );
        // Lattice mast rising 16 blocks at (+2, +2)
        for (int dy = 1; dy <= 16; dy++) {
            world.setBlock(center.offset(2, dy, 2), Blocks.IRON_BARS.defaultBlockState(), 2);
            if (dy <= 10 && dy % 3 == 0) {
                world.setBlock(center.offset(1, dy, 2), Blocks.IRON_BARS.defaultBlockState(), 2);
                world.setBlock(center.offset(2, dy, 1), Blocks.IRON_BARS.defaultBlockState(), 2);
                world.setBlock(center.offset(3, dy, 2), Blocks.IRON_BARS.defaultBlockState(), 2);
                world.setBlock(center.offset(2, dy, 3), Blocks.IRON_BARS.defaultBlockState(), 2);
            }
        }
        world.setBlock(center.offset(2, 17, 2), Blocks.REDSTONE_BLOCK.defaultBlockState(), 2);
        world.setBlock(center.offset(2, 18, 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
        // Operator shack at (-2, -1)
        BlockPos shack = center.offset(-2, 0, -1);
        CursedStructureHelper.setBoxWalls(world, shack, 2, 2, 3,
                Blocks.IRON_BLOCK.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), rng);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                world.setBlock(shack.offset(dx, 4, dz), Blocks.STONE_BRICK_SLAB.defaultBlockState(), 2);
            }
        }
        world.setBlock(shack.offset(0, 1, -2), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(shack.offset(0, 2, -2), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(shack.offset(-1, 1, 1), Blocks.NOTE_BLOCK.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, shack.offset(1, 1, 1), "radio_tower");
        CursedStructureHelper.recordMarker("radio_tower", center);
        return true;
    }
}
