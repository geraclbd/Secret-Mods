package com.theunseen.compat.voicechat;

import com.theunseen.TheUnseenMod;
import com.theunseen.horror.VoiceNoiseDispatcher;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.PlayerDisconnectedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Потокобезопасная интеграция с Simple Voice Chat:
 * - Сохраняет VoicechatApi между повторными входами в одиночный мир (initialize вызывается 1 раз на JVM).
 * - Оборачивает нативный OpusDecoder в синхронизированный DecoderSlot против use-after-close.
 * - Ограничивает размер пакета (MAX_OPUS_PACKET_BYTES), частоту декодирования (MIN_DECODE_INTERVAL_MS)
 *   и количество активных декодеров (MAX_DECODERS с вытеснением неактивных).
 */
@ForgeVoicechatPlugin
public class UnseenVoicechatPlugin implements VoicechatPlugin {

    private static final double TALK_THRESHOLD_DB = -34.0D;
    private static final double SCREAM_THRESHOLD_DB = -16.0D;
    private static final long MIN_TRIGGER_INTERVAL_MS = 350L;
    private static final long MIN_DECODE_INTERVAL_MS = 100L;
    private static final int MAX_OPUS_PACKET_BYTES = 4096;
    private static final int MAX_DECODERS = 256;
    private static final long STALE_DECODER_IDLE_MS = 120_000L;

    private static final Map<UUID, DecoderSlot> DECODERS = new ConcurrentHashMap<UUID, DecoderSlot>();
    private static final Map<UUID, Long> LAST_TRIGGER_MS = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, Long> LAST_DECODE_MS = new ConcurrentHashMap<UUID, Long>();

    private static volatile VoicechatApi api;

    private static final class DecoderSlot {
        @Nullable
        private final OpusDecoder decoder;
        private boolean closed = false;
        private volatile long lastUsedMs;

        DecoderSlot(@Nullable OpusDecoder decoder, long nowMs) {
            this.decoder = decoder;
            this.lastUsedMs = nowMs;
        }

        @Nullable
        synchronized short[] decodeSafe(byte[] opusData, long nowMs) {
            if (this.closed || this.decoder == null || this.decoder.isClosed()) {
                return null;
            }
            this.lastUsedMs = nowMs;
            try {
                return this.decoder.decode(opusData);
            } catch (Throwable t) {
                return null;
            }
        }

        synchronized boolean isUsable() {
            return !this.closed && this.decoder != null && !this.decoder.isClosed();
        }

