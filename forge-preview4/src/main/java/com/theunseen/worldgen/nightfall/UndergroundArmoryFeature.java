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
 * Reinforced underground NIGHTFALL armory vault containing ammo, weapons & armor loot.
 */
public class UndergroundArmoryFeature extends Feature<NoFeatureConfig> {

    public UndergroundArmoryFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator gen, Random rng, BlockPos origin, NoFeatureConfig cfg) {
        int y = 24 + rng.nextInt(22);
        BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    boolean shell = (dy == 0 || dy == 4 || Math.abs(dx) == 4 || Math.abs(dz) == 4);
                    if (shell) {
                        world.setBlock(p, (rng.nextInt(5) == 0 ? Blocks.IRON_BLOCK : Blocks.POLISHED_BASALT).defaultBlockState(), 2);
                    } else {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        world.setBlock(c.offset(0, 3, 0), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        world.setBlock(c.offset(-2, 1, 0), ModBlocks.NIGHTFALL_WORKBENCH.get().defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, c.offset(2, 1, -2), "nightfall_armory");
        CursedStructureHelper.placeLootChest(world, rng, c.offset(2, 1, 2), "nightfall_armory");
        CursedStructureHelper.recordMarker("nightfall_armory", c);
        return true;
    }
}
