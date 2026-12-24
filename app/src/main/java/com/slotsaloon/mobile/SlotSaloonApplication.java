package com.slotsaloon.mobile;

import android.app.Application;
import android.util.Log;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.security.crypto.KeyManager;
import com.slotsaloon.mobile.workers.OfflineQueueWorker;
import com.slotsaloon.mobile.workers.PatchTestReminderWorker;
import java.util.concurrent.TimeUnit;

/**
 * SlotSaloonApplication — Enterprise Android Application entrypoint.
 * Bootstraps the hardware KeyStore, audit ledger, and periodic background sync workers.
 */
public class SlotSaloonApplication extends Application {
    private static final String TAG = "SlotSaloonApp";
    private static SlotSaloonApplication sInstance;

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        Log.i(TAG, "Initializing SlotSaloon Enterprise Mobile Operating System v3.0.0");

        try {
            KeyManager.getInstance(this).initializeMasterKey();
            AuditLedger.getInstance(this).verifyLedgerIntegrity();
            scheduleBackgroundWorkers();
            Log.i(TAG, "Security subsystem and WorkManager sync initialized.");
        } catch (Exception e) {
            Log.e(TAG, "Initialization error: " + e.getMessage(), e);
        }
    }

    private void scheduleBackgroundWorkers() {
        Constraints networkConstraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest offlineSync = new PeriodicWorkRequest.Builder(
                OfflineQueueWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(networkConstraints)
                .build();

        PeriodicWorkRequest patchReminders = new PeriodicWorkRequest.Builder(
                PatchTestReminderWorker.class, 6, TimeUnit.HOURS)
                .build();

        WorkManager wm = WorkManager.getInstance(this);
        wm.enqueueUniquePeriodicWork(
                "slotsaloon_offline_sync", ExistingPeriodicWorkPolicy.KEEP, offlineSync);
        wm.enqueueUniquePeriodicWork(
                "slotsaloon_patch_test_reminders", ExistingPeriodicWorkPolicy.KEEP, patchReminders);
    }

    public static SlotSaloonApplication getInstance() {
        return sInstance;
    }
}
