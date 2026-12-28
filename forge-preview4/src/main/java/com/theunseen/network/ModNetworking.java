package com.theunseen.network;

import com.theunseen.TheUnseenMod;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.FakeAdvancementPacket;
import com.theunseen.network.packet.ForcedLookPacket;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import com.theunseen.network.packet.SyncJournalPacket;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ModNetworking {

    private static final String PROTOCOL_VERSION = "7";
    private static final Map<UUID, SyncHorrorStatePacket> LAST_SENT_SYNC = new ConcurrentHashMap<UUID, SyncHorrorStatePacket>();

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TheUnseenMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ModNetworking() {
    }

    public static void register() {
        int id = 0;

        CHANNEL.registerMessage(
                id++,
                SyncHorrorStatePacket.class,
                SyncHorrorStatePacket::encode,
                SyncHorrorStatePacket::decode,
                SyncHorrorStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                ForcedLookPacket.class,
                ForcedLookPacket::encode,
                ForcedLookPacket::decode,
                ForcedLookPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                FakeAdvancementPacket.class,
                FakeAdvancementPacket::encode,
                FakeAdvancementPacket::decode,
                FakeAdvancementPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                CinematicCuePacket.class,
                CinematicCuePacket::encode,
                CinematicCuePacket::decode,
                CinematicCuePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                FieldPacket.class, FieldPacket::encode, FieldPacket::decode, FieldPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++,
                SyncJournalPacket.class,
                SyncJournalPacket::encode,
                SyncJournalPacket::decode,
                SyncJournalPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                WorldIllusionPacket.class,
                WorldIllusionPacket::encode,
                WorldIllusionPacket::decode,
                WorldIllusionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                NightfallWeaponActionPacket.class,
                NightfallWeaponActionPacket::encode,
                NightfallWeaponActionPacket::decode,
                NightfallWeaponActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
                id++,
                NightfallEffectCuePacket.class,
                NightfallEffectCuePacket::encode,
                NightfallEffectCuePacket::decode,
                NightfallEffectCuePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void sendToPlayer(ServerPlayerEntity player, Object packet) {
        if (player == null || player.connection == null) {
            return;
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToServer(Object packet) {
        if (packet != null) {
            CHANNEL.sendToServer(packet);
        }
    }

    public static void sendCinematicCue(ServerPlayerEntity player, int cueType, int durationTicks, float intensity, int auxMode) {
        sendToPlayer(player, new CinematicCuePacket(cueType, durationTicks, intensity, auxMode));
    }

    public static void sendHorrorState(ServerPlayerEntity player, SyncHorrorStatePacket packet, boolean force) {
        if (player == null || player.connection == null || packet == null) {
            return;
        }
        UUID playerId = player.getUUID();
        if (!force && !packet.hasOneShotEffects()) {
            SyncHorrorStatePacket prev = LAST_SENT_SYNC.get(playerId);
            if (prev != null && prev.matchesPersistentState(packet)) {
                return;
            }
        }
        LAST_SENT_SYNC.put(playerId, packet);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void clearSyncCacheForPlayer(UUID playerId) {
        if (playerId != null) {
            LAST_SENT_SYNC.remove(playerId);
        }
    }

    public static void clearAllSyncCaches() {
        LAST_SENT_SYNC.clear();
    }
}
