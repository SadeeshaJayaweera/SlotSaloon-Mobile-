package com.slotsaloon.mobile.data.repository;

import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DemoDataProvider provides out-of-the-box enterprise salon demonstration data
 * exactly matching the SlotSaloon desktop platform.
 */
public class DemoDataProvider {

    public static Salon getDemoSalon() {
        return new Salon(
                "sal_crown_01",
                "The Crown Saloon",
                "the-crown-saloon",
                "owner@thecrownsaloon.lk",
                "+94 11 234 5678",
                "#D97706",
                true
        );
    }

    public static List<Branch> getDemoBranches() {
        List<Branch> list = new ArrayList<>();
        list.add(new Branch(
                "br_colombo_01",
                "sal_crown_01",
                "Colombo Flagship Branch",
                "No. 42, Galle Road, Colombo 03, Sri Lanka",
                "+94 11 234 5678",
                "Asia/Colombo",
                30
        ));
        list.add(new Branch(
                "br_kandy_02",
                "sal_crown_01",
                "Kandy Royal Branch",
                "No. 18, Dalada Veediya, Kandy, Sri Lanka",
                "+94 81 223 4567",
                "Asia/Colombo",
                30
        ));
        return list;
    }

    public static List<Staff> getDemoStaff() {
        List<Staff> list = new ArrayList<>();
        Staff s1 = new Staff("st_01", "br_colombo_01", "Roshan Perera", "roshan@thecrownsaloon.lk", "+94 77 123 4567", "Master Senior Stylist", 4.9);
        s1.reviewsCount = 128;
        s1.commissionRate = 0.40;
        s1.specialtyServiceIds = Arrays.asList("svc_01", "svc_04");

        Staff s2 = new Staff("st_02", "br_colombo_01", "Dilani Fernando", "dilani@thecrownsaloon.lk", "+94 77 234 5678", "Master Colorist & Chemist", 4.8);
        s2.reviewsCount = 95;
        s2.commissionRate = 0.45;
        s2.specialtyServiceIds = Arrays.asList("svc_02", "svc_05");

        Staff s3 = new Staff("st_03", "br_colombo_01", "Kavinda Silva", "kavinda@thecrownsaloon.lk", "+94 77 345 6789", "Artistic Director", 5.0);
        s3.reviewsCount = 142;
        s3.commissionRate = 0.50;
        s3.specialtyServiceIds = Arrays.asList("svc_01", "svc_02", "svc_03");

        Staff s4 = new Staff("st_04", "br_colombo_01", "Anuki Jayasuriya", "anuki@thecrownsaloon.lk", "+94 77 456 7890", "Scalp & Therapy Specialist", 4.7);
        s4.reviewsCount = 64;
        s4.commissionRate = 0.35;
        s4.specialtyServiceIds = Arrays.asList("svc_03", "svc_04");

        list.add(s1);
        list.add(s2);
        list.add(s3);
        list.add(s4);
        return list;
    }

    public static List<Service> getDemoServices() {
        List<Service> list = new ArrayList<>();
        list.add(new Service("svc_01", "br_colombo_01", "Styling", "Signature Precision Fade & Beard Sculpt",
                "Tailored haircut, hot towel treatment, straight razor finish, and organic beard balm.", 45, 2500.00, false));

        list.add(new Service("svc_02", "br_colombo_01", "Coloring", "Balayage & Olaplex Bond Repair",
                "Hand-painted sun-kissed lightening with Olaplex molecular bond builder and custom gloss glaze.", 120, 8500.00, true));

        list.add(new Service("svc_03", "br_colombo_01", "Treatments", "Keratin Smooth Brazilian Therapy",
                "Deep restorative smoothing treatment eliminating frizz for up to 16 weeks.", 90, 7000.00, false));

        list.add(new Service("svc_04", "br_colombo_01", "Spa", "Botanical Scalp Detox & Blowout",
                "Exfoliating botanical clay mask, steam scalp therapy, relaxing neck massage, and bouncy blowout.", 60, 3500.00, false));

        list.add(new Service("svc_05", "br_colombo_01", "Coloring", "Full Platinum Bleach & Tone",
                "Global scalp-to-end lightening followed by custom icy or champagne toner. Strict 48h patch test required.", 150, 12000.00, true));

        return list;
    }

    public static List<Booking> getDemoBookings() {
        List<Booking> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        long hour = 3600L * 1000L;

        list.add(new Booking("bk_101", "br_colombo_01", "st_01", "svc_01", "Senaka Wickramasinghe", "senaka@gmail.com", "+94 71 889 0012",
                now - hour, now, AppointmentStatus.COMPLETED, 50.00, 2500.00));

        list.add(new Booking("bk_102", "br_colombo_01", "st_02", "svc_02", "Nadeesha Perera", "nadeesha.p@yahoo.com", "+94 77 554 3210",
                now + (hour / 2), now + (hour * 2) + (hour / 2), AppointmentStatus.CONFIRMED, 50.00, 8500.00));

        list.add(new Booking("bk_103", "br_colombo_01", "st_03", "svc_03", "Charith Jayawardena", "charith@outlook.com", "+94 70 123 9988",
                now + (hour * 3), now + (hour * 4) + (hour / 2), AppointmentStatus.CONFIRMED, 50.00, 7000.00));

        list.add(new Booking("bk_104", "br_colombo_01", "st_04", "svc_04", "Sanduni Madushani", "sanduni.m@gmail.com", "+94 76 667 8899",
                now + (hour * 5), now + (hour * 6), AppointmentStatus.CONFIRMED, 50.00, 3500.00));

        list.add(new Booking("bk_105", "br_colombo_01", "st_01", "svc_01", "Dinesh Gunasekara", "dinesh@gmail.com", "+94 72 334 5566",
                now + (hour * 6), now + (hour * 7), AppointmentStatus.PENDING, 50.00, 2500.00));

        return list;
    }
}
