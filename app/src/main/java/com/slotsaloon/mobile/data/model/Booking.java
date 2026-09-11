package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class Booking implements Serializable {
    public String id;
    public String branchId;
    public String staffId;
    public String serviceId;
    public String customerName;
    public String customerEmail;
    public String customerPhone;
    public long startTimeMillis;
    public long endTimeMillis;
    public AppointmentStatus status;
    public String googleCalendarEventId;
    public double platformFeeLkr;
    public double servicePriceLkr;
    public boolean isDepositPaid;
    public long createdAt;

    public Booking() {}

    public Booking(String id, String branchId, String staffId, String serviceId,
                   String customerName, String customerEmail, String customerPhone,
                   long startTimeMillis, long endTimeMillis, AppointmentStatus status,
                   double platformFeeLkr, double servicePriceLkr) {
        this.id = id;
        this.branchId = branchId;
        this.staffId = staffId;
        this.serviceId = serviceId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.startTimeMillis = startTimeMillis;
        this.endTimeMillis = endTimeMillis;
        this.status = status;
        this.platformFeeLkr = platformFeeLkr;
        this.servicePriceLkr = servicePriceLkr;
        this.createdAt = System.currentTimeMillis();
    }
}
