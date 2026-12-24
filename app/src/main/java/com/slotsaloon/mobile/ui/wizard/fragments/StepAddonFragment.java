package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.ui.adapters.AddonAdapter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.ArrayList;
import java.util.List;

public class StepAddonFragment extends Fragment {
    private RecyclerView mRvAddons;
    private AddonAdapter mAdapter;
    private final List<AddOnService> mAddonsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_addon, container, false);

        mRvAddons = view.findViewById(R.id.rvAddons);
        mRvAddons.setLayoutManager(new LinearLayoutManager(requireContext()));

        setupAddons();
        mAdapter = new AddonAdapter(mAddonsList, (addon, isChecked) -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).toggleAddon(addon, isChecked);
            }
        });
        mRvAddons.setAdapter(mAdapter);

        return view;
    }

    private void setupAddons() {
        mAddonsList.clear();
        mAddonsList.add(new AddOnService("add_01", "Olaplex No.1 & No.2 Bond Multiplier",
                "Rebuilds broken disulfide bonds during color processing.", 1800.00, 15));
        mAddonsList.add(new AddOnService("add_02", "Aromatic Scalp Exfoliation Scrub",
                "Botanical tea tree & sea salt clarifying scrub removing sebum buildup.", 1200.00, 15));
        mAddonsList.add(new AddOnService("add_03", "Custom Gloss Glaze & Toner Refresh",
                "Neutralizes unwanted yellow brass tones and adds glass-like shine.", 2200.00, 20));
        mAddonsList.add(new AddOnService("add_04", "Intense Collagen Moisture Mask",
                "Deep hydration repair for damaged hair cuticles.", 1500.00, 15));

        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            for (AddOnService a : mAddonsList) {
                a.isSelected = act.isAddonSelected(a.id);
            }
        }
    }
}
