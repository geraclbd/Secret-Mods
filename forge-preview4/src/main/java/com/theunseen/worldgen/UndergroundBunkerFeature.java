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
 * Underground Bunker (Y = 24..44) — reinforced concrete-stone shelter buried beneath caves,
 * complete with blast door frame, storage shelves, beds, redstone warning lamps, and supply chest.
 */
public class UndergroundBunkerFeature extends Feature<NoFeatureConfig> {

    public UndergroundBunkerFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        int y = 24 + rng.nextInt(20);
        BlockPos center = new BlockPos(origin.getX(), y, origin.getZ());
        if (!world.getBlockState(center).getMaterial().isSolid()) {
            return false;
        }
        // Carve reinforced 7x4x7 chamber
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 4; dy++) {
                    boolean shell = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -1 || dy == 4;
                    BlockPos p = center.offset(dx, dy, dz);
                    if (shell) {
                        world.setBlock(p, rng.nextInt(4) == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                : (Math.abs(dx) == 4 && Math.abs(dz) == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState()), 2);
                    } else {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        // Open tunnel hatch on -Z face
        world.setBlock(center.offset(0, 0, -4), Blocks.IRON_BARS.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 1, -4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, -4), Blocks.AIR.defaultBlockState(), 2);
        // Interior: shelf, furnace, soul lantern, redstone alert lamp, supply chest
        world.setBlock(center.offset(-3, 0, 2), Blocks.FURNACE.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 0, 1), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 0, 0), Blocks.ANVIL.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 0, 2), Blocks.BARREL.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 1, 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 3, 0), Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.block.LanternBlock.HANGING, Boolean.TRUE), 2);
        world.setBlock(center.offset(2, 0, -2), Blocks.BOOKSHELF.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(3, 0, 0), "underground_bunker");
        CursedStructureHelper.recordMarker("underground_bunker", center);
        return true;
    }
}
