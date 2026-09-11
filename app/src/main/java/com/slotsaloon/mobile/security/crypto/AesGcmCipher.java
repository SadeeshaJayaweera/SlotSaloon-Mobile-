package com.slotsaloon.mobile.security.crypto;

import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class AesGcmCipher {
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12; // 96 bits
    private static final int GCM_TAG_LENGTH = 128; // 128 bits auth tag

    public static EncryptedPayload encrypt(String plaintext, String keyAlias, String associatedData) throws Exception {
        SecretKey secretKey = KeyStoreHelper.getOrCreateSecretKey(keyAlias);
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);

        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

        if (associatedData != null) {
            cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
        }

        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        return new EncryptedPayload(
                1,
                keyAlias,
                "AES-256-GCM",
                Base64.encodeToString(iv, Base64.NO_WRAP),
                Base64.encodeToString(ciphertext, Base64.NO_WRAP),
                "",
                associatedData,
                System.currentTimeMillis()
        );
    }

    public static String decrypt(EncryptedPayload payload) throws Exception {
        SecretKey secretKey = KeyStoreHelper.getOrCreateSecretKey(payload.keyAlias);
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);

        byte[] iv = Base64.decode(payload.ivBase64, Base64.NO_WRAP);
        byte[] ciphertext = Base64.decode(payload.ciphertextBase64, Base64.NO_WRAP);

        GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

        if (payload.associatedData != null) {
            cipher.updateAAD(payload.associatedData.getBytes(StandardCharsets.UTF_8));
        }

        byte[] decrypted = cipher.doFinal(ciphertext);
        return new String(decrypted, StandardCharsets.UTF_8);
    }
}
