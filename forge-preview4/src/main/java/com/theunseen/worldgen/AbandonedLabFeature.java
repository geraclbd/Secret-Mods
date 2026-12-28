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
 * Abandoned Research Lab (2 variants: quartz-cleanroom / cracked-containment).
 * Includes entry vestibule, containment cell with iron bars, broken glass, redstone console, and loot chest.
 */
public class AbandonedLabFeature extends Feature<NoFeatureConfig> {

    public AbandonedLabFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random rng, BlockPos origin, NoFeatureConfig config) {
        BlockPos center = CursedStructureHelper.findFlatClearing(world, origin, 5, 4, 2);
        if (center == null) {
            return false;
        }
        boolean crackedVariant = rng.nextBoolean();
        CursedStructureHelper.fillFoundationAndClear(
                world, center, 5, 4, 5,
                crackedVariant ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.QUARTZ_BLOCK.defaultBlockState(),
                Blocks.IRON_BLOCK.defaultBlockState(), rng
        );
        CursedStructureHelper.setBoxWalls(
                world, center, 5, 4, 4,
                crackedVariant ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), rng
        );
        // Flat industrial roof with broken skylight
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean hole = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && rng.nextInt(3) == 0);
                world.setBlock(center.offset(dx, 5, dz), hole ? Blocks.IRON_BARS.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        // Entrance doorway + flickering iron bar windows
        world.setBlock(center.offset(0, 1, -4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(0, 2, -4), Blocks.AIR.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 2, -4), Blocks.GLASS_PANE.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 2, -4), Blocks.GLASS_PANE.defaultBlockState(), 2);
        // Containment partition with iron bars
        for (int dz = -3; dz <= 3; dz++) {
            world.setBlock(center.offset(1, 1, dz), dz == 0 ? Blocks.AIR.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState(), 2);
            world.setBlock(center.offset(1, 2, dz), dz == 0 ? Blocks.AIR.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState(), 2);
            world.setBlock(center.offset(1, 3, dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        }
        // Console, redstone specimen light & chest
        world.setBlock(center.offset(-3, 1, 2), Blocks.IRON_BLOCK.defaultBlockState(), 2);
        world.setBlock(center.offset(-3, 2, 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 2);
        world.setBlock(center.offset(-2, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 1, 2), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
        world.setBlock(center.offset(3, 2, 2), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(3, 1, -2), "abandoned_lab");
        CursedStructureHelper.recordMarker("abandoned_lab", center);
        return true;
    }
}
