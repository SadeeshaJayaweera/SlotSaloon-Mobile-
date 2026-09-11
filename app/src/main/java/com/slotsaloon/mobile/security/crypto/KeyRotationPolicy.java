package com.slotsaloon.mobile.security.crypto;

public class KeyRotationPolicy {
    public static final long ROTATION_INTERVAL_MS = 30L * 24L * 3600L * 1000L; // 30 days
    public static final int MAX_KEY_AGE_DAYS = 90;
}
