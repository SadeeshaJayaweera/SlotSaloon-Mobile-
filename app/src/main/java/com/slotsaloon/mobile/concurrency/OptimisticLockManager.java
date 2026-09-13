package com.slotsaloon.mobile.concurrency;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class OptimisticLockManager {
    private final ConcurrentHashMap<String, AtomicLong> mEntityVersions = new ConcurrentHashMap<>();

    public long getVersion(String entityId) {
        return mEntityVersions.computeIfAbsent(entityId, k -> new AtomicLong(1)).get();
    }

    public synchronized boolean tryUpdate(String entityId, long expectedVersion) {
        AtomicLong current = mEntityVersions.computeIfAbsent(entityId, k -> new AtomicLong(1));
        if (current.get() == expectedVersion) {
            current.incrementAndGet();
            return true;
        }
        return false;
    }
}
