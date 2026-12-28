package com.theunseen.compat.voicechat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Per-connection consent only. No audio, no persisted identifiers, no optional mod types. */
public final class VoiceConsent {
    // Shared lock covers packet decode and revocation. Queue deliveries carry a generation token.
    static final Object LOCK = new Object();
    private static final Map<UUID, Long> tokens = new HashMap<>();
    private static final Map<UUID, java.lang.ref.WeakReference<Object>> owners = new HashMap<>();
    private static long sequence;
    private VoiceConsent() {}
    public static long grant(UUID player, Object owner) {
        if (player == null || owner == null) return 0L;
        synchronized (LOCK) {
            Long present = tokens.get(player);
            if (present != null && owns(player,owner)) return present;
            owners.put(player,new java.lang.ref.WeakReference<>(owner));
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
    public static boolean owns(UUID player, Object sender) {
        synchronized (LOCK) {
            java.lang.ref.WeakReference<Object> ref=owners.get(player);
            return sender != null && ref != null && ref.get()==sender;
        }
    }
    public static boolean matches(UUID player, long token) {
        return token != 0L && current(player) == token;
    }
    public static void revoke(UUID player) {
        synchronized (LOCK) { tokens.remove(player); owners.remove(player); }
    }
    public static void clear() {
        synchronized (LOCK) { tokens.clear(); owners.clear(); }
    }
    public static boolean hasAny() {
        synchronized (LOCK) { return !tokens.isEmpty(); }
    }
}
