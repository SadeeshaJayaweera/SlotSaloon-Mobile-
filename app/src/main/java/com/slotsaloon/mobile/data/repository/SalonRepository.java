package com.slotsaloon.mobile.data.repository;

import android.content.Context;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.BillingLedgerEntry;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SalonRepository — Central repository coordinating salon data operations,
 * local caching, and synchronization.
 */
public class SalonRepository {
    private static SalonRepository sInstance;

    private final Salon mSalon;
    private final List<Branch> mBranches;
    private final List<Staff> mStaffList;
    private final List<Service> mServices;
    private final List<Booking> mBookings;
    private final List<BillingLedgerEntry> mLedgerEntries;

    private SalonRepository(Context context) {
        mSalon = DemoDataProvider.getDemoSalon();
        mBranches = new CopyOnWriteArrayList<>(DemoDataProvider.getDemoBranches());
        mStaffList = new CopyOnWriteArrayList<>(DemoDataProvider.getDemoStaff());
        mServices = new CopyOnWriteArrayList<>(DemoDataProvider.getDemoServices());
        mBookings = new CopyOnWriteArrayList<>(DemoDataProvider.getDemoBookings());
        mLedgerEntries = new CopyOnWriteArrayList<>();

        // Initialize ledger entries from bookings
        for (Booking b : mBookings) {
            mLedgerEntries.add(new BillingLedgerEntry(
                    "led_" + b.id,
                    mSalon.id,
                    b.id,
                    b.platformFeeLkr,
                    mSalon.isFoundingSalon,
                    mSalon.isFoundingSalon ? "Founding Salon Tier Waiver" : null
            ));
        }
    }

    public static synchronized SalonRepository getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new SalonRepository(context.getApplicationContext());
        }
        return sInstance;
    }

    public Salon getSalon() {
        return mSalon;
    }

    public List<Branch> getBranches() {
        return new ArrayList<>(mBranches);
    }

    public List<Staff> getStaffList() {
        return new ArrayList<>(mStaffList);
    }

    public List<Service> getServices() {
        return new ArrayList<>(mServices);
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(mBookings);
    }

    public List<BillingLedgerEntry> getLedgerEntries() {
        return new ArrayList<>(mLedgerEntries);
    }

    public void addBooking(Booking booking) {
        mBookings.add(0, booking);
        mLedgerEntries.add(0, new BillingLedgerEntry(
                "led_" + booking.id,
                mSalon.id,
                booking.id,
                booking.platformFeeLkr,
                mSalon.isFoundingSalon,
                mSalon.isFoundingSalon ? "Founding Salon Tier Waiver" : null
        ));
    }

    public void updateBookingStatus(String bookingId, AppointmentStatus newStatus) {
        for (Booking b : mBookings) {
            if (b.id.equals(bookingId)) {
                b.status = newStatus;
                break;
            }
        }
    }

    public void addStaff(Staff staff) {
        mStaffList.add(staff);
    }

    public void addService(Service service) {
        mServices.add(service);
    }

    public double getTodayRevenue() {
        double total = 0;
        for (Booking b : mBookings) {
            if (b.status != AppointmentStatus.CANCELLED) {
                total += b.servicePriceLkr;
            }
        }
        return total;
    }

    public int getActiveBookingCount() {
        int count = 0;
        for (Booking b : mBookings) {
            if (b.status == AppointmentStatus.CONFIRMED || b.status == AppointmentStatus.PENDING) {
                count++;
            }
        }
        return count;
    }
}
