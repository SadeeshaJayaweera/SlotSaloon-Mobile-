package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class AddOnService implements Serializable {
    public final String id;
    public final String name;
    public final String description;
    public final double priceLkr;
    public final int durationMinutes;
    public boolean isSelected;

    public AddOnService(String id, String name, String description, double priceLkr, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.priceLkr = priceLkr;
        this.durationMinutes = durationMinutes;
        this.isSelected = false;
    }
}
