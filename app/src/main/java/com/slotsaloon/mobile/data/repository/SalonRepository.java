package com.slotsaloon.mobile.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.slotsaloon.mobile.data.local.SalonDatabase;
import com.slotsaloon.mobile.data.local.entity.BookingEntity;
import com.slotsaloon.mobile.data.local.entity.TriageResponseEntity;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.BillingLedgerEntry;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SalonRepository — Central repository coordinating salon data operations,
 * SharedPreferences JSON persistence (fast synchronous UI reads), Room SQLite
 * mirroring for bookings/triage records, and analytics helpers.
 */
public class SalonRepository {
    private static final String PREFS_NAME = "slotsaloon_repo_store";
    private static final String KEY_SALON = "salon_json";
    private static final String KEY_BRANCHES = "branches_json";
    private static final String KEY_STAFF = "staff_json";
    private static final String KEY_SERVICES = "services_json";
    private static final String KEY_BOOKINGS = "bookings_json";
    private static final String KEY_LEDGER = "ledger_json";
    private static final String KEY_BIOMETRIC_ENABLED = "pref_biometric_enabled";

    private static SalonRepository sInstance;

    private final SharedPreferences mPrefs;
    private final Gson mGson = new Gson();
    private final SalonDatabase mDb;
    private final ExecutorService mDbExecutor = Executors.newSingleThreadExecutor();

    private Salon mSalon;
    private final List<Branch> mBranches = new CopyOnWriteArrayList<>();
    private final List<Staff> mStaffList = new CopyOnWriteArrayList<>();
    private final List<Service> mServices = new CopyOnWriteArrayList<>();
    private final List<Booking> mBookings = new CopyOnWriteArrayList<>();
    private final List<BillingLedgerEntry> mLedgerEntries = new CopyOnWriteArrayList<>();

    private SalonRepository(Context context) {
        Context appCtx = context.getApplicationContext();
        mPrefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        mDb = SalonDatabase.getInstance(appCtx);
        loadOrSeed();
    }

