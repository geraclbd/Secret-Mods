package com.theunseen.nightfall.gadget;

import com.theunseen.entity.FacelessEntity;
import com.theunseen.horror.SanityManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.List;
import java.util.Random;

/**
 * Deployable Protective Beacon repelling The Faceless and calming Sanity within 10 blocks.
 */
public class ProtectiveBeaconBlock extends Block {

    public ProtectiveBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(10.0D);
        List<FacelessEntity> faceless = world.getEntitiesOfClass(FacelessEntity.class, box, FacelessEntity::isAlive);
        for (FacelessEntity f : faceless) {
            Vector3d away = f.position().subtract(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D).normalize().scale(0.8D);
            f.setDeltaMovement(away.x, 0.2D, away.z);
        }
        List<ServerPlayerEntity> players = world.getEntitiesOfClass(ServerPlayerEntity.class, box, ServerPlayerEntity::isAlive);
        for (ServerPlayerEntity p : players) {
            SanityManager.adjustSanity(p, 2.0F);
        }
    }
}
