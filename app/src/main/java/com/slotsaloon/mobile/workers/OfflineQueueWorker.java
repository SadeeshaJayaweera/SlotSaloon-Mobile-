package com.slotsaloon.mobile.workers;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.slotsaloon.mobile.data.local.SalonDatabase;
import com.slotsaloon.mobile.data.local.dao.BookingDao;
import com.slotsaloon.mobile.data.local.entity.BookingEntity;
import com.slotsaloon.mobile.data.model.AppointmentStatus;
import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.remote.ApiClient;
import com.slotsaloon.mobile.data.remote.SalonApiService;
import java.util.List;
import retrofit2.Response;

/**
 * OfflineQueueWorker — Reads unsynced local bookings from Room SQLite
 * and pushes them idempotently to the SlotSaloon backend API.
 */
public class OfflineQueueWorker extends Worker {
    private static final String TAG = "OfflineQueueWorker";

    public OfflineQueueWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        try {
            BookingDao dao = SalonDatabase.getInstance(ctx).bookingDao();
            List<BookingEntity> unsynced = dao.getUnsyncedBookings();
            if (unsynced == null || unsynced.isEmpty()) {
                return Result.success();
            }

            SalonApiService api = ApiClient.getService(ctx);
            int syncedCount = 0;

            for (BookingEntity e : unsynced) {
                AppointmentStatus status;
                try {
                    status = AppointmentStatus.valueOf(e.status);
                } catch (Exception ignored) {
                    status = AppointmentStatus.CONFIRMED;
                }

                Booking payload = new Booking(
                        e.id, e.branchId, e.staffId, e.serviceId,
                        e.customerName, e.customerEmail, e.customerPhone,
                        e.startTimeMillis, e.endTimeMillis, status,
                        e.platformFeeLkr, e.servicePriceLkr
                );

                Response<Booking> response = api.createBooking(payload).execute();
                if (response.isSuccessful()) {
                    e.isSynced = true;
                    e.updatedAt = System.currentTimeMillis();
                    dao.updateBooking(e);
                    syncedCount++;
                } else {
                    Log.w(TAG, "Sync failed for booking " + e.id + ": HTTP " + response.code());
                }
            }

            Log.i(TAG, "Synced " + syncedCount + " / " + unsynced.size() + " offline bookings.");
            return syncedCount == unsynced.size() ? Result.success() : Result.retry();
        } catch (Exception ex) {
            Log.w(TAG, "Offline queue flush deferred (backend unreachable): " + ex.getMessage());
            return Result.retry();
        }
    }
}
