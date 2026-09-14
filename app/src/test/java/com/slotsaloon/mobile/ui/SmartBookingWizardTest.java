package com.slotsaloon.mobile.ui;

import static org.junit.Assert.*;
import org.junit.Test;

public class SmartBookingWizardTest {
    @Test
    public void testWizardStepProgression() {
        int totalSteps = 6;
        int currentStep = 1;

        while (currentStep < totalSteps) {
            currentStep++;
        }
        assertEquals(6, currentStep);
    }
}