    public static synchronized SalonRepository getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new SalonRepository(context.getApplicationContext());
        }
        return sInstance;
    }

    private void loadOrSeed() {
        String salonJson = mPrefs.getString(KEY_SALON, null);
        if (salonJson != null) {
            mSalon = mGson.fromJson(salonJson, Salon.class);
        }
        if (mSalon == null) {
            mSalon = DemoDataProvider.getDemoSalon();
            saveSalon();
        }

        List<Branch> branches = readList(KEY_BRANCHES, new TypeToken<List<Branch>>() {}.getType());
        if (branches == null || branches.isEmpty()) {
            branches = DemoDataProvider.getDemoBranches();
            writeJson(KEY_BRANCHES, branches);
        }
        mBranches.clear();
        mBranches.addAll(branches);

        List<Staff> staff = readList(KEY_STAFF, new TypeToken<List<Staff>>() {}.getType());
        if (staff == null) {
            staff = DemoDataProvider.getDemoStaff();
            writeJson(KEY_STAFF, staff);
        }
        mStaffList.clear();
        mStaffList.addAll(staff);

        List<Service> services = readList(KEY_SERVICES, new TypeToken<List<Service>>() {}.getType());
        if (services == null) {
            services = DemoDataProvider.getDemoServices();
            writeJson(KEY_SERVICES, services);
        }
        mServices.clear();
        mServices.addAll(services);

        List<Booking> bookings = readList(KEY_BOOKINGS, new TypeToken<List<Booking>>() {}.getType());
        if (bookings == null) {
            bookings = DemoDataProvider.getDemoBookings();
            writeJson(KEY_BOOKINGS, bookings);
            for (Booking b : bookings) {
                mirrorBookingToRoom(b);
            }
        }
        mBookings.clear();
        mBookings.addAll(bookings);

        List<BillingLedgerEntry> ledger = readList(KEY_LEDGER, new TypeToken<List<BillingLedgerEntry>>() {}.getType());
        if (ledger == null) {
            ledger = new ArrayList<>();
            for (Booking b : mBookings) {
                ledger.add(createLedgerEntry(b));
            }
            writeJson(KEY_LEDGER, ledger);
        }
        mLedgerEntries.clear();
        mLedgerEntries.addAll(ledger);
    }

    public synchronized void resetToDemoData() {
        mSalon = DemoDataProvider.getDemoSalon();
        mBranches.clear();
        mBranches.addAll(DemoDataProvider.getDemoBranches());
        mStaffList.clear();
        mStaffList.addAll(DemoDataProvider.getDemoStaff());
        mServices.clear();
        mServices.addAll(DemoDataProvider.getDemoServices());
        mBookings.clear();
        mBookings.addAll(DemoDataProvider.getDemoBookings());
        mLedgerEntries.clear();
        for (Booking b : mBookings) {
            mLedgerEntries.add(createLedgerEntry(b));
            mirrorBookingToRoom(b);
        }
        saveSalon();
        writeJson(KEY_BRANCHES, mBranches);
        writeJson(KEY_STAFF, mStaffList);
        writeJson(KEY_SERVICES, mServices);
        writeJson(KEY_BOOKINGS, mBookings);
        writeJson(KEY_LEDGER, mLedgerEntries);
    }

    private <T> List<T> readList(String key, Type type) {
        String json = mPrefs.getString(key, null);
        if (json == null) return null;
        try {
            return mGson.fromJson(json, type);
        } catch (Exception e) {
            return null;
        }
    }

    private void writeJson(String key, Object value) {
        mPrefs.edit().putString(key, mGson.toJson(value)).apply();
    }

    private void saveSalon() {
        writeJson(KEY_SALON, mSalon);
    }

    private BillingLedgerEntry createLedgerEntry(Booking booking) {
        return new BillingLedgerEntry(
                "led_" + booking.id,
                mSalon.id,
                booking.id,
                booking.platformFeeLkr,
                mSalon.isFoundingSalon,
                mSalon.isFoundingSalon ? "Founding Salon Tier Waiver" : null
        );
    }

    private void mirrorBookingToRoom(Booking b) {
        final BookingEntity entity = new BookingEntity(
                b.id,
                b.branchId,
                b.staffId,
                b.serviceId,
                b.customerName,
                b.customerEmail,
                b.customerPhone,
                b.startTimeMillis,
                b.endTimeMillis,
                b.status != null ? b.status.name() : AppointmentStatus.CONFIRMED.name(),
                b.platformFeeLkr,
                b.servicePriceLkr,
                false,
                System.currentTimeMillis()
        );
        mDbExecutor.execute(() -> {
            try {
                mDb.bookingDao().insertBooking(entity);
            } catch (Exception ignored) {
                // Keep UI resilient if Room write fails on edge device states
            }
        });
    }

    public void recordTriageResponse(TriageResponseEntity entity) {
        mDbExecutor.execute(() -> {
            try {
                mDb.triageDao().insertResponse(entity);
            } catch (Exception ignored) {}
        });
    }

    // ---- Salon & Branch ----
    public Salon getSalon() {
        return mSalon;
    }

    public synchronized void updateSalon(Salon salon) {
        if (salon != null) {
            mSalon = salon;
            saveSalon();
        }
    }

    public List<Branch> getBranches() {
        return new ArrayList<>(mBranches);
    }

    public Branch getPrimaryBranch() {
        return mBranches.isEmpty() ? null : mBranches.get(0);
    }

    public Branch getBranchById(String branchId) {
        if (branchId == null) return getPrimaryBranch();
        for (Branch b : mBranches) {
            if (branchId.equals(b.id)) return b;
        }
        return getPrimaryBranch();
    }

    public synchronized void addBranch(Branch branch) {
        if (branch == null) return;
        mBranches.add(0, branch);
        writeJson(KEY_BRANCHES, mBranches);
    }

    // ---- Staff ----
    public List<Staff> getStaffList() {
        return new ArrayList<>(mStaffList);
    }

    public Staff getStaffById(String staffId) {
        if (staffId == null) return null;
        for (Staff s : mStaffList) {
            if (staffId.equals(s.id)) return s;
        }
        return null;
    }

    public String getStaffName(String staffId) {
        Staff s = getStaffById(staffId);
        return s != null ? s.name : (staffId != null ? staffId : "Any Stylist");
    }

    public synchronized void addStaff(Staff staff) {
        mStaffList.add(staff);
        writeJson(KEY_STAFF, mStaffList);
    }

    public synchronized void updateStaff(Staff updated) {
        for (int i = 0; i < mStaffList.size(); i++) {
            if (mStaffList.get(i).id.equals(updated.id)) {
                mStaffList.set(i, updated);
                writeJson(KEY_STAFF, mStaffList);
                return;
            }
        }
    }

    public synchronized void deleteStaff(String staffId) {
        for (int i = 0; i < mStaffList.size(); i++) {
            if (mStaffList.get(i).id.equals(staffId)) {
                mStaffList.remove(i);
                writeJson(KEY_STAFF, mStaffList);
                return;
            }
        }
    }

    // ---- Services ----
    public List<Service> getServices() {
        return new ArrayList<>(mServices);
    }

    public Service getServiceById(String serviceId) {
        if (serviceId == null) return null;
        for (Service s : mServices) {
            if (serviceId.equals(s.id)) return s;
        }
        return null;
    }

    public String getServiceName(String serviceId) {
        Service s = getServiceById(serviceId);
        return s != null ? s.name : (serviceId != null ? serviceId : "Salon Service");
    }

    public synchronized void addService(Service service) {
        mServices.add(service);
        writeJson(KEY_SERVICES, mServices);
    }

    public synchronized void updateService(Service updated) {
        for (int i = 0; i < mServices.size(); i++) {
            if (mServices.get(i).id.equals(updated.id)) {
                mServices.set(i, updated);
                writeJson(KEY_SERVICES, mServices);
                return;
            }
        }
    }

    public synchronized void deleteService(String serviceId) {
        for (int i = 0; i < mServices.size(); i++) {
            if (mServices.get(i).id.equals(serviceId)) {
                mServices.remove(i);
                writeJson(KEY_SERVICES, mServices);
                return;
            }
        }
    }

    // ---- Bookings & Ledger ----
    public List<Booking> getBookings() {
        return new ArrayList<>(mBookings);
    }

    public Booking getBookingById(String bookingId) {
        for (Booking b : mBookings) {
            if (b.id.equals(bookingId)) return b;
        }
        return null;
    }

    public List<BillingLedgerEntry> getLedgerEntries() {
        return new ArrayList<>(mLedgerEntries);
    }

    public synchronized void addBooking(Booking booking) {
        mBookings.add(0, booking);
        writeJson(KEY_BOOKINGS, mBookings);
        mirrorBookingToRoom(booking);

        mLedgerEntries.add(0, createLedgerEntry(booking));
        writeJson(KEY_LEDGER, mLedgerEntries);
    }

    public synchronized void updateBookingStatus(String bookingId, AppointmentStatus newStatus) {
        for (Booking b : mBookings) {
            if (b.id.equals(bookingId)) {
                b.status = newStatus;
                writeJson(KEY_BOOKINGS, mBookings);
                mirrorBookingToRoom(b);
                break;
            }
        }
    }

    public synchronized void deleteBooking(String bookingId) {
        for (int i = 0; i < mBookings.size(); i++) {
            if (mBookings.get(i).id.equals(bookingId)) {
                mBookings.remove(i);
                writeJson(KEY_BOOKINGS, mBookings);
                break;
            }
        }
    }

    // ---- Analytics & KPIs ----
    public double getTodayRevenue() {
        double total = 0;
        for (Booking b : mBookings) {
            if (b.status != AppointmentStatus.CANCELLED) {
                total += b.servicePriceLkr;
            }
        }
        return total;
    }

    public double getCompletedRevenue() {
        double total = 0;
        for (Booking b : mBookings) {
            if (b.status == AppointmentStatus.COMPLETED) {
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

    public int getCompletedBookingCount() {
        int count = 0;
        for (Booking b : mBookings) {
            if (b.status == AppointmentStatus.COMPLETED) {
                count++;
            }
        }
        return count;
    }

    public double getTotalWaivedFeesLkr() {
        double total = 0;
        for (BillingLedgerEntry e : mLedgerEntries) {
            if (e.isExempt) {
                total += e.amountLkr;
            }
        }
        return total;
    }

    public double getTotalPayableFeesLkr() {
        double total = 0;
        for (BillingLedgerEntry e : mLedgerEntries) {
            if (!e.isExempt) {
                total += e.amountLkr;
            }
        }
        return total;
    }

    public int getBookingsTodayCount() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        long startMs = start.getTimeInMillis();
        long endMs = startMs + 86_400_000L;

        int count = 0;
        for (Booking b : mBookings) {
            if (b.startTimeMillis >= startMs && b.startTimeMillis < endMs) {
                count++;
            }
        }
        return count;
    }

    // ---- Preferences ----
    public boolean isBiometricEnabled() {
        return mPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, true);
    }

    public void setBiometricEnabled(boolean enabled) {
        mPrefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply();
    }
}
