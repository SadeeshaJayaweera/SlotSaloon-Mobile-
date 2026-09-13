package com.slotsaloon.mobile.scheduling.engine;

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
        long slotStepMillis = durationMinutes * 60L * 1000L;

        for (long time = dayStartMillis; time + slotStepMillis <= dayEndMillis; time += slotStepMillis) {
            long slotStart = time;
            long slotEnd = time + slotStepMillis;

            int overlappingBookings = 0;
            for (Booking b : existingBookings) {
                if (slotStart < b.endTimeMillis && slotEnd > b.startTimeMillis) {
                    overlappingBookings++;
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
