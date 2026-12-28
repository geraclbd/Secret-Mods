package com.theunseen.worldgen;

import com.mojang.serialization.Codec;
import com.theunseen.block.WardTotemBlock;
import com.theunseen.init.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * Hidden Ritual Complex — sunken blackstone octagon featuring an Unseen Altar,
 * flanking Ward Totems, salt line ring, soul braziers, and ceremonial relic chest.
 */
public class HiddenRitualComplexFeature extends Feature<NoFeatureConfig> {

    public HiddenRitualComplexFeature(Codec<NoFeatureConfig> codec) {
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
                Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), rng
        );
        // 4 monumental corner pillars with soul lanterns
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int[] c : corners) {
            for (int dy = 1; dy <= 4; dy++) {
                world.setBlock(center.offset(c[0], dy, c[1]), dy == 4 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState(), 2);
            }
            world.setBlock(center.offset(c[0], 5, c[1]), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        }
        // Central Unseen Altar surrounded by Ward Totems & salt lines
        world.setBlock(center.above(), ModBlocks.UNSEEN_ALTAR.get().defaultBlockState(), 2);
        world.setBlock(center.offset(-2, 1, 0), ModBlocks.WARD_TOTEM.get().defaultBlockState().setValue(WardTotemBlock.INTEGRITY, 2), 2);
        world.setBlock(center.offset(2, 1, 0), ModBlocks.WARD_TOTEM.get().defaultBlockState().setValue(WardTotemBlock.INTEGRITY, 2), 2);
        world.setBlock(center.offset(0, 1, -2), ModBlocks.SALT_LINE.get().defaultBlockState(), 2);
        world.setBlock(center.offset(0, 1, 2), ModBlocks.SALT_LINE.get().defaultBlockState(), 2);
        CursedStructureHelper.placeLootChest(world, rng, center.offset(0, 1, 4), "hidden_ritual_complex");
        CursedStructureHelper.recordMarker("hidden_ritual_complex", center);
        return true;
    }
}
