package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class Branch implements Serializable {
    public String id;
    public String salonId;
    public String name;
    public String address;
    public String phone;
    public String timezone;
    public int slotDurationMinutes;
    public boolean isActive;

    public Branch() {}

    public Branch(String id, String salonId, String name, String address, String phone, String timezone, int slotDurationMinutes) {
        this.id = id;
        this.salonId = salonId;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.timezone = timezone;
        this.slotDurationMinutes = slotDurationMinutes;
        this.isActive = true;
    }
}
