package com.slotsaloon.mobile.triage.engine;

import com.slotsaloon.mobile.triage.model.TriageSession;
import java.util.ArrayList;
import java.util.List;

public class ContraindicationDetector {
    public static class TriageResult {
        public final boolean isAllowed;
        public final boolean patchTestRequired;
        public final List<String> warnings = new ArrayList<>();
        public final List<String> contraindications = new ArrayList<>();

        public TriageResult(boolean isAllowed, boolean patchTestRequired) {
            this.isAllowed = isAllowed;
            this.patchTestRequired = patchTestRequired;
        }
    }

    public static TriageResult evaluateSession(TriageSession session) {
        TriageResult result = new TriageResult(true, false);

        for (String key : session.answers.keySet()) {
            String val = session.answers.get(key);
            if (val == null) continue;

            // Chemical clash detection: PPD / Hair dye allergy
            if (val.equalsIgnoreCase("PPD_ALLERGY") || val.equalsIgnoreCase("SEVERE_DERMATITIS")) {
                result.contraindications.add("Client has severe dermatitis or PPD sensitivity. Chemical dye contraindicated.");
                session.contraindicationFound = true;
                session.disqualificationReason = "Contraindication: severe chemical sensitivity detected.";
            }

            // Patch test requirement trigger
            if (val.equalsIgnoreCase("FIRST_TIME_COLOR") || val.equalsIgnoreCase("NEW_BLEACH_CLIENT")) {
                session.patchTestRequired = true;
            }
        }

        if (session.contraindicationFound) {
            return new TriageResult(false, session.patchTestRequired);
        }
        return new TriageResult(true, session.patchTestRequired);
    }
}
