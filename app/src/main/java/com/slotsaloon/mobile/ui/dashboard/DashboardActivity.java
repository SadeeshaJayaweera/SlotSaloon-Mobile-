package com.slotsaloon.mobile.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.ui.ai.SalonAiConciergeActivity;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {
    private TextView mTvTodayRevenue;
    private TextView mTvBookedSlots;
    private Button mBtnNewBooking;
    private Button mBtnAiConcierge;
    private RecyclerView mRvAppointments;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mTvTodayRevenue = findViewById(R.id.tvTodayRevenue);
        mTvBookedSlots = findViewById(R.id.tvBookedSlotsCount);
        mBtnNewBooking = findViewById(R.id.btnNewBookingWizard);
        mBtnAiConcierge = findViewById(R.id.btnAiConcierge);
        mRvAppointments = findViewById(R.id.rvAppointments);

        mBtnNewBooking.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SmartBookingWizardActivity.class));
        });

        mBtnAiConcierge.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SalonAiConciergeActivity.class));
        });

        setupMockAppointments();
    }

    private void setupMockAppointments() {
        List<Booking> bookings = new ArrayList<>();
        long now = System.currentTimeMillis();
        bookings.add(new Booking("b101", "br1", "st1", "svc1", "Nadeesha Perera", "nadeesha@test.com", "0771234567", now, now + 3600000, AppointmentStatus.CONFIRMED, 50, 4500));
        bookings.add(new Booking("b102", "br1", "st2", "svc2", "Kasun Silva", "kasun@test.com", "0779876543", now + 3600000, now + 7200000, AppointmentStatus.CONFIRMED, 50, 3200));

        mRvAppointments.setLayoutManager(new LinearLayoutManager(this));
    }
}