        synchronized void closeSafe() {
            if (this.closed) {
                return;
            }
            this.closed = true;
            if (this.decoder != null && !this.decoder.isClosed()) {
                try {
                    this.decoder.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    public String getPluginId() {
        return TheUnseenMod.MOD_ID;
    }

    @Override
    public void initialize(VoicechatApi voicechatApi) {
        api = voicechatApi;
        TheUnseenMod.LOGGER.info("The Unseen: optional voice integration registered; disabled until server and player opt in.");
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophonePacket);
        registration.registerEvent(PlayerDisconnectedEvent.class, this::onPlayerDisconnected);
        registration.registerEvent(VoicechatServerStoppedEvent.class, event -> cleanupDecoders());
    }

    private void onMicrophonePacket(MicrophonePacketEvent event) {
        if (!com.theunseen.config.ModConfig.isVoicechatIntegrationEnabled()) {
            return;
        }
        VoicechatApi currentApi = api;
        if (currentApi == null) {
            return;
        }
        VoicechatConnection sender = event.getSenderConnection();
        if (sender == null) return;
        Object rawPlayer = java.util.Optional.ofNullable(sender.getPlayer()).map(p -> p.getPlayer()).orElse(null);
        if (!(rawPlayer instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) rawPlayer;
        UUID playerId = serverPlayer.getUUID();
        synchronized (VoiceConsent.LOCK) {
            if (!com.theunseen.config.ModConfig.isVoicechatIntegrationEnabled()) return;
            final long consentToken = VoiceConsent.current(playerId);
            if (consentToken == 0L || !VoiceConsent.owns(playerId, serverPlayer)) return;
            MicrophonePacket packet = (MicrophonePacket) event.getPacket();
            if (packet == null || packet.isWhispering()) return;
            byte[] opusData = packet.getOpusEncodedData();
            if (opusData == null || opusData.length == 0 || opusData.length > MAX_OPUS_PACKET_BYTES) return;

            long now = System.currentTimeMillis();
            // Rate-limit BEFORE native Opus decoding to prevent quiet-packet CPU DoS
            Long lastDecode = LAST_DECODE_MS.get(playerId);
            if (lastDecode != null && (now - lastDecode) >= 0L && (now - lastDecode) < MIN_DECODE_INTERVAL_MS) {
                return;
            }
            Long lastTrigger = LAST_TRIGGER_MS.get(playerId);
            if (lastTrigger != null && (now - lastTrigger) >= 0L && (now - lastTrigger) < MIN_TRIGGER_INTERVAL_MS) {
                return;
            }
            LAST_DECODE_MS.put(playerId, now);

            if (DECODERS.size() >= MAX_DECODERS && !DECODERS.containsKey(playerId)) {
                evictStaleDecoders(now);
                if (DECODERS.size() >= MAX_DECODERS) {
                    return;
                }
            }

            DecoderSlot slot = DECODERS.compute(playerId, (id, existing) -> {
                if (existing != null && existing.isUsable()) {
                    return existing;
                }
                if (existing != null) {
                    existing.closeSafe();
                }
                try {
                    OpusDecoder created = currentApi.createDecoder();
                    return (created != null) ? new DecoderSlot(created, now) : null;
                } catch (Throwable t) {
                    return null;
                }
            });
            if (slot == null) {
                return;
            }

            short[] pcm = slot.decodeSafe(opusData, now);
            if (pcm == null || pcm.length == 0) {
                return;
            }

            double decibels;
            try {
                decibels = computeDecibels(pcm);
            } finally {
                java.util.Arrays.fill(pcm, (short) 0);
            }
            if (!Double.isFinite(decibels) || decibels < TALK_THRESHOLD_DB) {
                return;
            }

            LAST_TRIGGER_MS.put(playerId, now);
            final boolean isScream = decibels >= SCREAM_THRESHOLD_DB;
            final UUID resolvedPlayerId = playerId;
            final double resolvedDb = decibels;
            MinecraftServer server = serverPlayer.getServer();
            if (server != null) {
                server.execute(() -> {
                    synchronized (VoiceConsent.LOCK) {
                        if (!com.theunseen.config.ModConfig.isVoicechatIntegrationEnabled()
                                || !VoiceConsent.matches(resolvedPlayerId, consentToken)) return;
                        ServerPlayerEntity live = server.getPlayerList().getPlayer(resolvedPlayerId);
                        if (live == serverPlayer) VoiceNoiseDispatcher.onPlayerVoiceDetected(live, resolvedDb, isScream);
                    }
                });
            }
        }
    }

    private static void evictStaleDecoders(long nowMs) {
        Iterator<Map.Entry<UUID, DecoderSlot>> it = DECODERS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, DecoderSlot> entry = it.next();
            DecoderSlot slot = entry.getValue();
            if (slot == null || !slot.isUsable() || (nowMs - slot.lastUsedMs) > STALE_DECODER_IDLE_MS) {
                UUID id = entry.getKey();
                it.remove();
                LAST_DECODE_MS.remove(id);
                LAST_TRIGGER_MS.remove(id);
                if (slot != null) {
                    slot.closeSafe();
                }
            }
        }
    }

    private void onPlayerDisconnected(PlayerDisconnectedEvent event) {
        cleanupPlayer(event.getPlayerUuid());
    }

    public static void cleanupPlayer(@Nullable UUID playerId) {
        if (playerId == null) {
            return;
        }
        synchronized (VoiceConsent.LOCK) {
            VoiceConsent.revoke(playerId);
            LAST_TRIGGER_MS.remove(playerId);
            LAST_DECODE_MS.remove(playerId);
            DecoderSlot slot = DECODERS.remove(playerId);
            if (slot != null) slot.closeSafe();
        }
    }

    /**
     * Расчёт громкости (RMS в дБ) по PCM-семплам без лишних аллокаций.
     */
    private static double computeDecibels(short[] pcm) {
        if (pcm == null || pcm.length == 0) {
            return -100.0D;
        }
        double sumSquares = 0.0D;
        for (int i = 0; i < pcm.length; i++) {
            double norm = pcm[i] / 32768.0D;
            sumSquares += norm * norm;
        }
        double rms = Math.sqrt(sumSquares / pcm.length);
        if (!Double.isFinite(rms) || rms <= 1.0E-6D) {
            return -100.0D;
        }
        double db = 20.0D * Math.log10(rms);
        return Double.isFinite(db) ? db : -100.0D;
    }

    public static void cleanupDecoders() {
        synchronized (VoiceConsent.LOCK) {
            VoiceConsent.clear();
            for (Map.Entry<UUID, DecoderSlot> entry : DECODERS.entrySet()) {
                DecoderSlot slot = entry.getValue();
                if (slot != null) {
                    slot.closeSafe();
                }
            }
            DECODERS.clear();
            LAST_TRIGGER_MS.clear();
            LAST_DECODE_MS.clear();
        }
        // NOTE: Do NOT null out `api` — VoicechatPlugin.initialize() runs once per JVM,
        // so singleplayer world re-entry must retain the active VoicechatApi handle.
    }
}
