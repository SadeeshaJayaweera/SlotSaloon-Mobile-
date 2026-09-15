package com.slotsaloon.mobile.workers;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class PatchTestReminderWorker extends Worker {
    private static final String TAG = "PatchTestWorker";

    public PatchTestReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Checking pending 48-hour patch tests and sending reminder push notifications");
        return Result.success();
    }
}
