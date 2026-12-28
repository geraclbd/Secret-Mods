package com.theunseen.mixin.client;

import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Compile-time verified Mixin accessor replacing brittle SRG reflection on DeathScreen.
 */
@OnlyIn(Dist.CLIENT)
@Mixin(DeathScreen.class)
public interface DeathScreenAccessor {

    @Accessor("causeOfDeath")
    ITextComponent theunseen$getCauseOfDeath();

    @Accessor("hardcore")
    boolean theunseen$isHardcore();
}
