package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.effect.DreadParalysisEffect;
import net.minecraft.potion.Effect;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {

    private ModEffects() {
    }

    public static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<Effect> DREAD_PARALYSIS =
            EFFECTS.register("dread_paralysis", DreadParalysisEffect::new);
}
