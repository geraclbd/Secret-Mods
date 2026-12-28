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
 * Secret underground NIGHTFALL containment laboratory holding experimental anti-paranormal schematics.
 */
public class SecretNightfallLabFeature extends Feature<NoFeatureConfig> {

    public SecretNightfallLabFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = new BlockPos(origin.getX(), 16 + rng.nextInt(14), origin.getZ());
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    if (dy == 0 || dy == 5 || Math.abs(dx) == 5 || Math.abs(dz) == 5) {
                        world.setBlock(p, (Math.abs(dx) == 5 || Math.abs(dz) == 5
                                ? Blocks.GRAY_CONCRETE : Blocks.POLISHED_BASALT).defaultBlockState(), 2);
                    } else {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        world.setBlock(c.offset(0, 1, 0), ModBlocks.PROTECTIVE_BEACON.get().defaultBlockState(), 2);
        world.setBlock(c.offset(-3, 1, 0), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        world.setBlock(c.offset(0, 4, 0), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(3, 1, -3), "nightfall_secret_lab");
        CursedStructureHelper.recordMarker("nightfall_secret_lab", c);
        return true;
    }
}
