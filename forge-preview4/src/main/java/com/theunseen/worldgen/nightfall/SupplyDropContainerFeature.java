package com.theunseen.worldgen.nightfall;

import com.mojang.serialization.Codec;
import com.theunseen.worldgen.CursedStructureHelper;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * Small air-dropped NIGHTFALL supply container with flare lantern and emergency ammo crate.
 */
public class SupplyDropContainerFeature extends Feature<NoFeatureConfig> {

    public SupplyDropContainerFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        BlockPos c = CursedStructureHelper.findFlatClearing(world, origin, 2, 2, 2);
        if (c == null) {
            return false;
        }
        CursedStructureHelper.fillFoundationAndClear(world, c, 2, 2, 4,
                Blocks.COARSE_DIRT.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(), rng);
        world.setBlock(c.offset(-1, 1, 0), Blocks.GREEN_TERRACOTTA.defaultBlockState(), 2);
        world.setBlock(c.offset(1, 1, 0), Blocks.GREEN_TERRACOTTA.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 1, -1), Blocks.IRON_BLOCK.defaultBlockState(), 2);
        world.setBlock(c.offset(0, 2, -1), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(0, 1, 0), "nightfall_supply_drop");
        CursedStructureHelper.recordMarker("nightfall_supply_drop", c);
        return true;
    }
}
