package com.webtoapp.clone;

public final class ActivationPolicy {

    public static final String SKIP = "SKIP";
    public static final String PROMPT = "PROMPT";
    public static final String TRIAL = "TRIAL";
    public static final String ALLOW = "ALLOW";
    public static final String EXPIRED = "EXPIRED";

    public static final long DAY_MILLIS = 24L * 60L * 60L * 1000L;

    private ActivationPolicy() {
    }

    public static String decide(
            boolean enabled,
            boolean requireEveryTime,
            int trialDays,
            int validDays,
            long now,
            long firstLaunchAt,
            long activatedAt
    ) {
        return decide(enabled, requireEveryTime, trialDays, validDays, now, firstLaunchAt, activatedAt, 0L);
    }

    public static String decide(
            boolean enabled,
            boolean requireEveryTime,
            int trialDays,
            int validDays,
            long now,
            long firstLaunchAt,
            long activatedAt,
            long validUntil
    ) {
        if (!enabled) return SKIP;
        if (requireEveryTime) return PROMPT;

        if (activatedAt > 0) {
            if (validUntil > 0 && now > validUntil) return EXPIRED;
            if (validUntil <= 0 && validDays > 0 && now - activatedAt > validDays * DAY_MILLIS) return EXPIRED;
            return ALLOW;
        }

        if (trialDays > 0) {
            if (firstLaunchAt <= 0) return TRIAL;
            if (now - firstLaunchAt <= trialDays * DAY_MILLIS) return TRIAL;
        }
        return PROMPT;
    }

    public static long grantEnd(long activatedAt, int validDays, long timeLimitMs) {
        long end = 0L;
        if (validDays > 0 && activatedAt > 0) end = activatedAt + validDays * DAY_MILLIS;
        if (timeLimitMs > 0) {
            long codeEnd = activatedAt + timeLimitMs;
            if (end == 0 || codeEnd < end) end = codeEnd;
        }
        return end;
    }

    public static int remainingDays(long sinceMillis, int days, long now) {
        if (sinceMillis <= 0 || days <= 0) return 0;
        long used = now - sinceMillis;
        if (used < 0) used = 0;
        long left = days * DAY_MILLIS - used;
        if (left <= 0) return 0;
        return (int) Math.ceil(left / (double) DAY_MILLIS);
    }
}
