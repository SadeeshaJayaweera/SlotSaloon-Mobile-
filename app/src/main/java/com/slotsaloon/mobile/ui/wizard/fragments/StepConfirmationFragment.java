package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;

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
            mTvService.setText("Service: " + act.getSelectedService().name);
        }
        if (act.getSelectedStylist() != null) {
            mTvStylist.setText("Stylist: " + act.getSelectedStylist().name + " (" + act.getSelectedStylist().roleTitle + ")");
        } else {
            mTvStylist.setText("Stylist: Any Available Stylist");
        }

        double total = act.calculateTotalPrice();
        mTvTotal.setText("Total Amount: " + CurrencyFormatter.formatLkr(total));

        if (!act.getSelectedAddons().isEmpty()) {
            StringBuilder sb = new StringBuilder("Add-Ons: ");
            for (int i = 0; i < act.getSelectedAddons().size(); i++) {
                AddOnService a = act.getSelectedAddons().get(i);
                sb.append(a.name);
                if (i < act.getSelectedAddons().size() - 1) sb.append(", ");
            }
            mTvAddons.setText(sb.toString());
        } else {
            mTvAddons.setText("Add-Ons: None");
        }
    }

    public boolean validateAndSaveCustomerInfo() {
        String name = mEtName.getText().toString().trim();
        String email = mEtEmail.getText().toString().trim();
        String phone = mEtPhone.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in all client contact details.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (getActivity() instanceof SmartBookingWizardActivity) {
            ((SmartBookingWizardActivity) getActivity()).setCustomerDetails(name, email, phone);
        }
        return true;
    }
}
