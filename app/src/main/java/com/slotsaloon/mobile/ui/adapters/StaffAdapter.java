package com.slotsaloon.mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Staff;
import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {
    private final List<Staff> mStaffList;

    public interface OnStaffClickListener {
        void onStaffClick(Staff staff);
    }

    private OnStaffClickListener mListener;

    public StaffAdapter(List<Staff> staffList, OnStaffClickListener listener) {
        mStaffList = staffList;
        mListener = listener;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_staff, parent, false);
        return new StaffViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        Staff staff = mStaffList.get(position);
        holder.tvName.setText(staff.name);
        holder.tvRole.setText(staff.roleTitle != null ? staff.roleTitle : "Stylist");
        holder.tvRating.setText(String.format(java.util.Locale.US, "★ %.1f (%d reviews)", staff.rating, staff.reviewsCount));
        holder.tvCommission.setText(String.format(java.util.Locale.US, "%.0f%% Comm", staff.commissionRate * 100));

        // Initials avatar
        String initials = "";
        if (staff.name != null) {
            String[] parts = staff.name.split(" ");
            for (String p : parts) {
                if (!p.isEmpty()) initials += p.substring(0, 1).toUpperCase();
            }
        }
        holder.tvAvatar.setText(initials.isEmpty() ? "ST" : initials);

        holder.itemView.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onStaffClick(staff);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mStaffList.size();
    }

    static class StaffViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar;
        TextView tvName;
        TextView tvRole;
        TextView tvRating;
        TextView tvCommission;

        public StaffViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvStaffAvatar);
            tvName = itemView.findViewById(R.id.tvStaffName);
            tvRole = itemView.findViewById(R.id.tvStaffRole);
            tvRating = itemView.findViewById(R.id.tvStaffRating);
            tvCommission = itemView.findViewById(R.id.tvStaffCommission);
        }
    }
}
