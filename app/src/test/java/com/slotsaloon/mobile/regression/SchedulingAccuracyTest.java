package com.slotsaloon.mobile.regression;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.scheduling.engine.MultiResourceScheduler;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.util.ArrayList;
import java.util.List;

public class SchedulingAccuracyTest {

    @Test
    public void testHeavyLoadBookingSlots() {
        long start = 1789100000000L;
        long end = start + (10 * 3600 * 1000L); // 10 hours
        List<Booking> bookings = new ArrayList<>();

        for (int i = 0; i < 15; i++) {
            bookings.add(new Booking("b" + i, "br1", "st" + (i % 3), "svc1", "Client " + i, "c@c.com", "077", start + (i * 1800000), start + ((i + 1) * 1800000), AppointmentStatus.CONFIRMED, 50, 3000));
        }

        List<TimeSlot> slots = MultiResourceScheduler.calculateAvailableSlots(start, end, 30, bookings, 4);
        assertNotNull(slots);
        assertTrue(slots.size() > 0);
    }
}
