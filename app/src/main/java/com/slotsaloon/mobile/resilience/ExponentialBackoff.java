package com.slotsaloon.mobile.resilience;

import java.util.Random;

public class ExponentialBackoff {
    private static final Random sRandom = new Random();

    public static long calculateBackoffMillis(int attempt, long initialDelayMs, long maxDelayMs) {
        long exponential = initialDelayMs * (1L << Math.min(attempt, 10));
        long capped = Math.min(exponential, maxDelayMs);
        // Full jitter random interval between 0 and capped
        return (long) (sRandom.nextDouble() * capped);
    }
}
