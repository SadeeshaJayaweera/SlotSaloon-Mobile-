package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class Service implements Serializable {
    public String id;
    public String branchId;
    public String category;
    public String name;
    public String description;
    public int durationMinutes;
    public double priceLkr;
    public boolean requiresPatchTest;
    public boolean isActive;

    public Service() {}

    public Service(String id, String branchId, String category, String name, String description, int durationMinutes, double priceLkr, boolean requiresPatchTest) {
        this.id = id;
        this.branchId = branchId;
        this.category = category;
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.priceLkr = priceLkr;
        this.requiresPatchTest = requiresPatchTest;
        this.isActive = true;
    }
}
