package com.slotsaloon.mobile.ai;

public class SalonAiAssistantEngine {
    public static String getAssistantResponse(String userPrompt) {
        String lower = userPrompt.toLowerCase();
        if (lower.contains("booking") || lower.contains("appointment") || lower.contains("slot")) {
            return "I can help book an appointment! We have open slots today with Senior Stylist Roshan for Hair Cuts and Balayage. Would you like to proceed to the Smart Booking Wizard?";
        } else if (lower.contains("color") || lower.contains("bleach") || lower.contains("dye")) {
            return "For chemical coloring or bleaching, our 48-Hour Patch Test protocol applies to ensure client scalp safety. Let me guide you through the digital health screening.";
        } else if (lower.contains("price") || lower.contains("lkr") || lower.contains("cost")) {
            return "Our signature styling services start from LKR 2,500. Balayage & Treatments range between LKR 6,500 – LKR 12,000 depending on hair porosity and length.";
        } else {
            return "Hello! I am your SlotSaloon Concierge. Ask me anything about our treatments, stylist schedules, or booking your next appointment.";
        }
    }
}
