package com.slotsaloon.mobile.security;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.security.ratelimit.SlidingWindowRateLimiter;

public class RateLimiterTest {

    @Test
    public void testSlidingWindowRateLimitEnforcement() {
        // 5 requests per 1000ms window
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(5, 1000);

        for (int i = 0; i < 5; i++) {
            assertTrue("Request " + i + " should succeed", limiter.tryAcquire());
        }

        // 6th request within window must be rejected
        assertFalse("6th request must be throttled", limiter.tryAcquire());
        assertEquals(0, limiter.getRemainingCapacity());
    }
}
