package com.slotsaloon.mobile.ui.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private final List<Booking> mBookings;
    private final SimpleDateFormat mTimeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
    private final SimpleDateFormat mDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }

    private final OnBookingClickListener mListener;

    public BookingAdapter(List<Booking> bookings, OnBookingClickListener listener) {
        mBookings = bookings;
        mListener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking b = mBookings.get(position);
        Context ctx = holder.itemView.getContext();
        SalonRepository repo = SalonRepository.getInstance(ctx);

        String serviceName = repo.getServiceName(b.serviceId);
        String staffName = repo.getStaffName(b.staffId);

        holder.tvCustomer.setText(b.customerName != null ? b.customerName : "Walk-In Client");
        holder.tvService.setText(serviceName + " • " + staffName);
        holder.tvTime.setText(
                mDateFormat.format(new Date(b.startTimeMillis)) + " • " +
                mTimeFormat.format(new Date(b.startTimeMillis)) + " - " +
                mTimeFormat.format(new Date(b.endTimeMillis))
        );
        holder.tvPrice.setText(CurrencyFormatter.formatLkr(b.servicePriceLkr));

        AppointmentStatus status = b.status != null ? b.status : AppointmentStatus.CONFIRMED;
        holder.tvStatus.setText(status.name());
        if (status == AppointmentStatus.CONFIRMED) {
            holder.tvStatus.setTextColor(Color.parseColor("#10B981"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_success);
        } else if (status == AppointmentStatus.COMPLETED) {
            holder.tvStatus.setTextColor(Color.parseColor("#3B82F6"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_info);
        } else if (status == AppointmentStatus.CANCELLED) {
            holder.tvStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_danger);
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#F59E0B"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_warning);
        }

        holder.itemView.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onBookingClick(b);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mBookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomer;
        TextView tvService;
        TextView tvTime;
        TextView tvPrice;
        TextView tvStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomer = itemView.findViewById(R.id.tvCustomerName);
            tvService = itemView.findViewById(R.id.tvServiceName);
            tvTime = itemView.findViewById(R.id.tvTimeRange);
            tvPrice = itemView.findViewById(R.id.tvPriceLkr);
            tvStatus = itemView.findViewById(R.id.tvBookingStatus);
        }
    }
}
