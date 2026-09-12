package com.slotsaloon.mobile.triage.engine;

import com.slotsaloon.mobile.triage.model.HairHealthProfile;

public class TreatmentCompatibilityMatrix {
    public static boolean isChemicalTreatmentSafe(HairHealthProfile profile, String serviceCategory) {
        if (profile == null) return true;
        if ("BLEACH_LIGHTENING".equalsIgnoreCase(serviceCategory)) {
            if ("POOR".equalsIgnoreCase(profile.elasticity) && "HIGH".equalsIgnoreCase(profile.porosity)) {
                return false; // Extreme breakage risk
            }
        }
        return true;
    }
}
