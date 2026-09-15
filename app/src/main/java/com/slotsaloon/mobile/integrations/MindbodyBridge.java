package com.slotsaloon.mobile.integrations;

import android.util.Log;
import com.slotsaloon.mobile.integrations.model.MindbodySyncModel;

public class MindbodyBridge {
    private static final String TAG = "MindbodyBridge";

    public static boolean syncAppointmentToMindbody(MindbodySyncModel model) {
        Log.i(TAG, "Syncing booking to Mindbody studio: " + model.mindbodyAppointmentId);
        return true;
    }
}
