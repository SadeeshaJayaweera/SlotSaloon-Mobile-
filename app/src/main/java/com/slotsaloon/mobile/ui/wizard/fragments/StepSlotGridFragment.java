package com.slotsaloon.mobile.ui.wizard.fragments;

import android.app.DatePickerDialog;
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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StepSlotGridFragment extends Fragment {
    private TextView mTvDateDisplay;
    private RecyclerView mRvSlots;
    private SlotAdapter mAdapter;
    private final Calendar mSelectedDate = Calendar.getInstance();
    private final SimpleDateFormat mDateFormat = new SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_slot_grid, container, false);

        mTvDateDisplay = view.findViewById(R.id.tvSelectedDateDisplay);
        mRvSlots = view.findViewById(R.id.rvSlotsGrid);

        // If user previously picked a slot, sync the displayed date to it
        if (getActivity() instanceof SmartBookingWizardActivity) {
            TimeSlot prev = ((SmartBookingWizardActivity) getActivity()).getSelectedSlot();
            if (prev != null) {
                mSelectedDate.setTimeInMillis(prev.startMillis);
            }
        }

        mTvDateDisplay.setOnClickListener(v -> showDatePicker());
        mRvSlots.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        loadAvailableSlots();

        return view;
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    mSelectedDate.set(Calendar.YEAR, year);
                    mSelectedDate.set(Calendar.MONTH, month);
                    mSelectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    loadAvailableSlots();
                },
                mSelectedDate.get(Calendar.YEAR),
                mSelectedDate.get(Calendar.MONTH),
                mSelectedDate.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000L);
        dialog.show();
    }

    private void loadAvailableSlots() {
        Calendar cal = (Calendar) mSelectedDate.clone();
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long dayStart = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 19);
        long dayEnd = cal.getTimeInMillis();

        SalonRepository repo = SalonRepository.getInstance(requireContext());
        List<Booking> existing = repo.getBookings();
        int chairs = Math.max(2, repo.getStaffList().size());
        int durationMinutes = 45;

        if (getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            if (act.getSelectedService() != null) {
                durationMinutes = act.getSelectedService().durationMinutes;
            }
        }

        List<TimeSlot> slots = MultiResourceScheduler.calculateAvailableSlots(
                dayStart, dayEnd, durationMinutes, existing, chairs
        );

        mTvDateDisplay.setText("📅 " + mDateFormat.format(mSelectedDate.getTime()) +
                " • " + slots.size() + " slots (Tap to change)");

        mAdapter = new SlotAdapter(slots, slot -> {
            if (getActivity() instanceof SmartBookingWizardActivity) {
                ((SmartBookingWizardActivity) getActivity()).setSelectedSlot(slot);
            }
        });
        mRvSlots.setAdapter(mAdapter);

        if (!slots.isEmpty() && getActivity() instanceof SmartBookingWizardActivity) {
            SmartBookingWizardActivity act = (SmartBookingWizardActivity) getActivity();
            TimeSlot current = act.getSelectedSlot();
            int matchIdx = 0;
            if (current != null) {
                for (int i = 0; i < slots.size(); i++) {
                    if (slots.get(i).startMillis == current.startMillis) {
                        matchIdx = i;
                        break;
                    }
                }
            }
            act.setSelectedSlot(slots.get(matchIdx));
            mAdapter.setSelectedSlotIndex(matchIdx);
        }
    }
}
