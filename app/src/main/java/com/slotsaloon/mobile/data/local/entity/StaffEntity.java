package com.slotsaloon.mobile.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "staff")
public class StaffEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String branchId;
    public String name;
    public String email;
    public String phone;
    public String roleTitle;
    public double rating;
    public boolean isActive;

    public StaffEntity(@NonNull String id, String branchId, String name, String email, String phone, String roleTitle, double rating, boolean isActive) {
        this.id = id;
        this.branchId = branchId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.roleTitle = roleTitle;
        this.rating = rating;
        this.isActive = isActive;
    }
}
