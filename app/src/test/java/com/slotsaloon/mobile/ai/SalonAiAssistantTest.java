package com.slotsaloon.mobile.ai;

import static org.junit.Assert.*;
import org.junit.Test;

public class SalonAiAssistantTest {
    @Test
    public void testAiResponseOnBookingQuery() {
        String query = "I want to make an appointment for haircut";
        String response = SalonAiAssistantEngine.getAssistantResponse(query);
        assertTrue(response.contains("book"));
    }

    @Test
    public void testAiResponseOnPatchTestQuery() {
        String query = "Do I need a patch test before coloring?";
        String response = SalonAiAssistantEngine.getAssistantResponse(query);
        assertTrue(response.contains("48-Hour Patch Test"));
    }
}
