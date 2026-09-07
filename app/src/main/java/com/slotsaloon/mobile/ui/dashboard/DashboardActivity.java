package com.slotsaloon.mobile.ui.dashboard;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.BookingAdapter;
import com.slotsaloon.mobile.ui.ai.SalonAiConciergeActivity;
import com.slotsaloon.mobile.ui.billing.BillingLedgerActivity;
import com.slotsaloon.mobile.ui.services.ServiceCatalogActivity;
import com.slotsaloon.mobile.ui.settings.SettingsActivity;
import com.slotsaloon.mobile.ui.staff.StaffListActivity;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {
    private TextView mTvTodayRevenue;
    private TextView mTvBookedSlots;
    private Button mBtnNewBooking;
    private Button mBtnAiConcierge;
    private Button mBtnStaff;
    private Button mBtnServices;
    private Button mBtnBilling;
    private Button mBtnSettings;
    private Button mBtnWalkIn;
    private RecyclerView mRvAppointments;
    private BookingAdapter mAdapter;
    private List<Booking> mBookings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mTvTodayRevenue = findViewById(R.id.tvTodayRevenue);
        mTvBookedSlots = findViewById(R.id.tvBookedSlotsCount);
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

    private void loadDashboardData() {
        SalonRepository repo = SalonRepository.getInstance(this);
        mBookings = repo.getBookings();

        mTvTodayRevenue.setText(CurrencyFormatter.formatLkr(repo.getTodayRevenue()));
        mTvBookedSlots.setText(repo.getActiveBookingCount() + " Bookings");

        mAdapter = new BookingAdapter(mBookings, this::showBookingActionDialog);
        mRvAppointments.setAdapter(mAdapter);
    }

    private void showBookingActionDialog(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(booking.customerName + " — Appointment");
        builder.setMessage("Status: " + booking.status + "\nFee: LKR " + booking.servicePriceLkr);

        builder.setPositiveButton("Mark Completed", (dialog, which) -> {
            SalonRepository.getInstance(this).updateBookingStatus(booking.id, AppointmentStatus.COMPLETED);
            loadDashboardData();
            Toast.makeText(this, "Marked appointment as COMPLETED", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel Booking", (dialog, which) -> {
            SalonRepository.getInstance(this).updateBookingStatus(booking.id, AppointmentStatus.CANCELLED);
            loadDashboardData();
            Toast.makeText(this, "Cancelled appointment", Toast.LENGTH_SHORT).show();
        });

        builder.setNeutralButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showQuickWalkInDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("⚡ Fast Walk-In Client Booking");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText inputName = new EditText(this);
        inputName.setHint("Client Name (e.g. Ruwan Silva)");
        layout.addView(inputName);

        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Client Phone (077 ...)");
        inputPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layout.addView(inputPhone);

        builder.setView(layout);

        builder.setPositiveButton("Quick Book", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String phone = inputPhone.getText().toString().trim();
            if (!name.isEmpty()) {
                long now = System.currentTimeMillis();
                Booking walkIn = new Booking(
                        "bk_walkin_" + System.currentTimeMillis(),
                        "br_colombo_01",
                        "st_01",
                        "svc_01",
                        name,
                        name.toLowerCase().replace(" ", "") + "@client.lk",
                        phone.isEmpty() ? "+94 77 000 0000" : phone,
                        now,
                        now + 2700000, // 45 min
                        AppointmentStatus.CONFIRMED,
                        50.00,
                        2500.00
                );
                SalonRepository.getInstance(this).addBooking(walkIn);
                loadDashboardData();
                Toast.makeText(this, "Walk-in client booked successfully!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Dismiss", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
