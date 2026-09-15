package com.slotsaloon.mobile.integrations;

import android.util.Log;
import com.slotsaloon.mobile.integrations.model.FreshaSyncModel;

public class FreshaConnector {
    private static final String TAG = "FreshaConnector";

    public static boolean syncAppointmentToFresha(FreshaSyncModel model) {
        Log.i(TAG, "Syncing appointment to Fresha platform: " + model.freshaAppointmentId);
        return true;
    }
}
