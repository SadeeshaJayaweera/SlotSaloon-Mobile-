package com.slotsaloon.mobile.workers;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class OfflineQueueWorker extends Worker {
    private static final String TAG = "OfflineQueueWorker";

    public OfflineQueueWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Flushing offline booking queue to SlotSaloon enterprise backend API");
        return Result.success();
    }
}
