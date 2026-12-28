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
 * Abandoned NIGHTFALL command center with communication mast, war table, and tactical crates.
 */
public class AbandonedCommandCenterFeature extends Feature<NoFeatureConfig> {

    public AbandonedCommandCenterFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = CursedStructureHelper.findFlatClearing(world, origin, 5, 5, 3);
        if (c == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(world, c, 4, 4, 8,
                Blocks.GRAY_CONCRETE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), rng);
        CursedStructureHelper.setBoxWalls(world, c, 4, 4, 3,
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), rng);

        // Door & rooftop radio antenna
        world.setBlock(c.offset(0, 1, 4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 2, 4), Blocks.AIR.defaultBlockState(), 2);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                world.setBlock(c.offset(dx, 4, dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
            }
        }
        for (int y = 5; y <= 9; y++) {
            world.setBlock(c.offset(3, y, -3), Blocks.IRON_BARS.defaultBlockState(), 2);
        }
        world.setBlock(c.offset(3, 10, -3), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);

        world.setBlock(c.offset(0, 1, 0), Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), 2);
        world.setBlock(c.offset(-2, 1, -2), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(2, 1, -2), "nightfall_command_center");
        CursedStructureHelper.recordMarker("nightfall_command_center", c);
        return true;
    }
}
