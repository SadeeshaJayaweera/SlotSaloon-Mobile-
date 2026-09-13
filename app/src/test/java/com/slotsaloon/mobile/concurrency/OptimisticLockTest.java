package com.slotsaloon.mobile.concurrency;

import static org.junit.Assert.*;
import org.junit.Test;

public class OptimisticLockTest {
    @Test
    public void testOptimisticLockVersionConflict() {
        OptimisticLockManager lockMgr = new OptimisticLockManager();
        long v1 = lockMgr.getVersion("booking_100");
        assertTrue(lockMgr.tryUpdate("booking_100", v1));
        // Using stale v1 should fail
        assertFalse(lockMgr.tryUpdate("booking_100", v1));
    }
}
