package com.slotsaloon.mobile.security.crypto;

public class KeyMetadata {
    public final String keyAlias;
    public final int version;
    public final long createdAt;
    public final long expiresAt;
    public final boolean isHardwareBacked;

    public KeyMetadata(String keyAlias, int version, long createdAt, long expiresAt, boolean isHardwareBacked) {
        this.keyAlias = keyAlias;
        this.version = version;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.isHardwareBacked = isHardwareBacked;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
