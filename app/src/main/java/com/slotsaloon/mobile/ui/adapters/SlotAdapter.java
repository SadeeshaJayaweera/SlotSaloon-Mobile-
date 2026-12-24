package com.slotsaloon.mobile.ui.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.SlotViewHolder> {
    private final List<TimeSlot> mSlots;
    private int mSelectedIndex = -1;
    private final SimpleDateFormat mFormat = new SimpleDateFormat("hh:mm a", Locale.US);

    public interface OnSlotClickListener {
        void onSlotClick(TimeSlot slot);
    }

    private final OnSlotClickListener mListener;

    public SlotAdapter(List<TimeSlot> slots, OnSlotClickListener listener) {
        mSlots = slots;
        mListener = listener;
    }

    public void setSelectedSlotIndex(int index) {
        mSelectedIndex = index;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_slot, parent, false);
        return new SlotViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotViewHolder holder, int position) {
        TimeSlot slot = mSlots.get(position);
        holder.tvTime.setText(mFormat.format(new Date(slot.startMillis)));

        if (position == mSelectedIndex) {
            holder.itemView.setBackgroundResource(R.drawable.btn_primary_amber);
            holder.tvTime.setTextColor(Color.parseColor("#0F172A"));
            holder.tvAvailability.setTextColor(Color.parseColor("#0F172A"));
            holder.tvAvailability.setText("Selected ✓");
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_card_obsidian);
            holder.tvTime.setTextColor(Color.parseColor("#F8FAFC"));
            holder.tvAvailability.setTextColor(Color.parseColor("#10B981"));
            holder.tvAvailability.setText("Available");
        }

        holder.itemView.setOnClickListener(v -> {
            int prev = mSelectedIndex;
            int current = holder.getAdapterPosition();
            if (current == RecyclerView.NO_POSITION) return;
            mSelectedIndex = current;
            if (prev >= 0) notifyItemChanged(prev);
            notifyItemChanged(mSelectedIndex);
            if (mListener != null) {
                mListener.onSlotClick(slot);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mSlots.size();
    }

    static class SlotViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;
        TextView tvAvailability;

        public SlotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvSlotTime);
            tvAvailability = itemView.findViewById(R.id.tvSlotAvailability);
        }
    }
}
