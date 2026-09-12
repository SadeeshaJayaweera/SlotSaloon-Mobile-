package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;

public class DigitalWaiver implements Serializable {
    public String waiverId;
    public String customerId;
    public String bookingId;
    public String termsContent;
    public String signatureBase64;
    public String signatureSha256;
    public String signerIpAddress;
    public long signedTimestamp;

    public DigitalWaiver() {}

    public DigitalWaiver(String waiverId, String customerId, String bookingId,
                         String termsContent, String signatureBase64, String signatureSha256) {
        this.waiverId = waiverId;
        this.customerId = customerId;
        this.bookingId = bookingId;
        this.termsContent = termsContent;
        this.signatureBase64 = signatureBase64;
        this.signatureSha256 = signatureSha256;
        this.signedTimestamp = System.currentTimeMillis();
    }
}
