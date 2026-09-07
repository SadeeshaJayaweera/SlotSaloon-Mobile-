package com.slotsaloon.mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.BillingLedgerEntry;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.util.List;

public class LedgerAdapter extends RecyclerView.Adapter<LedgerAdapter.LedgerViewHolder> {
    private final List<BillingLedgerEntry> mEntries;

    public LedgerAdapter(List<BillingLedgerEntry> entries) {
        mEntries = entries;
    }

    @NonNull
    @Override
    public LedgerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ledger, parent, false);
        return new LedgerViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LedgerViewHolder holder, int position) {
        BillingLedgerEntry e = mEntries.get(position);
        holder.tvRef.setText("Booking: " + e.bookingId + " • " + e.id);
        if (e.isExempt) {
            holder.tvExempt.setText("✓ " + (e.exemptReason != null ? e.exemptReason : "Founding Salon Exemption"));
            holder.tvExempt.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.status_success));
            holder.tvAmount.setText("LKR 0.00 (Waived)");
        } else {
            holder.tvExempt.setText("Platform Processing Fee (Standard)");
            holder.tvExempt.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_secondary));
            holder.tvAmount.setText(CurrencyFormatter.formatLkr(e.amountLkr));
        }
    }

    @Override
    public int getItemCount() {
        return mEntries.size();
    }

    static class LedgerViewHolder extends RecyclerView.ViewHolder {
        TextView tvRef;
        TextView tvExempt;
        TextView tvAmount;

        public LedgerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRef = itemView.findViewById(R.id.tvLedgerBookingRef);
            tvExempt = itemView.findViewById(R.id.tvLedgerExemptNotice);
            tvAmount = itemView.findViewById(R.id.tvLedgerFeeAmount);
        }
    }
}
