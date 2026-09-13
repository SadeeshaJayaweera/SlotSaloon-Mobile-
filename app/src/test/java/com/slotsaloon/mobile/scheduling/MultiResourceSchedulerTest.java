package com.slotsaloon.mobile.scheduling;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.scheduling.engine.MultiResourceScheduler;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.util.ArrayList;
import java.util.List;

public class MultiResourceSchedulerTest {

    @Test
    public void testAvailableSlotCalculationWithChairsConstraint() {
        long dayStart = 1789110000000L;
        long dayEnd = dayStart + (4 * 3600 * 1000); // 4 hours
        int durationMinutes = 60;
        int totalChairs = 2;

        List<Booking> bookings = new ArrayList<>();
        // Slot 1 is booked by 2 clients (consuming all 2 chairs)
        bookings.add(new Booking("b1", "br1", "st1", "svc1", "Alice", "a@a.com", "077", dayStart, dayStart + 3600000, AppointmentStatus.CONFIRMED, 50, 2500));
        bookings.add(new Booking("b2", "br1", "st2", "svc2", "Bob", "b@b.com", "078", dayStart, dayStart + 3600000, AppointmentStatus.CONFIRMED, 50, 3000));

        List<TimeSlot> available = MultiResourceScheduler.calculateAvailableSlots(
                dayStart, dayEnd, durationMinutes, bookings, totalChairs);

        // First hour must be unavailable; remaining 3 hours must be available
        assertEquals(3, available.size());
        assertEquals(dayStart + 3600000, available.get(0).startMillis);
    }
}
