package com.slotsaloon.mobile.security.crypto;

import com.google.gson.Gson;
import java.io.Serializable;

public class EncryptedPayload implements Serializable {
    private static final long serialVersionUID = 1L;

    public final int version;
    public final String keyAlias;
    public final String algorithm;
    public final String ivBase64;
    public final String ciphertextBase64;
    public final String authTagBase64;
    public final String associatedData;
    public final long timestamp;

    public EncryptedPayload(int version, String keyAlias, String algorithm,
                            String ivBase64, String ciphertextBase64,
                            String authTagBase64, String associatedData, long timestamp) {
        this.version = version;
        this.keyAlias = keyAlias;
        this.algorithm = algorithm;
        this.ivBase64 = ivBase64;
        this.ciphertextBase64 = ciphertextBase64;
        this.authTagBase64 = authTagBase64;
        this.associatedData = associatedData;
        this.timestamp = timestamp;
    }

    public String toJson() {
        return new Gson().toJson(this);
    }

    public static EncryptedPayload fromJson(String json) {
        return new Gson().fromJson(json, EncryptedPayload.class);
    }
}
