package com.slotsaloon.mobile.ui.wizard;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.local.entity.TriageResponseEntity;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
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
    private String mCustomerName = "";
    private String mCustomerEmail = "";
    private String mCustomerPhone = "";
    private boolean mPatchTestAcknowledged = false;
    private boolean mHasWaiverSignature = false;
    private String mWaiverSignatureBase64 = "";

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
        Button btnClose = findViewById(R.id.btnWizardClose);
        btnClose.setOnClickListener(v -> finish());

        SalonRepository repo = SalonRepository.getInstance(this);
        mSelectedBranch = repo.getPrimaryBranch();
        List<Service> services = repo.getServices();
        if (!services.isEmpty()) {
            mSelectedService = services.get(0);
        }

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
            if (mCurrentStep == 1 && mSelectedService == null) {
                Toast.makeText(this, "Please select a service to continue.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (mCurrentStep == 3 && mSelectedSlot == null) {
                Toast.makeText(this, "Please pick an available time slot.", Toast.LENGTH_SHORT).show();
                return;
            }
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
        SalonRepository repo = SalonRepository.getInstance(this);
        long now = System.currentTimeMillis();
        long start = mSelectedSlot != null ? mSelectedSlot.startMillis : now;
        int totalDurationMins = calculateTotalDurationMinutes();
        long end = start + (totalDurationMins * 60L * 1000L);

        String branchId = mSelectedBranch != null ? mSelectedBranch.id : "br_colombo_01";
        String staffId = mSelectedStylist != null ? mSelectedStylist.id : (
                !repo.getStaffList().isEmpty() ? repo.getStaffList().get(0).id : "st_01"
        );
        String serviceId = mSelectedService != null ? mSelectedService.id : "svc_01";
        String bookingId = "bk_" + System.currentTimeMillis();

        Booking newBooking = new Booking(
                bookingId,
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

        repo.addBooking(newBooking);

        // Persist clinical triage & waiver record to Room SQLite
        String answersJson = "{\"allergyReported\":false,\"patchTestAcknowledged\":" + mPatchTestAcknowledged +
                ",\"hasSignature\":" + mHasWaiverSignature + "}";
        TriageResponseEntity triage = new TriageResponseEntity(
                "tri_" + System.currentTimeMillis(),
                mCustomerEmail,
                serviceId,
                answersJson,
                mPatchTestAcknowledged ? 15 : 0,
                !isPatchTestRequired() || mPatchTestAcknowledged,
                mHasWaiverSignature,
                System.currentTimeMillis()
        );
        repo.recordTriageResponse(triage);

        try {
            AuditLedger.getInstance(this).recordEvent(
                    "BOOKING_CONFIRMED",
                    mCustomerEmail,
                    bookingId,
                    "Appointment confirmed for " + mCustomerName +
                            " • Service: " + (mSelectedService != null ? mSelectedService.name : serviceId) +
                            " • Total: " + CurrencyFormatter.formatLkr(newBooking.servicePriceLkr) +
                            " • Waiver signed: " + mHasWaiverSignature
            );
        } catch (Exception ignored) {}

        Toast.makeText(this, "🎉 Booking Confirmed! Ref: " + bookingId, Toast.LENGTH_LONG).show();
        finish();
    }

    public boolean isPatchTestRequired() {
        return mSelectedService != null && mSelectedService.requiresPatchTest;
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

    public void setTriageResult(boolean patchTestAcknowledged, String signatureBase64) {
        mPatchTestAcknowledged = patchTestAcknowledged;
        mWaiverSignatureBase64 = signatureBase64 != null ? signatureBase64 : "";
        mHasWaiverSignature = !mWaiverSignatureBase64.isEmpty();
    }

    public void toggleAddon(AddOnService addon, boolean add) {
        for (int i = 0; i < mSelectedAddons.size(); i++) {
            if (mSelectedAddons.get(i).id.equals(addon.id)) {
                if (!add) mSelectedAddons.remove(i);
                return;
            }
        }
        if (add) {
            mSelectedAddons.add(addon);
        }
    }

    public boolean isAddonSelected(String addonId) {
        for (AddOnService a : mSelectedAddons) {
            if (a.id.equals(addonId)) return true;
        }
        return false;
    }

    public List<AddOnService> getSelectedAddons() { return mSelectedAddons; }

    public void setCustomerDetails(String name, String email, String phone) {
        mCustomerName = name;
        mCustomerEmail = email;
        mCustomerPhone = phone;
    }

    public String getCustomerName() { return mCustomerName; }
    public String getCustomerEmail() { return mCustomerEmail; }
    public String getCustomerPhone() { return mCustomerPhone; }

    public int calculateTotalDurationMinutes() {
        int mins = mSelectedService != null ? mSelectedService.durationMinutes : 60;
        for (AddOnService a : mSelectedAddons) {
            mins += a.durationMinutes;
        }
        return mins;
    }

    public double calculateTotalPrice() {
        double total = mSelectedService != null ? mSelectedService.priceLkr : 2500.0;
        for (AddOnService a : mSelectedAddons) {
            total += a.priceLkr;
        }
        return total;
    }
}
