package com.slotsaloon.mobile.resilience;

public class CircuitBreaker {
    public enum State { CLOSED, OPEN, HALF_OPEN }

    private final int mFailureThreshold;
    private final long mCooldownMillis;
    private State mState = State.CLOSED;
    private int mConsecutiveFailures = 0;
    private long mLastStateChangeTimestamp = System.currentTimeMillis();

    public CircuitBreaker(int failureThreshold, long cooldownMillis) {
        mFailureThreshold = failureThreshold;
        mCooldownMillis = cooldownMillis;
    }

    public synchronized boolean canExecute() {
        if (mState == State.CLOSED) return true;
        if (mState == State.OPEN) {
            if (System.currentTimeMillis() - mLastStateChangeTimestamp > mCooldownMillis) {
                mState = State.HALF_OPEN;
                return true;
            }
            return false;
        }
        return true; // HALF_OPEN allows trial execution
    }

    public synchronized void recordSuccess() {
        mConsecutiveFailures = 0;
        mState = State.CLOSED;
    }

    public synchronized void recordFailure() {
        mConsecutiveFailures++;
        if (mConsecutiveFailures >= mFailureThreshold) {
            mState = State.OPEN;
            mLastStateChangeTimestamp = System.currentTimeMillis();
        }
    }

    public State getState() { return mState; }
}
