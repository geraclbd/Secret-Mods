package com.theunseen.network;

import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.FakeAdvancementPacket;
import com.theunseen.network.packet.ForcedLookPacket;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import com.theunseen.network.packet.SyncJournalPacket;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Common-side bridge for clientbound packet handling.
 * Contains ZERO imports of net.minecraft.client.* or com.theunseen.client.* so
 * Dedicated Server never loads or verifies client-only classes.
 */
public final class ClientPacketBridge {

    public interface Handler {
        void handleSyncHorrorState(SyncHorrorStatePacket msg);

        void handleForcedLook(ForcedLookPacket msg);

        void handleFakeAdvancement(FakeAdvancementPacket msg);

        void handleCinematicCue(CinematicCuePacket msg);

        void handleSyncJournal(SyncJournalPacket msg);

        void handleWorldIllusion(WorldIllusionPacket msg);

        void handleNightfallCue(NightfallEffectCuePacket msg);

        void openNightfallWorkbench();

        void toggleNightfallThermal();
    }

    private static volatile Handler clientHandler;
    private static volatile java.util.function.Function<net.minecraft.item.Item.Properties, net.minecraft.item.Item.Properties> weaponIsterAttacher;

    private ClientPacketBridge() {
    }

    public static void register(Handler handler) {
        clientHandler = handler;
    }

    public static void setWeaponIsterAttacher(
            java.util.function.Function<net.minecraft.item.Item.Properties, net.minecraft.item.Item.Properties> attacher) {
        weaponIsterAttacher = attacher;
    }

    public static void dispatchSyncHorrorState(SyncHorrorStatePacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleSyncHorrorState(msg);
            }
        });
    }

    public static void dispatchForcedLook(ForcedLookPacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleForcedLook(msg);
            }
        });
    }

    public static void dispatchFakeAdvancement(FakeAdvancementPacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleFakeAdvancement(msg);
            }
        });
    }

    public static void dispatchCinematicCue(CinematicCuePacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleCinematicCue(msg);
            }
        });
    }

    public static void dispatchSyncJournal(SyncJournalPacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleSyncJournal(msg);
            }
        });
    }

    public static void dispatchWorldIllusion(WorldIllusionPacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleWorldIllusion(msg);
            }
        });
    }

    public static void dispatchNightfallCue(NightfallEffectCuePacket msg) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.handleNightfallCue(msg);
            }
        });
    }

    public static void dispatchOpenNightfallWorkbench() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.openNightfallWorkbench();
            }
        });
    }

    public static void dispatchToggleNightfallThermal() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Handler h = clientHandler;
            if (h != null) {
                h.toggleNightfallThermal();
            }
        });
    }

    public static net.minecraft.item.Item.Properties attachNightfallWeaponISTER(net.minecraft.item.Item.Properties props) {
        java.util.function.Function<net.minecraft.item.Item.Properties, net.minecraft.item.Item.Properties> fn = weaponIsterAttacher;
        return (fn != null) ? fn.apply(props) : props;
    }
}
