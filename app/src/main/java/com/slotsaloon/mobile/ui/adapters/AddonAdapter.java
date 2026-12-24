package com.slotsaloon.mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AddOnService;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.util.List;

public class AddonAdapter extends RecyclerView.Adapter<AddonAdapter.AddonViewHolder> {
    private final List<AddOnService> mAddons;

    public interface OnAddonToggleListener {
        void onAddonToggle(AddOnService addon, boolean isChecked);
    }

    private final OnAddonToggleListener mListener;

    public AddonAdapter(List<AddOnService> addons, OnAddonToggleListener listener) {
        mAddons = addons;
        mListener = listener;
    }

    @NonNull
    @Override
    public AddonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_addon, parent, false);
        return new AddonViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AddonViewHolder holder, int position) {
        AddOnService a = mAddons.get(position);
        holder.tvName.setText(a.name);
        holder.tvDesc.setText(a.description + " (+" + a.durationMinutes + "m)");
        holder.tvPrice.setText("+ " + CurrencyFormatter.formatLkr(a.priceLkr));

        holder.cbAddon.setOnCheckedChangeListener(null);
        holder.cbAddon.setChecked(a.isSelected);
        holder.itemView.setBackgroundResource(
                a.isSelected ? R.drawable.bg_card_selected : R.drawable.bg_card_obsidian
        );

        holder.cbAddon.setOnCheckedChangeListener((buttonView, isChecked) -> {
            a.isSelected = isChecked;
            holder.itemView.setBackgroundResource(
                    isChecked ? R.drawable.bg_card_selected : R.drawable.bg_card_obsidian
            );
            if (mListener != null) {
                mListener.onAddonToggle(a, isChecked);
            }
        });

        holder.itemView.setOnClickListener(v -> holder.cbAddon.setChecked(!holder.cbAddon.isChecked()));
    }

    @Override
    public int getItemCount() {
        return mAddons.size();
    }

    static class AddonViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbAddon;
        TextView tvName;
        TextView tvDesc;
        TextView tvPrice;

        public AddonViewHolder(@NonNull View itemView) {
            super(itemView);
            cbAddon = itemView.findViewById(R.id.cbAddon);
            tvName = itemView.findViewById(R.id.tvAddonName);
            tvDesc = itemView.findViewById(R.id.tvAddonDesc);
            tvPrice = itemView.findViewById(R.id.tvAddonPrice);
        }
    }
}
