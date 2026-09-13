package com.slotsaloon.mobile.scheduling.engine;

import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.util.ArrayList;
import java.util.List;

public class OrphanSlotPreventer {
    public static final long MINIMUM_USABLE_GAP_MS = 30L * 60L * 1000L; // 30 minutes

    public static List<TimeSlot> filterOrphanSlots(List<TimeSlot> rawSlots, long dayStart, long dayEnd) {
        List<TimeSlot> filtered = new ArrayList<>();

        for (TimeSlot slot : rawSlots) {
            long gapBefore = slot.startMillis - dayStart;
            long gapAfter = dayEnd - slot.endMillis;

            // Reject if choosing this slot leaves an orphan dead fragment (< 30 min)
            if (gapBefore > 0 && gapBefore < MINIMUM_USABLE_GAP_MS) {
                continue;
            }
            if (gapAfter > 0 && gapAfter < MINIMUM_USABLE_GAP_MS) {
                continue;
            }
            filtered.add(slot);
        }
        return filtered;
    }
}
