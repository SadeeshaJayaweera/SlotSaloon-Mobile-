package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.ServiceAdapter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.ArrayList;
import java.util.List;

public class StepBranchServiceFragment extends Fragment {
    private Spinner mSpBranches;
    private RecyclerView mRvServices;
    private ServiceAdapter mAdapter;
    private List<Branch> mBranches;
    private List<Service> mServices;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_branch_service, container, false);
        mSpBranches = view.findViewById(R.id.spBranches);
        mRvServices = view.findViewById(R.id.rvWizardServices);

        SalonRepository repo = SalonRepository.getInstance(requireContext());
        mBranches = repo.getBranches();
        mServices = repo.getServices();

        setupBranchSpinner();
        setupServicesRecycler();

        return view;
    }

    private void setupBranchSpinner() {
        List<String> branchNames = new ArrayList<>();
        int preselect = 0;
        Branch current = (getActivity() instanceof SmartBookingWizardActivity)
                ? ((SmartBookingWizardActivity) getActivity()).getSelectedBranch()
                : null;

        for (int i = 0; i < mBranches.size(); i++) {
            Branch b = mBranches.get(i);
            branchNames.add(b.name + " (" + b.address + ")");
            if (current != null && b.id.equals(current.id)) {
                preselect = i;
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                branchNames
        );
        mSpBranches.setAdapter(spinnerAdapter);
        mSpBranches.setSelection(preselect);

        mSpBranches.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (getActivity() instanceof SmartBookingWizardActivity) {
                    ((SmartBookingWizardActivity) getActivity()).setSelectedBranch(mBranches.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupServicesRecycler() {
        mRvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        mAdapter = new ServiceAdapter(mServices, service -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).setSelectedService(service);
            }
        });
        mRvServices.setAdapter(mAdapter);

        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            Service current = act.getSelectedService();
            if (current == null && !mServices.isEmpty()) {
                current = mServices.get(0);
                act.setSelectedService(current);
            }
            if (current != null) {
                mAdapter.setSelectedServiceId(current.id);
            }
        }
    }
}
