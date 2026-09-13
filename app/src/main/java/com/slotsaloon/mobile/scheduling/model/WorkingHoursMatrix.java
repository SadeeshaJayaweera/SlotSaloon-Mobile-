package com.slotsaloon.mobile.scheduling.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class WorkingHoursMatrix implements Serializable {
    public static class DayShift implements Serializable {
        public int openHour;
        public int openMinute;
        public int closeHour;
        public int closeMinute;
        public int lunchStartHour;
        public int lunchEndHour;
        public boolean isClosed;

        public DayShift(int openHour, int openMinute, int closeHour, int closeMinute) {
            this.openHour = openHour;
            this.openMinute = openMinute;
            this.closeHour = closeHour;
            this.closeMinute = closeMinute;
            this.lunchStartHour = 13;
            this.lunchEndHour = 14;
            this.isClosed = false;
        }
    }

    public final Map<Integer, DayShift> weeklyShifts = new HashMap<>(); // Calendar.DAY_OF_WEEK -> DayShift

    public WorkingHoursMatrix() {
        for (int day = 1; day <= 7; day++) {
            weeklyShifts.put(day, new DayShift(9, 0, 19, 0)); // 9 AM to 7 PM default
        }
    }
}
