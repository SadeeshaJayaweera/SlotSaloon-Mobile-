package com.slotsaloon.mobile.scheduling.model;

import java.io.Serializable;

public class TimeSlot implements Serializable {
    public long startMillis;
    public long endMillis;
    public boolean isAvailable;
    public String staffId;
    public String chairId;
    public String equipmentId;
    public boolean isHoldLocked;

    public TimeSlot(long startMillis, long endMillis, boolean isAvailable) {
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.isAvailable = isAvailable;
    }
}
