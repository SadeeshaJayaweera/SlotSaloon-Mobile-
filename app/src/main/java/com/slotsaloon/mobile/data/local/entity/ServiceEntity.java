package com.slotsaloon.mobile.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "services")
public class ServiceEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String branchId;
    public String category;
    public String name;
    public String description;
    public int durationMinutes;
    public double priceLkr;
    public boolean requiresPatchTest;
    public boolean isActive;

    public ServiceEntity(@NonNull String id, String branchId, String category, String name,
                         String description, int durationMinutes, double priceLkr,
                         boolean requiresPatchTest, boolean isActive) {
        this.id = id;
        this.branchId = branchId;
        this.category = category;
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.priceLkr = priceLkr;
        this.requiresPatchTest = requiresPatchTest;
        this.isActive = isActive;
    }
}
