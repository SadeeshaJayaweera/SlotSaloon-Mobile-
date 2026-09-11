package com.slotsaloon.mobile.security.ratelimit;

public class TokenBucket {
    private final double mCapacity;
    private final double mRefillTokensPerSecond;
    private double mCurrentTokens;
    private long mLastRefillTimestamp;

    public TokenBucket(double capacity, double refillTokensPerSecond) {
        mCapacity = capacity;
        mRefillTokensPerSecond = refillTokensPerSecond;
        mCurrentTokens = capacity;
        mLastRefillTimestamp = System.currentTimeMillis();
    }

    private void refill() {
        long now = System.currentTimeMillis();
        double elapsedSeconds = (now - mLastRefillTimestamp) / 1000.0;
        mCurrentTokens = Math.min(mCapacity, mCurrentTokens + elapsedSeconds * mRefillTokensPerSecond);
        mLastRefillTimestamp = now;
    }

    public synchronized boolean consume(double tokens) {
        refill();
        if (mCurrentTokens >= tokens) {
            mCurrentTokens -= tokens;
            return true;
        }
        return false;
    }
}
