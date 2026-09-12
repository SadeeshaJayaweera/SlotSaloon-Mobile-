package com.slotsaloon.mobile.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "triage_responses")
public class TriageResponseEntity {
    @PrimaryKey
    @NonNull
    public String responseId;
    public String customerId;
    public String serviceId;
    public String answersJson;
    public int riskScore;
    public boolean patchTestPassed;
    public boolean isWaiverSigned;
    public long recordedAt;

    public TriageResponseEntity(@NonNull String responseId, String customerId, String serviceId,
                                String answersJson, int riskScore, boolean patchTestPassed,
                                boolean isWaiverSigned, long recordedAt) {
        this.responseId = responseId;
        this.customerId = customerId;
        this.serviceId = serviceId;
        this.answersJson = answersJson;
        this.riskScore = riskScore;
        this.patchTestPassed = patchTestPassed;
        this.isWaiverSigned = isWaiverSigned;
        this.recordedAt = recordedAt;
    }
}
