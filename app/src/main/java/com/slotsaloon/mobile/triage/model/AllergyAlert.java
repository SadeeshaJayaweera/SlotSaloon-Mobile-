package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;

public class AllergyAlert implements Serializable {
    public String allergenId;
    public String allergenName;
    public String severity; // MILD, MODERATE, CRITICAL
    public String description;
    public boolean requiresImmediateDisqualification;

    public AllergyAlert() {}

    public AllergyAlert(String allergenId, String allergenName, String severity, String description, boolean requiresImmediateDisqualification) {
        this.allergenId = allergenId;
        this.allergenName = allergenName;
        this.severity = severity;
        this.description = description;
        this.requiresImmediateDisqualification = requiresImmediateDisqualification;
    }
}
