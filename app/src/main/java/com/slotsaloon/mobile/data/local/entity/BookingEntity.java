package com.slotsaloon.mobile.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bookings")
public class BookingEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String branchId;
    public String staffId;
    public String serviceId;
    public String customerName;
    public String customerEmail;
    public String customerPhone;
    public long startTimeMillis;
    public long endTimeMillis;
    public String status;
    public double platformFeeLkr;
    public double servicePriceLkr;
    public boolean isSynced;
    public long updatedAt;

    public BookingEntity(@NonNull String id, String branchId, String staffId, String serviceId,
                         String customerName, String customerEmail, String customerPhone,
                         long startTimeMillis, long endTimeMillis, String status,
                         double platformFeeLkr, double servicePriceLkr, boolean isSynced, long updatedAt) {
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
        this.isSynced = isSynced;
        this.updatedAt = updatedAt;
    }
}
