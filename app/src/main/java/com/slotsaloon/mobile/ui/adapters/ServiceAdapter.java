package com.slotsaloon.mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.util.List;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder> {
    private final List<Service> mServices;
    private String mSelectedServiceId;

    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    private final OnServiceClickListener mListener;

    public ServiceAdapter(List<Service> services, OnServiceClickListener listener) {
        mServices = services;
        mListener = listener;
    }

    public void setSelectedServiceId(String serviceId) {
        mSelectedServiceId = serviceId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service svc = mServices.get(position);
        holder.tvName.setText(svc.name);
        holder.tvCategory.setText(svc.category != null ? svc.category.toUpperCase() : "GENERAL");
        holder.tvDescription.setText(svc.description != null ? svc.description : "");
        holder.tvDuration.setText("⏱ " + svc.durationMinutes + " mins");
        holder.tvPrice.setText(CurrencyFormatter.formatLkr(svc.priceLkr));

        holder.tvPatchTestBadge.setVisibility(svc.requiresPatchTest ? View.VISIBLE : View.GONE);

        boolean selected = mSelectedServiceId != null && mSelectedServiceId.equals(svc.id);
        holder.itemView.setBackgroundResource(
                selected ? R.drawable.bg_card_selected : R.drawable.bg_card_obsidian
        );

        holder.itemView.setOnClickListener(v -> {
            mSelectedServiceId = svc.id;
            notifyDataSetChanged();
            if (mListener != null) {
                mListener.onServiceClick(svc);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mServices.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;
        TextView tvPatchTestBadge;
        TextView tvName;
        TextView tvDescription;
        TextView tvDuration;
        TextView tvPrice;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvServiceCategory);
            tvPatchTestBadge = itemView.findViewById(R.id.tvPatchTestBadge);
            tvName = itemView.findViewById(R.id.tvServiceName);
            tvDescription = itemView.findViewById(R.id.tvServiceDescription);
            tvDuration = itemView.findViewById(R.id.tvServiceDuration);
            tvPrice = itemView.findViewById(R.id.tvServicePrice);
        }
    }
}
