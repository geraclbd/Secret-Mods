package com.theunseen.mixin.client;

import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Compile-time verified Mixin accessor replacing brittle SRG reflection on IngameMenuScreen.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(IngameMenuScreen.class)
public interface IngameMenuScreenAccessor {

    @Accessor("showPauseMenu")
    boolean theunseen$isShowPauseMenu();
}
