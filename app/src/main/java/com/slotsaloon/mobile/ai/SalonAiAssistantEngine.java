package com.slotsaloon.mobile.ai;

import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.util.List;
import java.util.Locale;

public class SalonAiAssistantEngine {

    public static String getAssistantResponse(String userPrompt) {
        String lower = userPrompt != null ? userPrompt.toLowerCase(Locale.US) : "";
        if (lower.contains("booking") || lower.contains("appointment") || lower.contains("slot")) {
            return "I can help book an appointment! We have open slots today with Senior Stylist Roshan for Hair Cuts and Balayage. Would you like to proceed to the Smart Booking Wizard?";
        } else if (lower.contains("color") || lower.contains("bleach") || lower.contains("dye") || lower.contains("patch")) {
            return "For chemical coloring or bleaching, our 48-Hour Patch Test protocol applies to ensure client scalp safety. Let me guide you through the digital health screening.";
        } else if (lower.contains("price") || lower.contains("lkr") || lower.contains("cost") || lower.contains("service")) {
            return "Our signature styling services start from LKR 2,500. Balayage & Treatments range between LKR 6,500 – LKR 12,000 depending on hair porosity and length.";
        } else {
            return "Hello! I am your SlotSaloon Concierge. Ask me anything about our treatments, stylist schedules, or booking your next appointment.";
        }
    }

    public static String getAssistantResponse(String userPrompt, SalonRepository repo) {
        if (repo == null) return getAssistantResponse(userPrompt);
        String lower = userPrompt != null ? userPrompt.toLowerCase(Locale.US) : "";
        Salon salon = repo.getSalon();
        String salonName = salon != null ? salon.name : "SlotSaloon";

        if (lower.contains("stylist") || lower.contains("staff") || lower.contains("team") || lower.contains("who")) {
            List<Staff> staff = repo.getStaffList();
            if (staff.isEmpty()) return "No stylists are currently listed. Add one from the Stylists screen!";
            StringBuilder sb = new StringBuilder("Our specialists at ").append(salonName).append(":\n");
            for (Staff s : staff) {
                sb.append("• ").append(s.name).append(" — ").append(s.roleTitle)
                        .append(String.format(Locale.US, " (★ %.1f)\n", s.rating));
            }
            return sb.toString().trim();
        }

        if (lower.contains("price") || lower.contains("lkr") || lower.contains("cost") || lower.contains("service") || lower.contains("menu")) {
            List<Service> services = repo.getServices();
            if (services.isEmpty()) return "Our service catalog is currently empty.";
            StringBuilder sb = new StringBuilder("Live Service Menu at ").append(salonName).append(":\n");
            for (Service svc : services) {
                sb.append("• ").append(svc.name).append(": ")
                        .append(CurrencyFormatter.formatLkr(svc.priceLkr))
                        .append(" (").append(svc.durationMinutes).append("m")
                        .append(svc.requiresPatchTest ? ", 48h patch test" : "")
                        .append(")\n");
            }
            return sb.toString().trim();
        }

        if (lower.contains("today") || lower.contains("revenue") || lower.contains("kpi") || lower.contains("status") || lower.contains("summary")) {
            return salonName + " Live Summary:\n" +
                    "• Active bookings: " + repo.getActiveBookingCount() + "\n" +
                    "• Completed bookings: " + repo.getCompletedBookingCount() + "\n" +
                    "• Projected revenue: " + CurrencyFormatter.formatLkr(repo.getTodayRevenue()) + "\n" +
                    "• Fees waived (Founding Partner): " + CurrencyFormatter.formatLkr(repo.getTotalWaivedFeesLkr());
        }

        if (lower.contains("booking") || lower.contains("appointment") || lower.contains("slot") || lower.contains("book")) {
            return "We currently have " + repo.getActiveBookingCount() + " active bookings and " +
                    repo.getStaffList().size() + " specialists available across our branches. Tap 'Book Now' above to open the 6-step Smart Booking Wizard!";
        }

        if (lower.contains("color") || lower.contains("bleach") || lower.contains("dye") || lower.contains("patch") || lower.contains("allergy")) {
            return "Clinical Safety Guideline:\nAll chemical coloring and bleaching services require a mandatory 48-hour skin patch test and a signed digital waiver during Step 5 of the Smart Booking Wizard. Clients with prior PPD or henna reactions are automatically flagged.";
        }

        return getAssistantResponse(userPrompt);
    }
}
