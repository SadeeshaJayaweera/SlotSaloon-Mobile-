package com.slotsaloon.mobile.security.audit;

import java.io.Serializable;

public class AuditLogEntry implements Serializable {
    public final long index;
    public final long timestamp;
    public final String action;
    public final String actorId;
    public final String resourceId;
    public final String details;
    public final String previousHash;
    public final String currentHash;

    public AuditLogEntry(long index, long timestamp, String action,
                         String actorId, String resourceId, String details,
                         String previousHash) {
        this.index = index;
        this.timestamp = timestamp;
        this.action = action;
        this.actorId = actorId;
        this.resourceId = resourceId;
        this.details = details;
        this.previousHash = previousHash;
        this.currentHash = calculateHash();
    }

    public AuditLogEntry(long index, long timestamp, String action,
                         String actorId, String resourceId, String details,
                         String previousHash, String currentHash) {
        this.index = index;
        this.timestamp = timestamp;
        this.action = action;
        this.actorId = actorId;
        this.resourceId = resourceId;
        this.details = details;
        this.previousHash = previousHash;
        this.currentHash = currentHash;
    }

    public String calculateHash() {
        String data = index + ":" + timestamp + ":" + action + ":" + actorId + ":" +
                resourceId + ":" + details + ":" + previousHash;
        return Sha256Hasher.hash(data);
    }
}
