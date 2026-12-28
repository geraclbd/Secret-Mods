package com.theunseen.horror;

import com.theunseen.config.HorrorDifficulty;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.CeilingDwellerEntity;
import com.theunseen.entity.ColossusEntity;
import com.theunseen.entity.ErrorEntity;
import com.theunseen.entity.FacelessEntity;
import com.theunseen.entity.HollowEntity;
import com.theunseen.entity.NothingEntity;
import com.theunseen.entity.SmilingOneEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.WatcherEntity;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

/**
 * Coordinates 5 rare cross-entity joint horror events while strictly respecting
 * per-player entity caps and HorrorDifficulty synergyChanceMultiplier.
 */
public final class EntitySynergyDirector {

    private EntitySynergyDirector() {
    }

    public static boolean tryTriggerSynergy(ServerPlayerEntity player, ServerWorld world,
                                            HorrorWorldData data, int effectiveDay) {
        if (player == null || world == null || data == null || !HorrorEventHandler.isValidHorrorTarget(player)) {
            return false;
        }
        if (!PlayerEncounterMemory.canTriggerSynergy(player)) {
            return false;
        }
        HorrorDifficulty diff = HorrorDifficulty.current();
        if (world.random.nextFloat() > (0.14F * diff.synergyChanceMultiplier)) {
            return false;
        }
        if (data.isDay21Active() && effectiveDay >= 20) {
            return triggerErrorHeraldsNothing(player, world);
        }
        int roll = world.random.nextInt(4);
        boolean fired = false;
        switch (roll) {
            case 0:
                if (effectiveDay >= 8) {
                    fired = triggerWatcherAndUnseen(player, world);
                }
                break;
            case 1:
                if (effectiveDay >= 9 && !world.canSeeSky(player.blockPosition()) && player.getY() < 56.0D) {
                    fired = triggerHollowAndCeiling(player, world);
                }
                break;
            case 2:
                if (effectiveDay >= 8) {
                    fired = triggerFacelessThenSmiling(player, world);
                }
                break;
            case 3:
                if (effectiveDay >= 17) {
                    fired = triggerColossusHerald(player, world);
                }
                break;
            default:
                break;
        }
        if (fired) {
            PlayerEncounterMemory.setSynergyCooldown(player, Math.round(20 * 180 * diff.eventCooldownMultiplier));
        }
        return fired;
    }

    /** 1. The Watcher observes from ahead while The Unseen approaches from behind. */
    private static boolean triggerWatcherAndUnseen(ServerPlayerEntity player, ServerWorld world) {
        BlockPos ahead = offsetSurface(world, player, player.getLookAngle().x * 26.0D, player.getLookAngle().z * 26.0D);
        BlockPos behind = offsetSurface(world, player, -player.getLookAngle().x * 18.0D, -player.getLookAngle().z * 18.0D);
        if (ahead == null || behind == null) {
            return false;
        }
        WatcherEntity w = ModEntities.WATCHER.get().create(world);
        UnseenEntity u = ModEntities.UNSEEN.get().create(world);
        if (w == null || u == null) {
            return false;
        }
        w.moveTo(ahead.getX() + 0.5D, ahead.getY(), ahead.getZ() + 0.5D, 0.0F, 0.0F);
        u.moveTo(behind.getX() + 0.5D, behind.getY(), behind.getZ() + 0.5D, 0.0F, 0.0F);
        world.addFreshEntity(w);
        world.addFreshEntity(u);
        return true;
    }

    /** 2. The Hollow distracts with pickaxe sounds while Ceiling Dweller takes overhead position. */
    private static boolean triggerHollowAndCeiling(ServerPlayerEntity player, ServerWorld world) {
        BlockPos p = player.blockPosition();
        BlockPos overhead = p.above(3);
        if (!world.isLoaded(overhead) || !world.getBlockState(overhead.above()).getMaterial().isSolid()) {
            return false;
        }
        world.playSound(null, p.getX() + 14.0D, p.getY(), p.getZ() + 8.0D,
                ModSounds.HOLLOW_PICKAXE.get(), SoundCategory.HOSTILE, 1.3F, 0.85F);
        HollowEntity h = ModEntities.HOLLOW.get().create(world);
        CeilingDwellerEntity c = ModEntities.CEILING_DWELLER.get().create(world);
        if (h == null || c == null) {
            return false;
        }
        h.moveTo(p.getX() + 12.5D, p.getY(), p.getZ() + 7.5D, 0.0F, 0.0F);
        c.moveTo(overhead.getX() + 0.5D, overhead.getY(), overhead.getZ() + 0.5D, 0.0F, 0.0F);
        world.addFreshEntity(h);
        world.addFreshEntity(c);
        return true;
    }

    /** 3. The Smiling One emerges right after The Faceless's domain creaks. */
    private static boolean triggerFacelessThenSmiling(ServerPlayerEntity player, ServerWorld world) {
        BlockPos spot = offsetSurface(world, player, -player.getLookAngle().x * 20.0D, -player.getLookAngle().z * 20.0D);
        if (spot == null) {
            return false;
        }
        world.playSound(null, spot.getX() + 0.5D, spot.getY() + 2.0D, spot.getZ() + 0.5D,
                ModSounds.FACELESS_CREAK.get(), SoundCategory.HOSTILE, 1.3F, 0.72F);
        SmilingOneEntity s = ModEntities.SMILING_ONE.get().create(world);
        if (s == null) {
            return false;
        }
        s.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 0.0F, 0.0F);
        world.addFreshEntity(s);
        return true;
    }

    /** 4. The Error announces the arrival of The Nothing during Day 21. */
    private static boolean triggerErrorHeraldsNothing(ServerPlayerEntity player, ServerWorld world) {
        ErrorEntity.sendRealityGlitch(player);
        ModNetworking.sendCinematicCue(player, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 120, 0.85F, 1);
        return true;
    }

    /** 5. The Colossus crosses the distant horizon to herald the endgame. */
    public static boolean triggerColossusHerald(ServerPlayerEntity player, ServerWorld world) {
        double ang = world.random.nextDouble() * Math.PI * 2.0D;
        double dist = 96.0D;
        int x = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
        int z = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
        BlockPos check = new BlockPos(x, 64, z);
        if (!world.isLoaded(check)) {
            return false; // NEVER force-load chunks!
        }
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        ColossusEntity colossus = ModEntities.COLOSSUS.get().create(world);
        if (colossus == null) {
            return false;
        }
        colossus.moveTo(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        world.addFreshEntity(colossus);
        return true;
    }

    private static BlockPos offsetSurface(ServerWorld world, ServerPlayerEntity p, double dx, double dz) {
        int x = (int) Math.floor(p.getX() + dx);
        int z = (int) Math.floor(p.getZ() + dz);
        BlockPos probe = new BlockPos(x, 64, z);
        if (!world.isLoaded(probe)) {
            return null;
        }
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        return new BlockPos(x, y, z);
    }
}
