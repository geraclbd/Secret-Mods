package com.theunseen.client.nightfall;

import com.theunseen.network.ClientPacketBridge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Registers the Nightfall ItemStackTileEntityRenderer hook BEFORE ModItems are created on client.
 * Never referenced directly on Dedicated Server.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientNightfallBootstrap {

    private ClientNightfallBootstrap() {
    }

    public static void registerIsterHook() {
        ClientPacketBridge.setWeaponIsterAttacher(
                props -> props.setISTER(() -> NightfallWeaponISTER::new)
        );
    }
}
