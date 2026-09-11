package com.slotsaloon.mobile.security.auth;

import android.content.Context;
import com.slotsaloon.mobile.security.storage.SecureStorage;

public class AuthTokenManager {
    private static final String KEY_ACCESS_TOKEN = "jwt_access_token";
    private static final String KEY_REFRESH_TOKEN = "jwt_refresh_token";
    private static final String KEY_EXPIRES_AT = "jwt_expires_at";

    private final SecureStorage mStorage;

    public AuthTokenManager(Context context) {
        mStorage = SecureStorage.getInstance(context);
    }

    public void saveTokens(String accessToken, String refreshToken, long expiresInSeconds) {
        long expiresAt = System.currentTimeMillis() + (expiresInSeconds * 1000L);
        mStorage.putString(KEY_ACCESS_TOKEN, accessToken);
        mStorage.putString(KEY_REFRESH_TOKEN, refreshToken);
        mStorage.putString(KEY_EXPIRES_AT, String.valueOf(expiresAt));
    }

    public String getAccessToken() {
        return mStorage.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getRefreshToken() {
        return mStorage.getString(KEY_REFRESH_TOKEN, null);
    }

    public boolean isAccessTokenExpired() {
        String expiresAtStr = mStorage.getString(KEY_EXPIRES_AT, "0");
        long expiresAt = Long.parseLong(expiresAtStr);
        return System.currentTimeMillis() > (expiresAt - 30000); // 30s grace window
    }

    public void clearTokens() {
        mStorage.remove(KEY_ACCESS_TOKEN);
        mStorage.remove(KEY_REFRESH_TOKEN);
        mStorage.remove(KEY_EXPIRES_AT);
    }
}
