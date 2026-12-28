package com.theunseen.mixin.client;

import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraft.world.chunk.listener.TrackingChunkStatusListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Compile-time verified Mixin accessor replacing brittle SRG reflection on WorldLoadProgressScreen.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(WorldLoadProgressScreen.class)
public interface WorldLoadProgressScreenAccessor {

    @Accessor("progressListener")
    TrackingChunkStatusListener theunseen$getProgressListener();
}
