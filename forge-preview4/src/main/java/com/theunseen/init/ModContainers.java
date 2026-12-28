package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.nightfall.gadget.TacticalBackpackContainer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModContainers {

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<ContainerType<TacticalBackpackContainer>> TACTICAL_BACKPACK =
            CONTAINERS.register("tactical_backpack", () ->
                    IForgeContainerType.create((id, inv, buf) -> {
                        ItemStack held = inv.player.getMainHandItem();
                        if (held.isEmpty()) {
                            held = inv.player.getOffhandItem();
                        }
                        return new TacticalBackpackContainer(id, inv, held);
                    }));

    private ModContainers() {
    }
}
