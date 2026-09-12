package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;
import java.util.List;

public class TriageOption implements Serializable {
    public String id;
    public String label;
    public String value;
    public int riskScore;
    public boolean triggersPatchTest;
    public boolean triggersContraindication;
    public List<String> contraindicationTags;

    public TriageOption() {}

    public TriageOption(String id, String label, String value, int riskScore, boolean triggersPatchTest) {
        this.id = id;
        this.label = label;
        this.value = value;
        this.riskScore = riskScore;
        this.triggersPatchTest = triggersPatchTest;
    }
}
