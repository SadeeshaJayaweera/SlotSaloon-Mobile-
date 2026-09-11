package com.slotsaloon.mobile.security.storage;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import com.slotsaloon.mobile.security.crypto.MasterKeyProvider;

public class SecureStorage {
    private static final String PREF_NAME = "slotsaloon_secure_vault";
    private static SecureStorage sInstance;
    private final SharedPreferences mPrefs;

    private SecureStorage(Context context) throws Exception {
        MasterKey masterKey = MasterKeyProvider.getMasterKey(context);
        mPrefs = EncryptedSharedPreferences.create(
                context,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static synchronized SecureStorage getInstance(Context context) {
        if (sInstance == null) {
            try {
                sInstance = new SecureStorage(context);
            } catch (Exception e) {
                throw new RuntimeException("Cannot init SecureStorage: " + e.getMessage(), e);
            }
        }
        return sInstance;
    }

    public void putString(String key, String value) {
        mPrefs.edit().putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return mPrefs.getString(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        mPrefs.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return mPrefs.getBoolean(key, defaultValue);
    }

    public void remove(String key) {
        mPrefs.edit().remove(key).apply();
    }

    public void clear() {
        mPrefs.edit().clear().apply();
    }
}
