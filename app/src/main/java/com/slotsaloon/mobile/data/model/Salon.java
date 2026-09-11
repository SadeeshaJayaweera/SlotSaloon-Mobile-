package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class Salon implements Serializable {
    public String id;
    public String name;
    public String slug;
    public String ownerEmail;
    public String phone;
    public String primaryColor;
    public String logoUrl;
    public boolean isFoundingSalon;
    public long createdAt;

    public Salon() {}

    public Salon(String id, String name, String slug, String ownerEmail, String phone, String primaryColor, boolean isFoundingSalon) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.ownerEmail = ownerEmail;
        this.phone = phone;
        this.primaryColor = primaryColor;
        this.isFoundingSalon = isFoundingSalon;
        this.createdAt = System.currentTimeMillis();
    }
}
