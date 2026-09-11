package com.slotsaloon.mobile.data.model;

import java.io.Serializable;

public class BillingLedgerEntry implements Serializable {
    public String id;
    public String salonId;
    public String bookingId;
    public double amountLkr;
    public boolean isExempt;
    public String exemptReason;
    public long createdAt;

    public BillingLedgerEntry() {}

    public BillingLedgerEntry(String id, String salonId, String bookingId, double amountLkr, boolean isExempt, String exemptReason) {
        this.id = id;
        this.salonId = salonId;
        this.bookingId = bookingId;
        this.amountLkr = amountLkr;
        this.isExempt = isExempt;
        this.exemptReason = exemptReason;
        this.createdAt = System.currentTimeMillis();
    }
}
