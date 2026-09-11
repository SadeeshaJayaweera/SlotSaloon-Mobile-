package com.slotsaloon.mobile;

import android.app.Application;
import android.util.Log;
import com.slotsaloon.mobile.security.crypto.KeyManager;
import com.slotsaloon.mobile.security.audit.AuditLedger;

/**
 * SlotSaloonApplication — Enterprise Android Application entrypoint.
 * Bootstraps the hardware KeyStore, audit ledger, and local telemetry.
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
            // Pre-warm Keystore master keys
            KeyManager.getInstance(this).initializeMasterKey();
            // Verify Merkle audit chain integrity
            AuditLedger.getInstance(this).verifyLedgerIntegrity();
            Log.i(TAG, "Security subsystem initialized successfully.");
        } catch (Exception e) {
            Log.e(TAG, "Security initialization error: " + e.getMessage(), e);
        }
    }

    public static SlotSaloonApplication getInstance() {
        return sInstance;
    }
}
