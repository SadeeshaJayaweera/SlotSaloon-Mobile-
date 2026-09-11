package com.slotsaloon.mobile.data.model;

import java.io.Serializable;
import java.util.List;

public class Staff implements Serializable {
    public String id;
    public String branchId;
    public String name;
    public String email;
    public String phone;
    public String roleTitle;
    public double rating;
    public int reviewsCount;
    public double commissionRate;
    public List<String> specialtyServiceIds;
    public boolean isActive;

    public Staff() {}

    public Staff(String id, String branchId, String name, String email, String phone, String roleTitle, double rating) {
        this.id = id;
        this.branchId = branchId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.roleTitle = roleTitle;
        this.rating = rating;
        this.isActive = true;
    }
}
