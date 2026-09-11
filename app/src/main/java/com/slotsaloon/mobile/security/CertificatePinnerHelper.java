package com.slotsaloon.mobile.security;

import okhttp3.CertificatePinner;

public class CertificatePinnerHelper {
    public static CertificatePinner createCertificatePinner() {
        return new CertificatePinner.Builder()
                .add("api.slotsaloon.com", "sha256/WoiWRyIOVNa9ihaBciRSC7XHjliYS9VwUGOIud4PB18=")
                .add("api.slotsaloon.com", "sha256/k20OWoGSfyYFOvUQs0UsvjwvTNek3SrO0T3UoUypaoA=")
                .build();
    }
}
