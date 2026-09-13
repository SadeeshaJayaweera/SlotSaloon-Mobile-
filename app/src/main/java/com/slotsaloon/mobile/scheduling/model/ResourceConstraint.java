package com.slotsaloon.mobile.scheduling.model;

import java.io.Serializable;

public class ResourceConstraint implements Serializable {
    public String serviceId;
    public boolean requiresStylist;
    public boolean requiresChair;
    public boolean requiresSpecialEquipment;
    public String equipmentCategory;
    public int setupBufferMinutes;
    public int teardownBufferMinutes;

    public ResourceConstraint(String serviceId, boolean requiresStylist, boolean requiresChair,
                              boolean requiresSpecialEquipment, String equipmentCategory) {
        this.serviceId = serviceId;
        this.requiresStylist = requiresStylist;
        this.requiresChair = requiresChair;
        this.requiresSpecialEquipment = requiresSpecialEquipment;
        this.equipmentCategory = equipmentCategory;
        this.setupBufferMinutes = 5;
        this.teardownBufferMinutes = 10;
    }
}
