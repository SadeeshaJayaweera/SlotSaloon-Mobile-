package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepConfirmationFragment extends Fragment {
    private TextView mTvBranch;
    private TextView mTvService;
    private TextView mTvStylist;
    private TextView mTvTime;
    private TextView mTvAddons;
    private TextView mTvTotal;
    private EditText mEtName;
    private EditText mEtEmail;
    private EditText mEtPhone;

    private final SimpleDateFormat mDateFormat = new SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US);
    private final SimpleDateFormat mTimeFormat = new SimpleDateFormat("hh:mm a", Locale.US);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_confirmation, container, false);

        mTvBranch = view.findViewById(R.id.tvSummarySalonBranch);
        mTvService = view.findViewById(R.id.tvSummaryService);
        mTvStylist = view.findViewById(R.id.tvSummaryStylist);
        mTvTime = view.findViewById(R.id.tvSummaryTime);
        mTvAddons = view.findViewById(R.id.tvSummaryAddons);
        mTvTotal = view.findViewById(R.id.tvSummaryTotal);

        mEtName = view.findViewById(R.id.etClientName);
        mEtEmail = view.findViewById(R.id.etClientEmail);
        mEtPhone = view.findViewById(R.id.etClientPhone);

        populateSummary();

        return view;
    }

    private void populateSummary() {
        if (!(getActivity() instanceof SmartBookingWizardActivity)) return;
        SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();

        if (act.getSelectedBranch() != null) {
            mTvBranch.setText(act.getSelectedBranch().name);
        }
        if (act.getSelectedService() != null) {
            mTvService.setText("Service: " + act.getSelectedService().name +
                    " (" + CurrencyFormatter.formatLkr(act.getSelectedService().priceLkr) + ")");
        }
        if (act.getSelectedStylist() != null) {
            mTvStylist.setText("Stylist: " + act.getSelectedStylist().name +
                    " (" + act.getSelectedStylist().roleTitle + ")");
        } else {
            mTvStylist.setText("Stylist: Any Available Stylist");
        }

        int totalMins = act.calculateTotalDurationMinutes();
        TimeSlot slot = act.getSelectedSlot();
        if (slot != null) {
            long endMs = slot.startMillis + (totalMins * 60L * 1000L);
            mTvTime.setText("Time: " + mDateFormat.format(new Date(slot.startMillis)) +
                    ", " + mTimeFormat.format(new Date(slot.startMillis)) +
                    " – " + mTimeFormat.format(new Date(endMs)) +
                    " (" + totalMins + " mins)");
        } else {
            mTvTime.setText("Time: Next available slot (" + totalMins + " mins)");
        }

        double total = act.calculateTotalPrice();
        mTvTotal.setText("Total Amount: " + CurrencyFormatter.formatLkr(total));

        if (!act.getSelectedAddons().isEmpty()) {
            StringBuilder sb = new StringBuilder("Add-Ons: ");
            for (int i = 0; i < act.getSelectedAddons().size(); i++) {
                AddOnService a = act.getSelectedAddons().get(i);
                sb.append(a.name).append(" (+").append(CurrencyFormatter.formatLkr(a.priceLkr)).append(")");
                if (i < act.getSelectedAddons().size() - 1) sb.append(", ");
            }
            mTvAddons.setText(sb.toString());
        } else {
            mTvAddons.setText("Add-Ons: None");
        }

        if (!act.getCustomerName().isEmpty()) mEtName.setText(act.getCustomerName());
        if (!act.getCustomerEmail().isEmpty()) mEtEmail.setText(act.getCustomerEmail());
        if (!act.getCustomerPhone().isEmpty()) mEtPhone.setText(act.getCustomerPhone());
    }

    public boolean validateAndSaveCustomerInfo() {
        String name = mEtName.getText().toString().trim();
        String email = mEtEmail.getText().toString().trim();
        String phone = mEtPhone.getText().toString().trim();

        if (name.isEmpty()) {
            mEtName.setError("Client name is required");
            mEtName.requestFocus();
            return false;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mEtEmail.setError("Enter a valid email address");
            mEtEmail.requestFocus();
            return false;
        }
        if (phone.length() < 7) {
            mEtPhone.setError("Enter a valid phone number");
            mEtPhone.requestFocus();
            return false;
        }

        if (getActivity() instanceof SmartBookingWizardActivity) {
            ((SmartBookingWizardActivity) getActivity()).setCustomerDetails(name, email, phone);
        }
        return true;
    }
}
