package com.slotsaloon.mobile.security.crypto;

import android.content.Context;
import androidx.security.crypto.MasterKey;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class MasterKeyProvider {
    private static MasterKey sMasterKey;

    public static synchronized MasterKey getMasterKey(Context context) throws GeneralSecurityException, IOException {
        if (sMasterKey == null) {
            sMasterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .setRequestStrongBoxBacked(false)
                    .build();
        }
        return sMasterKey;
    }
}
