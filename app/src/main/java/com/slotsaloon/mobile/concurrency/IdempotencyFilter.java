package com.slotsaloon.mobile.concurrency;

import java.util.concurrent.ConcurrentHashMap;

public class IdempotencyFilter {
    private final ConcurrentHashMap<String, Long> mProcessedKeys = new ConcurrentHashMap<>();
    private static final long RETENTION_MS = 24L * 3600L * 1000L; // 24 hours

    public synchronized boolean hasProcessed(String idempotencyKey) {
        Long timestamp = mProcessedKeys.get(idempotencyKey);
        if (timestamp != null) {
            if (System.currentTimeMillis() - timestamp < RETENTION_MS) {
                return true;
            }
            mProcessedKeys.remove(idempotencyKey);
        }
        return false;
    }

    public synchronized void markProcessed(String idempotencyKey) {
        mProcessedKeys.put(idempotencyKey, System.currentTimeMillis());
    }
}
