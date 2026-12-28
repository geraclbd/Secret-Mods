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
 * Surface NIGHTFALL research complex with glass observation bay and tactical containment gear.
 */
public class NightfallResearchComplexFeature extends Feature<NoFeatureConfig> {

    public NightfallResearchComplexFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = CursedStructureHelper.findFlatClearing(world, origin, 6, 5, 3);
        if (c == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(world, c, 5, 4, 6,
                Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.QUARTZ_BLOCK.defaultBlockState(), rng);
        CursedStructureHelper.setBoxWalls(world, c, 5, 4, 4,
                Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState(), rng);

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                world.setBlock(c.offset(dx, 5, dz), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 2);
            }
        }
        // Glass observation strip & doorway
        for (int dx = -2; dx <= 2; dx++) {
            world.setBlock(c.offset(dx, 2, 4), Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState(), 2);
        }
        world.setBlock(c.offset(0, 1, 4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 2, 4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 4, 0), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        world.setBlock(c.offset(-3, 1, -2), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(3, 1, -2), "nightfall_research_complex");
        CursedStructureHelper.recordMarker("nightfall_research_complex", c);
        return true;
    }
}
