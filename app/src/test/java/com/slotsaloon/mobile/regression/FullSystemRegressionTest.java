package com.slotsaloon.mobile.regression;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.scheduling.engine.MultiResourceScheduler;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import com.slotsaloon.mobile.security.audit.Sha256Hasher;
import com.slotsaloon.mobile.triage.engine.PatchTestValidator;
import java.util.Collections;
import java.util.List;

public class FullSystemRegressionTest {

    @Test
    public void testFullEnterprisePipeline() {
        // 1. Security & Hashing
        String hash = Sha256Hasher.hash("SlotSaloon-Full-Enterprise-Test");
        assertEquals(64, hash.length());

        // 2. Patch Test Validity
        long now = System.currentTimeMillis();
        assertTrue(PatchTestValidator.isPatchTestValid(now - 3600000));

        // 3. Scheduling
        List<TimeSlot> slots = MultiResourceScheduler.calculateAvailableSlots(
                now, now + 7200000, 30, Collections.emptyList(), 3);
        assertEquals(4, slots.size());
    }
}
