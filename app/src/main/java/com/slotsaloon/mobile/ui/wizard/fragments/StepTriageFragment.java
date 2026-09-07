package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.ui.views.SignaturePadView;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;

public class StepTriageFragment extends Fragment {
    private View mLlPatchTest;
    private CheckBox mCbPatchTest;
    private RadioGroup mRgAllergy;
    private SignaturePadView mSignaturePad;
    private Button mBtnClearSig;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_triage, container, false);

        mLlPatchTest = view.findViewById(R.id.llPatchTestWarning);
        mCbPatchTest = view.findViewById(R.id.cbPatchTestAcknowledged);
        mRgAllergy = view.findViewById(R.id.rgAllergy);
        mSignaturePad = view.findViewById(R.id.signaturePad);
        mBtnClearSig = view.findViewById(R.id.btnClearSignature);

        mBtnClearSig.setOnClickListener(v -> mSignaturePad.clear());

        mRgAllergy.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAllergyYes) {
                Toast.makeText(requireContext(), "⚠️ Caution: Severe allergy reported. Contraindication alert triggered.", Toast.LENGTH_LONG).show();
            }
        });

        // Determine if patch test applies based on service
        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            boolean patchTest = act.getSelectedService() != null && act.getSelectedService().requiresPatchTest;
            mLlPatchTest.setVisibility(patchTest ? View.VISIBLE : View.GONE);
        }

        return view;
    }

    public boolean validateTriage() {
        if (mRgAllergy.getCheckedRadioButtonId() == R.id.rbAllergyYes) {
            Toast.makeText(requireContext(), "Cannot proceed: Hair color allergy is contraindicated.", Toast.LENGTH_LONG).show();
            return false;
        }

        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            if (act.getSelectedService() != null && act.getSelectedService().requiresPatchTest) {
                if (!mCbPatchTest.isChecked()) {
                    Toast.makeText(requireContext(), "Please acknowledge the 48-hour patch test requirement.", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        }
        return true;
    }
}
