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
 * Cursed Church — ruined stone nave with bell tower spire, pews, stained crimson glass,
 * inverted altar motif, soul lanterns, and hidden relic chest.
 */
public class CursedChurchFeature extends Feature<NoFeatureConfig> {

    public CursedChurchFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 4, 6, 3);
        if (center == null) {
            return false;
        }
        boolean blackstone = rng.nextBoolean();
        CursedStructureHelper.fillFoundationAndClear(
                world, center, 4, 6, 10,
                blackstone ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState(),
                Blocks.MOSSY_COBBLESTONE.defaultBlockState(), rng
        );
        CursedStructureHelper.setBoxWalls(
                world, center, 4, 6, 5,
                blackstone ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), rng
        );
        // Pitched roof ridge
        for (int dz = -6; dz <= 6; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                int y = 6 + (4 - Math.abs(dx));
                world.setBlock(center.offset(dx, y, dz), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 2);
            }
        }
        // Bell tower at back (+Z)
        for (int dy = 6; dy <= 11; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 4; dz <= 6; dz++) {
                    boolean edge = Math.abs(dx) == 1 && (dz == 4 || dz == 6);
                    if (edge || dy == 11) {
                        world.setBlock(center.offset(dx, dy, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    }
                }
            }
        }
        world.setBlock(center.offset(0, 9, 5), Blocks.BELL.defaultBlockState(), 2);
        // Entrance & crimson stained glass windows
        world.setBlock(center.offset(0, 1, -6), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, -6), Blocks.AIR.defaultBlockState(), 2);
        for (int dz : new int[]{-3, 0, 3}) {
            world.setBlock(center.offset(-4, 3, dz), Blocks.RED_STAINED_GLASS_PANE.defaultBlockState(), 2);
            world.setBlock(center.offset(4, 3, dz), Blocks.RED_STAINED_GLASS_PANE.defaultBlockState(), 2);
        }
        // Pews & soul lanterns
        for (int dz : new int[]{-3, -1, 1}) {
            world.setBlock(center.offset(-2, 1, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState(), 2);
            world.setBlock(center.offset(2, 1, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState(), 2);
        }
        world.setBlock(center.offset(0, 1, 4), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, 4), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        world.setBlock(center.offset(-2, 1, 4), Blocks.SOUL_TORCH.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(2, 1, 4), "cursed_church");
        CursedStructureHelper.recordMarker("cursed_church", center);
        return true;
    }
}
