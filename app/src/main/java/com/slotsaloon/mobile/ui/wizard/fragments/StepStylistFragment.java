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
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.StaffAdapter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.List;

public class StepStylistFragment extends Fragment {
    private View mCardAnyStylist;
    private RecyclerView mRvStylists;
    private StaffAdapter mAdapter;
    private List<Staff> mStaffList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_stylist, container, false);

        mCardAnyStylist = view.findViewById(R.id.cardAnyStylist);
        mRvStylists = view.findViewById(R.id.rvStylistList);

        mStaffList = SalonRepository.getInstance(requireContext()).getStaffList();

        mCardAnyStylist.setOnClickListener(v -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).setSelectedStylist(null);
            }
            mCardAnyStylist.setBackgroundResource(R.drawable.bg_card_selected);
            if (mAdapter != null) mAdapter.setSelectedStaffId(null);
        });

        mRvStylists.setLayoutManager(new LinearLayoutManager(requireContext()));
        mAdapter = new StaffAdapter(mStaffList, staff -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).setSelectedStylist(staff);
            }
            mCardAnyStylist.setBackgroundResource(R.drawable.bg_card_obsidian);
        });
        mRvStylists.setAdapter(mAdapter);

        // Restore selection highlight
        if (getActivity() instanceof SmartBookingWizardActivity) {
            Staff current = ((SmartBookingWizardActivity) getActivity()).getSelectedStylist();
            if (current == null) {
                mCardAnyStylist.setBackgroundResource(R.drawable.bg_card_selected);
                mAdapter.setSelectedStaffId(null);
            } else {
                mCardAnyStylist.setBackgroundResource(R.drawable.bg_card_obsidian);
                mAdapter.setSelectedStaffId(current.id);
            }
        }

        return view;
    }
}
