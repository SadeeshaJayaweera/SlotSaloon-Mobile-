package com.slotsaloon.mobile.security;

import android.content.Context;

public class DeviceIntegrityManager {
    public static class IntegrityResult {
        public final boolean isSecure;
        public final boolean isRooted;
        public final boolean isEmulator;
        public final String summary;

        public IntegrityResult(boolean isSecure, boolean isRooted, boolean isEmulator, String summary) {
            this.isSecure = isSecure;
            this.isRooted = isRooted;
            this.isEmulator = isEmulator;
            this.summary = summary;
        }
    }

    public static IntegrityResult evaluateDevice(Context context) {
        boolean rooted = SecurityGuard.isDeviceRooted();
        boolean emulator = SecurityGuard.isRunningOnEmulator();
        boolean secure = !rooted;
        String summary = secure ? "Device meets Zero-Trust security threshold" : "Device integrity compromised";
        return new IntegrityResult(secure, rooted, emulator, summary);
    }
}
