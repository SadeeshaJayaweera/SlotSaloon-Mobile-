package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class TriageSession implements Serializable {
    public String sessionId;
    public String customerId;
    public String serviceId;
    public Map<String, String> answers = new HashMap<>();
    public int totalRiskScore;
    public boolean patchTestRequired;
    public boolean contraindicationFound;
    public String disqualificationReason;
    public boolean isWaiverSigned;
    public long startedAt;
    public long completedAt;

    public TriageSession(String sessionId, String customerId, String serviceId) {
        this.sessionId = sessionId;
        this.customerId = customerId;
        this.serviceId = serviceId;
        this.startedAt = System.currentTimeMillis();
    }
}
