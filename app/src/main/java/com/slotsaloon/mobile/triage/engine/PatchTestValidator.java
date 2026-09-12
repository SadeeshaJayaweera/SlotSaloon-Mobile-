package com.slotsaloon.mobile.triage.engine;

public class PatchTestValidator {
    public static final long PATCH_TEST_VALIDITY_WINDOW_MS = 48L * 3600L * 1000L; // 48 Hours

    public static boolean isPatchTestValid(long testTimestampMillis) {
        long elapsed = System.currentTimeMillis() - testTimestampMillis;
        return elapsed >= 0 && elapsed <= PATCH_TEST_VALIDITY_WINDOW_MS;
    }

    public static long getRemainingValidityMillis(long testTimestampMillis) {
        long elapsed = System.currentTimeMillis() - testTimestampMillis;
        long remaining = PATCH_TEST_VALIDITY_WINDOW_MS - elapsed;
        return Math.max(0, remaining);
    }
}
