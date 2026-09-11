package com.slotsaloon.mobile.security.ratelimit;

import java.util.LinkedList;
import java.util.Queue;

public class SlidingWindowRateLimiter {
    private final int mMaxRequests;
    private final long mWindowMillis;
    private final Queue<Long> mTimestamps = new LinkedList<>();

    public SlidingWindowRateLimiter(int maxRequests, long windowMillis) {
        mMaxRequests = maxRequests;
        mWindowMillis = windowMillis;
    }

    public synchronized boolean tryAcquire() {
        long now = System.currentTimeMillis();
        long windowStart = now - mWindowMillis;

        while (!mTimestamps.isEmpty() && mTimestamps.peek() <= windowStart) {
            mTimestamps.poll();
        }

        if (mTimestamps.size() < mMaxRequests) {
            mTimestamps.add(now);
            return true;
        }
        return false;
    }

    public synchronized int getRemainingCapacity() {
        long now = System.currentTimeMillis();
        long windowStart = now - mWindowMillis;

        while (!mTimestamps.isEmpty() && mTimestamps.peek() <= windowStart) {
            mTimestamps.poll();
        }
        return Math.max(0, mMaxRequests - mTimestamps.size());
    }
}
