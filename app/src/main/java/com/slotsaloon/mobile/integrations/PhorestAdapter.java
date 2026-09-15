package com.slotsaloon.mobile.integrations;

import android.util.Log;
import com.slotsaloon.mobile.integrations.model.PhorestSyncModel;

public class PhorestAdapter {
    private static final String TAG = "PhorestAdapter";

    public static boolean syncAppointmentToPhorest(PhorestSyncModel model) {
        Log.i(TAG, "Syncing clinical booking to Phorest PMS: " + model.phorestId);
        return true;
    }
}
