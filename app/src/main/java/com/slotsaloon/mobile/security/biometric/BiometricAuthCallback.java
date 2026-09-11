package com.slotsaloon.mobile.security.biometric;

public interface BiometricAuthCallback {
    void onAuthSuccess();
    void onAuthFailed(String errorMessage);
    void onAuthError(int errorCode, CharSequence errString);
}
