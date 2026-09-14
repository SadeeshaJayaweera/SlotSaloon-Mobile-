package com.slotsaloon.mobile.ui.wizard;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;

public class SmartBookingWizardActivity extends AppCompatActivity {
    private int mCurrentStep = 1;
    private static final int TOTAL_STEPS = 6;

    private TextView mTvStepTitle;
    private ProgressBar mPbProgress;
    private Button mBtnBack;
    private Button mBtnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_smart_booking_wizard);

        mTvStepTitle = findViewById(R.id.tvWizardStepTitle);
        mPbProgress = findViewById(R.id.pbWizardProgress);
        mBtnBack = findViewById(R.id.btnWizardBack);
        mBtnNext = findViewById(R.id.btnWizardNext);

        updateStepView();

        mBtnBack.setOnClickListener(v -> {
            if (mCurrentStep > 1) {
                mCurrentStep--;
                updateStepView();
            } else {
                finish();
            }
        });

        mBtnNext.setOnClickListener(v -> {
            if (mCurrentStep < TOTAL_STEPS) {
                mCurrentStep++;
                updateStepView();
            } else {
                Toast.makeText(this, "Booking Confirmed! Appointment Secured.", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void updateStepView() {
        mPbProgress.setProgress(mCurrentStep);
        switch (mCurrentStep) {
            case 1:
                mTvStepTitle.setText("Step 1 of 6: Select Service & Branch");
                break;
            case 2:
                mTvStepTitle.setText("Step 2 of 6: Choose Preferred Stylist");
                break;
            case 3:
                mTvStepTitle.setText("Step 3 of 6: Pick Date & Time Slot");
                break;
            case 4:
                mTvStepTitle.setText("Step 4 of 6: Recommended Treatment Add-Ons");
                break;
            case 5:
                mTvStepTitle.setText("Step 5 of 6: Health Screening & Digital Waiver");
                break;
            case 6:
                mTvStepTitle.setText("Step 6 of 6: Payment Summary & Receipt");
                mBtnNext.setText("Confirm Booking");
                break;
        }
    }
}
