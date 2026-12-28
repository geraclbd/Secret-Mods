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
 * Deepest endgame NIGHTFALL research bunker protecting prototype MK-IV & Voidbreaker caches.
 */
public class FinalResearchBunkerFeature extends Feature<NoFeatureConfig> {

    public FinalResearchBunkerFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = new BlockPos(origin.getX(), 10 + rng.nextInt(8), origin.getZ());
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    if (dy == 0 || dy == 5 || Math.abs(dx) == 6 || Math.abs(dz) == 6) {
                        world.setBlock(p, (Math.abs(dx) == 6 && Math.abs(dz) == 6
                                ? Blocks.OBSIDIAN : Blocks.POLISHED_BASALT).defaultBlockState(), 2);
                    } else {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        world.setBlock(c.offset(0, 1, 0), ModBlocks.PROTECTIVE_BEACON.get().defaultBlockState(), 2);
        world.setBlock(c.offset(-4, 1, 0), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        world.setBlock(c.offset(0, 4, 0), Blocks.BEACON.defaultBlockState(), 2);
        world.setBlock(c.offset(4, 1, -4), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        world.setBlock(c.offset(-4, 1, -4), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(4, 1, 0), "nightfall_final_bunker");
        CursedStructureHelper.placeLootChest(world, rng, c.offset(4, 1, 3), "nightfall_final_bunker");
        CursedStructureHelper.recordMarker("nightfall_final_bunker", c);
        return true;
    }
}
