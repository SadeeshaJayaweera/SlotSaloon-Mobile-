package com.slotsaloon.mobile.resilience;

import static org.junit.Assert.*;
import org.junit.Test;

public class CircuitBreakerTest {
    @Test
    public void testCircuitTripsAfterThresholdFailures() {
        CircuitBreaker cb = new CircuitBreaker(3, 500);
        assertTrue(cb.canExecute());

        cb.recordFailure();
        cb.recordFailure();
        assertEquals(CircuitBreaker.State.CLOSED, cb.getState());

        cb.recordFailure(); // 3rd failure trips the breaker
        assertEquals(CircuitBreaker.State.OPEN, cb.getState());
        assertFalse(cb.canExecute());
    }
}
