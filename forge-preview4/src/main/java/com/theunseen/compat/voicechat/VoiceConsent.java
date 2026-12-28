package com.theunseen.compat.voicechat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Per-connection consent only. No audio, no persisted identifiers, no optional mod types. */
public final class VoiceConsent {
    // Shared lock covers packet decode and revocation. Queue deliveries carry a generation token.
    static final Object LOCK = new Object();
    private static final Map<UUID, Long> tokens = new HashMap<>();
    private static long sequence;
    private VoiceConsent() {}
    public static long grant(UUID player) {
        if (player == null) return 0L;
        synchronized (LOCK) {
            Long present = tokens.get(player);
            if (present != null) return present;
            if (++sequence == 0L) ++sequence;
            tokens.put(player, sequence);
            return sequence;
        }
    }
    public static long current(UUID player) {
        synchronized (LOCK) {
            Long token = tokens.get(player);
            return token == null ? 0L : token;
        }
    }
    public static boolean matches(UUID player, long token) {
        return token != 0L && current(player) == token;
    }
    public static void revoke(UUID player) {
        synchronized (LOCK) { tokens.remove(player); }
    }
    public static void clear() {
        synchronized (LOCK) { tokens.clear(); }
    }
    public static boolean hasAny() {
        synchronized (LOCK) { return !tokens.isEmpty(); }
    }
}
