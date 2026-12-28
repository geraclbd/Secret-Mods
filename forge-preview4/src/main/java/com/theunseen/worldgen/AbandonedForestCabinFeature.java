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
 * Abandoned Forest Cabin — claustrophobic spruce hunter cabin with boarded windows,
 * extinguished hearth, crafting corner, trapdoor hint, cobwebs, and survivor stash chest.
 */
public class AbandonedForestCabinFeature extends Feature<NoFeatureConfig> {

    public AbandonedForestCabinFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 4, 4, 2);
        if (center == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(
                world, center, 4, 4, 6,
                Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), rng
        );
        CursedStructureHelper.setBoxWalls(
                world, center, 3, 3, 3,
                Blocks.SPRUCE_LOG.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), rng
        );
        // Pitched spruce roof
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int y = 4 + Math.max(0, 3 - Math.abs(dx));
                world.setBlock(center.offset(dx, y, dz), Blocks.SPRUCE_SLAB.defaultBlockState(), 2);
            }
        }
        // Entrance & boarded windows
        world.setBlock(center.offset(0, 1, -3), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, -3), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 2, 0), Blocks.OAK_FENCE.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 2, 0), Blocks.OAK_FENCE.defaultBlockState(), 2);
        // Interior hearth, bookshelf, crafting table, cobweb, and stash chest
        world.setBlock(center.offset(0, 1, 3), Blocks.COBBLESTONE.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, 3), Blocks.SOUL_CAMPFIRE.defaultBlockState(), 2);
        world.setBlock(center.offset(-2, 1, 1), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        world.setBlock(center.offset(-2, 1, 2), Blocks.BOOKSHELF.defaultBlockState(), 2);
        world.setBlock(center.offset(2, 3, 2), Blocks.COBWEB.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(2, 1, 2), "abandoned_forest_cabin");
        CursedStructureHelper.recordMarker("abandoned_forest_cabin", center);
        return true;
    }
}
