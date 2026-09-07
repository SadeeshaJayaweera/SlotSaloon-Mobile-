package com.slotsaloon.mobile.ui.wizard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.scheduling.engine.MultiResourceScheduler;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import com.slotsaloon.mobile.ui.adapters.SlotAdapter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.Calendar;
import java.util.List;

public class StepSlotGridFragment extends Fragment {
    private TextView mTvDateDisplay;
    private RecyclerView mRvSlots;
    private SlotAdapter mAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_slot_grid, container, false);

        mTvDateDisplay = view.findViewById(R.id.tvSelectedDateDisplay);
        mRvSlots = view.findViewById(R.id.rvSlotsGrid);

        mRvSlots.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        loadAvailableSlots();

        return view;
    }

    private void loadAvailableSlots() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        long dayStart = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 19);
        long dayEnd = cal.getTimeInMillis();

        List<Booking> existing = SalonRepository.getInstance(requireContext()).getBookings();
        int durationMinutes = 45;

        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            if (act.getSelectedService() != null) {
                durationMinutes = act.getSelectedService().durationMinutes;
            }
        }

        List<TimeSlot> slots = MultiResourceScheduler.calculateAvailableSlots(dayStart, dayEnd, durationMinutes, existing, 4);

        mAdapter = new SlotAdapter(slots, slot -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).setSelectedSlot(slot);
            }
        });
        mRvSlots.setAdapter(mAdapter);

        if (!slots.isEmpty() && getActivity() instanceof SmartBookingWizardActivity) {
            ((SmartBookingWizardActivity) getActivity()).setSelectedSlot(slots.get(0));
        }
    }
}
