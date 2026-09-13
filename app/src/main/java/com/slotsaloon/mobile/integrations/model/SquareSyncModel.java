package com.slotsaloon.mobile.integrations.model;

import java.io.Serializable;

public class SquareSyncModel implements Serializable {
    public String squareBookingId;
    public String customerId;
    public String teamMemberId;
    public String startAtIso;
    public int version;
    public String status;
}
