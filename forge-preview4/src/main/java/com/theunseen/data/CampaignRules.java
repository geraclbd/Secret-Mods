package com.theunseen.data;

/** Campaign arithmetic, independent of daylight, sleeps, Forge and client state. */
public final class CampaignRules {
    public static final long DAY = 24000L;
    private static final long MAX = DAY * 100000L;
    private CampaignRules() {}

    public static long clamp(long ticks) { return Math.min(MAX, Math.max(0L, ticks)); }

    public static int day(long ticks, boolean fast) {
        int raw = 1 + (int)(clamp(ticks) / DAY);
        if (!fast || raw == 1) return raw;
        if (raw == 2) return 8;
        if (raw == 3) return 15;
        if (raw == 4) return 18;
        return raw + 15;
    }

    /** In fast mode pick the last representable chapter at or before the request. */
    public static int rawDay(int day, boolean fast) {
        if (!fast) return Math.max(1, day);
        if (day < 8) return 1;
        if (day < 15) return 2;
        if (day < 18) return 3;
        return day < 20 ? 4 : day - 15;
    }

    public static long advance(long ticks, long previous, long now, boolean running) {
        return clamp(clamp(ticks) + (running && previous >= 0L && now > previous ? 1L : 0L));
    }

    // Corruption may point one day ahead. Journal bits may belong to another NG+ cycle.
    public static int evidence(int chapter, int sign, boolean nightmare, boolean finale) {
        if (finale) return 20;
        int marked = Math.max(chapter >= 1 && chapter <= 20 ? chapter : 0, sign >= 1 && sign <= 20 ? sign : 0);
        return Math.max(marked, nightmare ? 15 : 0);
    }

    public static boolean consistent(long oldTicks, int confirmed, boolean fast) {
        if (oldTicks == 0L && confirmed == 0) return true;
        if (oldTicks < 0L || oldTicks > MAX || confirmed == 0) return false;
        int expected = rawDay(confirmed, fast);
        long oldDay = 1L + oldTicks / DAY;
        // Next daily beat sometimes waits for dusk. Never infer an unrecorded final this way.
        return oldDay == expected || (oldDay == expected + 1L && day(oldTicks, fast) < 20);
    }
}
