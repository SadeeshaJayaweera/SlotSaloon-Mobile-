package com.slotsaloon.mobile.concurrency;

import java.util.concurrent.ConcurrentHashMap;

public class DistributedHoldTimer {
    public static final long HOLD_DURATION_MS = 10L * 60L * 1000L; // 10 minutes

    public static class SlotHold {
        public final String slotKey;
        public final String customerId;
        public final long expiresAt;

        public SlotHold(String slotKey, String customerId, long expiresAt) {
            this.slotKey = slotKey;
            this.customerId = customerId;
            this.expiresAt = expiresAt;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    private final ConcurrentHashMap<String, SlotHold> mHolds = new ConcurrentHashMap<>();

    public synchronized boolean acquireHold(String slotKey, String customerId) {
        SlotHold existing = mHolds.get(slotKey);
        if (existing != null && !existing.isExpired()) {
            if (!existing.customerId.equals(customerId)) {
                return false; // Held by someone else
            }
        }
        mHolds.put(slotKey, new SlotHold(slotKey, customerId, System.currentTimeMillis() + HOLD_DURATION_MS));
        return true;
    }

    public synchronized void releaseHold(String slotKey, String customerId) {
        SlotHold existing = mHolds.get(slotKey);
        if (existing != null && existing.customerId.equals(customerId)) {
            mHolds.remove(slotKey);
        }
    }

    public boolean isHeld(String slotKey) {
        SlotHold existing = mHolds.get(slotKey);
        return existing != null && !existing.isExpired();
    }
}
