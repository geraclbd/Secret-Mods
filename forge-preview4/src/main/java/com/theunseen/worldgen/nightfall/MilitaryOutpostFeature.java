package com.theunseen.worldgen.nightfall;

import com.mojang.serialization.Codec;
import com.theunseen.init.ModBlocks;
import com.theunseen.worldgen.CursedStructureHelper;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * Abandoned Project NIGHTFALL military outpost with sandbagged perimeter, workbench & supply chest.
 */
public class MilitaryOutpostFeature extends Feature<NoFeatureConfig> {

    public MilitaryOutpostFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = CursedStructureHelper.findFlatClearing(world, origin, 5, 5, 3);
        if (c == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(world, c, 4, 4, 5,
                Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), rng);
        CursedStructureHelper.setBoxWalls(world, c, 4, 4, 2,
                Blocks.STONE_BRICKS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), rng);

        // Open doorway on south side
        world.setBlock(c.offset(0, 1, 4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 2, 4), Blocks.AIR.defaultBlockState(), 2);
        // Corner watch posts & lanterns
        for (int dx : new int[]{-4, 4}) {
            for (int dz : new int[]{-4, 4}) {
                world.setBlock(c.offset(dx, 3, dz), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                world.setBlock(c.offset(dx, 4, dz), Blocks.LANTERN.defaultBlockState(), 2);
            }
        }
        world.setBlock(c.offset(-2, 1, -2), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        world.setBlock(c.offset(0, 1, 0), ModBlocks.PROTECTIVE_BEACON.get().defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(2, 1, -2), "nightfall_outpost");
        CursedStructureHelper.recordMarker("nightfall_outpost", c);
        return true;
    }
}
