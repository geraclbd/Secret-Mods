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
 * Abandoned Hospital — stark ruined ward with white/gray concrete walls, bed frames,
 * broken glass partitions, brewing pharmacy station, redstone emergency lamp, and medical chest.
 */
public class AbandonedHospitalFeature extends Feature<NoFeatureConfig> {

    public AbandonedHospitalFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 5, 5, 2);
        if (center == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(
                world, center, 5, 5, 6,
                Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), rng
        );
        CursedStructureHelper.setBoxWalls(
                world, center, 5, 5, 4,
                Blocks.WHITE_TERRACOTTA.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), rng
        );
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                world.setBlock(center.offset(dx, 5, dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
            }
        }
        // Entrance & glass windows
        world.setBlock(center.offset(0, 1, -5), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, -5), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 2, -5), Blocks.GLASS_PANE.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 2, -5), Blocks.GLASS_PANE.defaultBlockState(), 2);
        // Ward beds & cobwebs
        world.setBlock(center.offset(-3, 1, 2), Blocks.IRON_BARS.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 1, 3), Blocks.WHITE_WOOL.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 1, 2), Blocks.IRON_BARS.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 1, 3), Blocks.RED_WOOL.defaultBlockState(), 2);
        world.setBlock(center.offset(-1, 1, 4), Blocks.BREWING_STAND.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 1, 4), Blocks.CAULDRON.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 4, 0), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
        world.setBlock(center.offset(-4, 3, -3), Blocks.COBWEB.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(2, 1, 4), "abandoned_hospital");
        CursedStructureHelper.recordMarker("abandoned_hospital", center);
        return true;
    }
}
