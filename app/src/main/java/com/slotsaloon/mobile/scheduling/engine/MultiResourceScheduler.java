package com.slotsaloon.mobile.scheduling.engine;

import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.util.ArrayList;
import java.util.List;

public class MultiResourceScheduler {

    public static List<TimeSlot> calculateAvailableSlots(
            long dayStartMillis,
            long dayEndMillis,
            int durationMinutes,
            List<Booking> existingBookings,
            int totalChairsCount) {

        List<TimeSlot> available = new ArrayList<>();
        long slotStepMillis = Math.max(15, durationMinutes) * 60L * 1000L;

        for (long time = dayStartMillis; time + slotStepMillis <= dayEndMillis; time += slotStepMillis) {
            long slotStart = time;
            long slotEnd = time + slotStepMillis;

            int overlappingBookings = 0;
            if (existingBookings != null) {
                for (Booking b : existingBookings) {
                    if (b.status == AppointmentStatus.CANCELLED) {
                        continue;
                    }
                    if (slotStart < b.endTimeMillis && slotEnd > b.startTimeMillis) {
                        overlappingBookings++;
                    }
                }
            }

            if (overlappingBookings < totalChairsCount) {
                TimeSlot slot = new TimeSlot(slotStart, slotEnd, true);
                available.add(slot);
            }
        }
        return available;
    }
}
