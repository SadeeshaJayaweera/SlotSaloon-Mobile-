package com.slotsaloon.mobile.ui.views;

import android.content.Context;
import android.os.Vibrator;

public class HapticFeedbackHelper {
    public static void triggerClickHaptic(Context context) {
        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) {
            v.vibrate(20);
        }
    }
}
