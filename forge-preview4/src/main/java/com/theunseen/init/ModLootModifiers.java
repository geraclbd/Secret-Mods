package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.loot.HorrorChestLootModifier;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModLootModifiers {

    private ModLootModifiers() {
    }

    public static final DeferredRegister<GlobalLootModifierSerializer<?>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.LOOT_MODIFIER_SERIALIZERS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<GlobalLootModifierSerializer<?>> ADD_HORROR_LOOT =
            LOOT_MODIFIER_SERIALIZERS.register("add_horror_loot", HorrorChestLootModifier.Serializer::new);
}
