package com.slotsaloon.mobile.ui.wizard;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.ui.wizard.fragments.StepAddonFragment;
import com.slotsaloon.mobile.ui.wizard.fragments.StepBranchServiceFragment;
import com.slotsaloon.mobile.ui.wizard.fragments.StepConfirmationFragment;
import com.slotsaloon.mobile.ui.wizard.fragments.StepSlotGridFragment;
import com.slotsaloon.mobile.ui.wizard.fragments.StepStylistFragment;
import com.slotsaloon.mobile.ui.wizard.fragments.StepTriageFragment;
import java.util.ArrayList;
import java.util.List;

public class SmartBookingWizardActivity extends AppCompatActivity {
    private int mCurrentStep = 1;
    private static final int TOTAL_STEPS = 6;

    private TextView mTvStepTitle;
    private ProgressBar mPbProgress;
    private Button mBtnBack;
    private Button mBtnNext;

    // Booking Wizard Selected State
    private Branch mSelectedBranch;
    private Service mSelectedService;
    private Staff mSelectedStylist;
    private TimeSlot mSelectedSlot;
    private final List<AddOnService> mSelectedAddons = new ArrayList<>();
    private String mCustomerName = "Senaka Wickramasinghe";
    private String mCustomerEmail = "senaka@gmail.com";
    private String mCustomerPhone = "+94 77 123 4567";

    private StepTriageFragment mTriageFragment;
    private StepConfirmationFragment mConfirmationFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_smart_booking_wizard);

        mTvStepTitle = findViewById(R.id.tvWizardStepTitle);
        mPbProgress = findViewById(R.id.pbWizardProgress);
        mBtnBack = findViewById(R.id.btnWizardBack);
        mBtnNext = findViewById(R.id.btnWizardNext);

        loadFragmentForStep(mCurrentStep);
        updateStepView();

        mBtnBack.setOnClickListener(v -> {
            if (mCurrentStep > 1) {
                mCurrentStep--;
                loadFragmentForStep(mCurrentStep);
                updateStepView();
            } else {
                finish();
            }
        });

        mBtnNext.setOnClickListener(v -> {
            if (mCurrentStep == 5 && mTriageFragment != null) {
                if (!mTriageFragment.validateTriage()) {
                    return;
                }
            }

            if (mCurrentStep == 6 && mConfirmationFragment != null) {
                if (!mConfirmationFragment.validateAndSaveCustomerInfo()) {
                    return;
                }
                finalizeBooking();
                return;
            }

            if (mCurrentStep < TOTAL_STEPS) {
                mCurrentStep++;
                loadFragmentForStep(mCurrentStep);
                updateStepView();
            }
        });
    }

    private void loadFragmentForStep(int step) {
        Fragment fragment;
        switch (step) {
            case 1:
                fragment = new StepBranchServiceFragment();
                break;
            case 2:
                fragment = new StepStylistFragment();
                break;
            case 3:
                fragment = new StepSlotGridFragment();
                break;
            case 4:
                fragment = new StepAddonFragment();
                break;
            case 5:
                mTriageFragment = new StepTriageFragment();
                fragment = mTriageFragment;
                break;
            case 6:
            default:
                mConfirmationFragment = new StepConfirmationFragment();
                fragment = mConfirmationFragment;
                break;
        }

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.wizardFragmentContainer, fragment)
                .commit();
    }

    private void updateStepView() {
        mPbProgress.setProgress(mCurrentStep);
        switch (mCurrentStep) {
            case 1:
                mTvStepTitle.setText("Step 1 of 6: Select Branch & Service");
                mBtnNext.setText("Continue");
                break;
            case 2:
                mTvStepTitle.setText("Step 2 of 6: Choose Preferred Stylist");
                mBtnNext.setText("Continue");
                break;
            case 3:
                mTvStepTitle.setText("Step 3 of 6: Pick Date & Time Slot");
                mBtnNext.setText("Continue");
                break;
            case 4:
                mTvStepTitle.setText("Step 4 of 6: Recommended Treatment Upgrades");
                mBtnNext.setText("Continue");
                break;
            case 5:
                mTvStepTitle.setText("Step 5 of 6: Health Screening & Digital Waiver");
                mBtnNext.setText("Review & Confirm");
                break;
            case 6:
                mTvStepTitle.setText("Step 6 of 6: Payment Summary & Receipt");
                mBtnNext.setText("Confirm Booking");
                break;
        }
    }

    private void finalizeBooking() {
        long now = System.currentTimeMillis();
        long start = mSelectedSlot != null ? mSelectedSlot.startMillis : now;
        long durationMs = (mSelectedService != null ? mSelectedService.durationMinutes : 60) * 60L * 1000L;
        long end = start + durationMs;

        String branchId = mSelectedBranch != null ? mSelectedBranch.id : "br_colombo_01";
        String staffId = mSelectedStylist != null ? mSelectedStylist.id : "st_01";
        String serviceId = mSelectedService != null ? mSelectedService.id : "svc_01";

        Booking newBooking = new Booking(
                "bk_" + System.currentTimeMillis(),
                branchId,
                staffId,
                serviceId,
                mCustomerName,
                mCustomerEmail,
                mCustomerPhone,
                start,
                end,
                AppointmentStatus.CONFIRMED,
                50.00,
                calculateTotalPrice()
        );

        // Save to central repository
        SalonRepository.getInstance(this).addBooking(newBooking);

        // Record tamper-evident audit entry
        AuditLedger.getInstance(this).recordEvent(
                "BOOKING_CONFIRMED",
                mCustomerEmail,
                newBooking.id,
                "New appointment secured for " + mCustomerName + " - Amount: LKR " + newBooking.servicePriceLkr
        );

        Toast.makeText(this, "🎉 Booking Confirmed! Appointment Ref: " + newBooking.id, Toast.LENGTH_LONG).show();
        finish();
    }

    // State getters & setters
    public void setSelectedBranch(Branch branch) { mSelectedBranch = branch; }
    public Branch getSelectedBranch() { return mSelectedBranch; }

    public void setSelectedService(Service service) { mSelectedService = service; }
    public Service getSelectedService() { return mSelectedService; }

    public void setSelectedStylist(Staff stylist) { mSelectedStylist = stylist; }
    public Staff getSelectedStylist() { return mSelectedStylist; }

    public void setSelectedSlot(TimeSlot slot) { mSelectedSlot = slot; }
    public TimeSlot getSelectedSlot() { return mSelectedSlot; }

    public void toggleAddon(AddOnService addon, boolean add) {
        if (add && !mSelectedAddons.contains(addon)) {
            mSelectedAddons.add(addon);
        } else if (!add) {
            mSelectedAddons.remove(addon);
        }
    }
    public List<AddOnService> getSelectedAddons() { return mSelectedAddons; }

    public void setCustomerDetails(String name, String email, String phone) {
        mCustomerName = name;
        mCustomerEmail = email;
        mCustomerPhone = phone;
    }

    public double calculateTotalPrice() {
        double total = mSelectedService != null ? mSelectedService.priceLkr : 2500.0;
        for (AddOnService a : mSelectedAddons) {
            total += a.priceLkr;
        }
        return total;
    }
}
