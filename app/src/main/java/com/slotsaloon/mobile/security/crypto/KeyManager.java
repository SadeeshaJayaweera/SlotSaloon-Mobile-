package com.slotsaloon.mobile.security.crypto;

import android.content.Context;
import java.security.KeyStore;

public class KeyManager {
    public static final String MASTER_ALIAS = "slotsaloon_master_key";
    public static final String AUDIT_ALIAS = "slotsaloon_audit_key";
    public static final String SESSION_ALIAS = "slotsaloon_session_key";

    private static KeyManager sInstance;
    private final Context mContext;

    private KeyManager(Context context) {
        mContext = context.getApplicationContext();
    }

    public static synchronized KeyManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new KeyManager(context);
        }
        return sInstance;
    }

    public void initializeMasterKey() throws Exception {
        KeyStoreHelper.getOrCreateSecretKey(MASTER_ALIAS);
        KeyStoreHelper.getOrCreateSecretKey(AUDIT_ALIAS);
        KeyStoreHelper.getOrCreateSecretKey(SESSION_ALIAS);
    }

    public boolean hasKey(String alias) {
        try {
            KeyStore ks = KeyStoreHelper.getKeyStore();
            return ks.containsAlias(alias);
        } catch (Exception e) {
            return false;
        }
    }
}
