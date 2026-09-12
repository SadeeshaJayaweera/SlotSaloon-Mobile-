package com.slotsaloon.mobile.triage;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.triage.engine.PatchTestValidator;

public class PatchTestValidatorTest {

    @Test
    public void testPatchTestValidityWindow() {
        long now = System.currentTimeMillis();

        // 24 hours ago - valid
        long twentyFourHoursAgo = now - (24L * 3600L * 1000L);
        assertTrue(PatchTestValidator.isPatchTestValid(twentyFourHoursAgo));

        // 50 hours ago - expired
        long fiftyHoursAgo = now - (50L * 3600L * 1000L);
        assertFalse(PatchTestValidator.isPatchTestValid(fiftyHoursAgo));
    }
}
