package com.slotsaloon.mobile.ui.dashboard;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.ui.adapters.BookingAdapter;
import com.slotsaloon.mobile.ui.ai.SalonAiConciergeActivity;
import com.slotsaloon.mobile.ui.billing.BillingLedgerActivity;
import com.slotsaloon.mobile.ui.services.ServiceCatalogActivity;
import com.slotsaloon.mobile.ui.settings.SettingsActivity;
import com.slotsaloon.mobile.ui.staff.StaffListActivity;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private TextView mTvSalonTitle;
    private TextView mTvSalonSubtitle;
    private TextView mTvTodayRevenue;
    private TextView mTvCompletedRevenueSub;
    private TextView mTvBookedSlots;
    private TextView mTvBookingSummarySub;
    private TextView mTvEmptyBookings;
    private EditText mEtSearchBookings;

    private TextView mChipAll;
    private TextView mChipConfirmed;
    private TextView mChipPending;
    private TextView mChipCompleted;
    private TextView mChipCancelled;

    private Button mBtnNewBooking;
    private Button mBtnAiConcierge;
    private Button mBtnStaff;
    private Button mBtnServices;
    private Button mBtnBilling;
    private Button mBtnSettings;
    private Button mBtnWalkIn;
    private RecyclerView mRvAppointments;

    private AppointmentStatus mStatusFilter = null; // null = ALL
    private String mSearchQuery = "";

    private final SimpleDateFormat mDateTimeFormat = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mTvSalonTitle = findViewById(R.id.tvSalonTitle);
        mTvSalonSubtitle = findViewById(R.id.tvSalonSubtitle);
        mTvTodayRevenue = findViewById(R.id.tvTodayRevenue);
        mTvCompletedRevenueSub = findViewById(R.id.tvCompletedRevenueSub);
        mTvBookedSlots = findViewById(R.id.tvBookedSlotsCount);
        mTvBookingSummarySub = findViewById(R.id.tvBookingSummarySub);
        mTvEmptyBookings = findViewById(R.id.tvEmptyBookings);
        mEtSearchBookings = findViewById(R.id.etSearchBookings);

        mChipAll = findViewById(R.id.chipFilterAll);
        mChipConfirmed = findViewById(R.id.chipFilterConfirmed);
        mChipPending = findViewById(R.id.chipFilterPending);
        mChipCompleted = findViewById(R.id.chipFilterCompleted);
        mChipCancelled = findViewById(R.id.chipFilterCancelled);

        mBtnNewBooking = findViewById(R.id.btnNewBookingWizard);
        mBtnAiConcierge = findViewById(R.id.btnAiConcierge);
        mBtnStaff = findViewById(R.id.btnNavStaff);
        mBtnServices = findViewById(R.id.btnNavServices);
        mBtnBilling = findViewById(R.id.btnNavBilling);
        mBtnSettings = findViewById(R.id.btnSettings);
        mBtnWalkIn = findViewById(R.id.btnQuickWalkIn);
        mRvAppointments = findViewById(R.id.rvAppointments);

        mRvAppointments.setLayoutManager(new LinearLayoutManager(this));

        setupNavigation();
        setupSearchAndFilters();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void setupNavigation() {
        mBtnNewBooking.setOnClickListener(v ->
                startActivity(new Intent(this, SmartBookingWizardActivity.class)));

        mBtnAiConcierge.setOnClickListener(v ->
                startActivity(new Intent(this, SalonAiConciergeActivity.class)));

        mBtnStaff.setOnClickListener(v ->
                startActivity(new Intent(this, StaffListActivity.class)));

        mBtnServices.setOnClickListener(v ->
                startActivity(new Intent(this, ServiceCatalogActivity.class)));

        mBtnBilling.setOnClickListener(v ->
                startActivity(new Intent(this, BillingLedgerActivity.class)));

        mBtnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        mBtnWalkIn.setOnClickListener(v -> showQuickWalkInDialog());
    }

    private void setupSearchAndFilters() {
        mEtSearchBookings.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mSearchQuery = s != null ? s.toString().trim().toLowerCase(Locale.US) : "";
                applyBookingFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        mChipAll.setOnClickListener(v -> setStatusFilter(null));
        mChipConfirmed.setOnClickListener(v -> setStatusFilter(AppointmentStatus.CONFIRMED));
        mChipPending.setOnClickListener(v -> setStatusFilter(AppointmentStatus.PENDING));
        mChipCompleted.setOnClickListener(v -> setStatusFilter(AppointmentStatus.COMPLETED));
        mChipCancelled.setOnClickListener(v -> setStatusFilter(AppointmentStatus.CANCELLED));
    }

    private void setStatusFilter(AppointmentStatus status) {
        mStatusFilter = status;
        updateChipStyle(mChipAll, status == null);
        updateChipStyle(mChipConfirmed, status == AppointmentStatus.CONFIRMED);
        updateChipStyle(mChipPending, status == AppointmentStatus.PENDING);
        updateChipStyle(mChipCompleted, status == AppointmentStatus.COMPLETED);
        updateChipStyle(mChipCancelled, status == AppointmentStatus.CANCELLED);
        applyBookingFilter();
    }

    private void updateChipStyle(TextView chip, boolean active) {
        if (active) {
            chip.setBackgroundResource(R.drawable.bg_chip_active);
            chip.setTextColor(Color.parseColor("#0F172A"));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_inactive);
            chip.setTextColor(Color.parseColor("#94A3B8"));
        }
    }

    private void loadDashboardData() {
        SalonRepository repo = SalonRepository.getInstance(this);
        Salon salon = repo.getSalon();
        Branch primaryBranch = repo.getPrimaryBranch();

        if (salon != null) {
            mTvSalonTitle.setText(salon.name);
        }
        if (primaryBranch != null) {
            mTvSalonSubtitle.setText(primaryBranch.name + " • " + (salon != null && salon.isFoundingSalon ? "Founding Partner" : "Enterprise Edition"));
        }

        mTvTodayRevenue.setText(CurrencyFormatter.formatLkr(repo.getTodayRevenue()));
        mTvCompletedRevenueSub.setText("Collected: " + CurrencyFormatter.formatLkr(repo.getCompletedRevenue()));
        mTvBookedSlots.setText(repo.getActiveBookingCount() + " Bookings");
        mTvBookingSummarySub.setText(repo.getCompletedBookingCount() + " completed • " + repo.getBookingsTodayCount() + " today");

        applyBookingFilter();
    }

    private void applyBookingFilter() {
        SalonRepository repo = SalonRepository.getInstance(this);
        List<Booking> all = repo.getBookings();
        List<Booking> filtered = new ArrayList<>();

        for (Booking b : all) {
            if (mStatusFilter != null && b.status != mStatusFilter) {
                continue;
            }
            if (!mSearchQuery.isEmpty()) {
                String haystack = (
                        (b.customerName != null ? b.customerName : "") + " " +
                        (b.customerPhone != null ? b.customerPhone : "") + " " +
                        (b.id != null ? b.id : "") + " " +
                        repo.getStaffName(b.staffId) + " " +
                        repo.getServiceName(b.serviceId)
                ).toLowerCase(Locale.US);
                if (!haystack.contains(mSearchQuery)) {
                    continue;
                }
            }
            filtered.add(b);
        }

        mTvEmptyBookings.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        mRvAppointments.setAdapter(new BookingAdapter(filtered, this::showBookingActionDialog));
    }

    private void showBookingActionDialog(Booking booking) {
        SalonRepository repo = SalonRepository.getInstance(this);
        String serviceName = repo.getServiceName(booking.serviceId);
        String staffName = repo.getStaffName(booking.staffId);

        StringBuilder msg = new StringBuilder();
        msg.append("Ref: ").append(booking.id).append("\n")
                .append("Service: ").append(serviceName).append("\n")
                .append("Stylist: ").append(staffName).append("\n")
                .append("Time: ").append(mDateTimeFormat.format(new Date(booking.startTimeMillis))).append("\n")
                .append("Phone: ").append(booking.customerPhone != null ? booking.customerPhone : "N/A").append("\n")
                .append("Email: ").append(booking.customerEmail != null ? booking.customerEmail : "N/A").append("\n")
                .append("Status: ").append(booking.status != null ? booking.status.name() : "CONFIRMED").append("\n")
                .append("Total: ").append(CurrencyFormatter.formatLkr(booking.servicePriceLkr));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(booking.customerName);
        builder.setMessage(msg.toString());

        List<String> actions = new ArrayList<>();
        if (booking.status != AppointmentStatus.CONFIRMED) actions.add("Mark Confirmed");
        if (booking.status != AppointmentStatus.COMPLETED) actions.add("Mark Completed");
        if (booking.status != AppointmentStatus.CANCELLED) actions.add("Cancel Appointment");
        if (booking.customerPhone != null && !booking.customerPhone.trim().isEmpty()) {
            actions.add("Call Client");
        }
        actions.add("Delete Record");

        builder.setItems(actions.toArray(new String[0]), (dialog, which) -> {
            String choice = actions.get(which);
            switch (choice) {
                case "Mark Confirmed":
                    updateBookingStatus(booking, AppointmentStatus.CONFIRMED);
                    break;
                case "Mark Completed":
                    updateBookingStatus(booking, AppointmentStatus.COMPLETED);
                    break;
                case "Cancel Appointment":
                    updateBookingStatus(booking, AppointmentStatus.CANCELLED);
                    break;
                case "Call Client":
                    Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + booking.customerPhone));
                    startActivity(callIntent);
                    break;
                case "Delete Record":
                    repo.deleteBooking(booking.id);
                    try {
                        AuditLedger.getInstance(this).recordEvent("BOOKING_DELETED", getActor(), booking.id,
                                "Removed booking for " + booking.customerName);
                    } catch (Exception ignored) {}
                    loadDashboardData();
                    Toast.makeText(this, "Appointment removed", Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        builder.setNegativeButton("Close", (d, w) -> d.dismiss());
        builder.show();
    }

    private void updateBookingStatus(Booking booking, AppointmentStatus newStatus) {
        SalonRepository.getInstance(this).updateBookingStatus(booking.id, newStatus);
        try {
            AuditLedger.getInstance(this).recordEvent(
                    "BOOKING_" + newStatus.name(),
                    getActor(),
                    booking.id,
                    "Status updated to " + newStatus.name() + " for " + booking.customerName
            );
        } catch (Exception ignored) {}
        loadDashboardData();
        Toast.makeText(this, "Appointment marked " + newStatus.name(), Toast.LENGTH_SHORT).show();
    }

    private String getActor() {
        Salon salon = SalonRepository.getInstance(this).getSalon();
        return salon != null && salon.ownerEmail != null ? salon.ownerEmail : "owner@thecrownsaloon.lk";
    }

    private void showQuickWalkInDialog() {
        SalonRepository repo = SalonRepository.getInstance(this);
        List<Service> services = repo.getServices();
        List<Staff> staffList = repo.getStaffList();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("⚡ Quick Walk-In Booking");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText inputName = new EditText(this);
        inputName.setHint("Client Name (e.g. Ruwan Silva)");
        layout.addView(inputName);

        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Client Phone (+94 77 ...)");
        inputPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(inputPhone);

        final TextView tvSvcLabel = new TextView(this);
        tvSvcLabel.setText("Treatment / Service");
        tvSvcLabel.setPadding(0, 20, 0, 4);
        layout.addView(tvSvcLabel);

        final Spinner spServices = new Spinner(this);
        List<String> svcLabels = new ArrayList<>();
        for (Service s : services) {
            svcLabels.add(s.name + " (" + s.durationMinutes + "m • " + CurrencyFormatter.formatLkr(s.priceLkr) + ")");
        }
        spServices.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, svcLabels));
        layout.addView(spServices);

        final TextView tvStaffLabel = new TextView(this);
        tvStaffLabel.setText("Assign Stylist");
        tvStaffLabel.setPadding(0, 20, 0, 4);
        layout.addView(tvStaffLabel);

        final Spinner spStaff = new Spinner(this);
        List<String> staffLabels = new ArrayList<>();
        for (Staff st : staffList) {
            staffLabels.add(st.name + " — " + st.roleTitle);
        }
        spStaff.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, staffLabels));
        layout.addView(spStaff);

        builder.setView(layout);

        builder.setPositiveButton("Book Walk-In", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String phone = inputPhone.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Client name is required", Toast.LENGTH_SHORT).show();
                return;
            }

            Service svc = !services.isEmpty() ? services.get(Math.max(0, spServices.getSelectedItemPosition())) : null;
            Staff st = !staffList.isEmpty() ? staffList.get(Math.max(0, spStaff.getSelectedItemPosition())) : null;
            Branch br = repo.getPrimaryBranch();

            long now = System.currentTimeMillis();
            long durationMs = (svc != null ? svc.durationMinutes : 45) * 60L * 1000L;
            double price = svc != null ? svc.priceLkr : 2500.0;

            Booking walkIn = new Booking(
                    "bk_walkin_" + System.currentTimeMillis(),
                    br != null ? br.id : "br_colombo_01",
                    st != null ? st.id : "st_01",
                    svc != null ? svc.id : "svc_01",
                    name,
                    name.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "") + "@client.lk",
                    phone.isEmpty() ? "+94 77 000 0000" : phone,
                    now,
                    now + durationMs,
                    AppointmentStatus.CONFIRMED,
                    50.00,
                    price
            );
            repo.addBooking(walkIn);
            try {
                AuditLedger.getInstance(this).recordEvent("WALKIN_BOOKED", getActor(), walkIn.id,
                        "Walk-in booked for " + name + " (" + (svc != null ? svc.name : "Service") + ")");
            } catch (Exception ignored) {}
            loadDashboardData();
            Toast.makeText(this, "Walk-in booked: " + name, Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
