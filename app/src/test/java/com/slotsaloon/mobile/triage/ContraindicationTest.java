package com.slotsaloon.mobile.triage;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.triage.engine.ContraindicationDetector;
import com.slotsaloon.mobile.triage.model.TriageSession;

public class ContraindicationTest {

    @Test
    public void testPpdContraindicationDisqualifiesSession() {
        TriageSession session = new TriageSession("s2", "cust2", "color_balayage");
        session.answers.put("skin_condition", "PPD_ALLERGY");

        ContraindicationDetector.TriageResult result = ContraindicationDetector.evaluateSession(session);
        assertFalse("PPD allergy must disqualify booking", result.isAllowed);
        assertTrue(session.contraindicationFound);
        assertNotNull(session.disqualificationReason);
    }
}
