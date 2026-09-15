package com.slotsaloon.mobile.integrations;

import android.util.Log;
import com.slotsaloon.mobile.integrations.model.SquareSyncModel;

public class SquareSyncService {
    private static final String TAG = "SquareSync";

    public static boolean syncAppointmentToSquare(SquareSyncModel model) {
        Log.i(TAG, "Syncing appointment to Square POS: " + model.squareBookingId);
        return true;
    }
}
