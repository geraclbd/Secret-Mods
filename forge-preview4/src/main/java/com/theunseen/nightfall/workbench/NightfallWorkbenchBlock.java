package com.theunseen.nightfall.workbench;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

/**
 * NIGHTFALL Tactical Weapon Workbench — opens the attachment/preview/repair UI strictly on client via ClientPacketBridge.
 */
public class NightfallWorkbenchBlock extends Block {

    public NightfallWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (world.isClientSide) {
            ClientPacketBridge.dispatchOpenNightfallWorkbench();
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }
}
