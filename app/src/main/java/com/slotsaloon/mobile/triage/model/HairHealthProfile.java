package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;
import java.util.List;

public class HairHealthProfile implements Serializable {
    public String customerId;
    public String hairTexture; // FINE, MEDIUM, COARSE
    public String porosity; // LOW, NORMAL, HIGH
    public String elasticity; // POOR, NORMAL, EXCELLENT
    public String scalpCondition; // HEALTHY, DRY, OILY, SENSITIVE
    public List<String> previousChemicalTreatments;
    public long lastUpdated;

    public HairHealthProfile() {}

    public HairHealthProfile(String customerId, String hairTexture, String porosity, String elasticity, String scalpCondition) {
        this.customerId = customerId;
        this.hairTexture = hairTexture;
        this.porosity = porosity;
        this.elasticity = elasticity;
        this.scalpCondition = scalpCondition;
        this.lastUpdated = System.currentTimeMillis();
    }
}
