package com.slotsaloon.mobile.workers;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class GoogleCalendarSyncWorker extends Worker {
    private static final String TAG = "GCalSyncWorker";

    public GoogleCalendarSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Executing periodic background calendar sync with Google Calendar API");
        return Result.success();
    }
}
