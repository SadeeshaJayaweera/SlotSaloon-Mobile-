package com.slotsaloon.mobile.security.audit;

import android.content.Context;
import android.util.Log;

public class AuditTamperDetector {
    private static final String TAG = "TamperDetector";

    public static boolean checkAuditIntegrity(Context context) {
        boolean valid = AuditLedger.getInstance(context).verifyLedgerIntegrity();
        if (!valid) {
            Log.e(TAG, "CRITICAL: Merkle audit ledger integrity verification failed! Tampering suspected.");
        } else {
            Log.i(TAG, "Audit ledger integrity confirmed.");
        }
        return valid;
    }
}
