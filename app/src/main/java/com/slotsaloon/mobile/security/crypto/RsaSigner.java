package com.slotsaloon.mobile.security.crypto;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class RsaSigner {
    private static final String KEY_ALIAS_RSA = "slotsaloon_rsa_waiver_key";
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    public static void generateKeyPairIfMissing() throws Exception {
        KeyStore keyStore = KeyStoreHelper.getKeyStore();
        if (!keyStore.containsAlias(KEY_ALIAS_RSA)) {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_RSA, KeyStoreHelper.ANDROID_KEYSTORE);

            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    KEY_ALIAS_RSA,
                    KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                    .setKeySize(2048)
                    .build();

            kpg.initialize(spec);
            kpg.generateKeyPair();
        }
    }

    public static String signData(String data) throws Exception {
        generateKeyPairIfMissing();
        KeyStore keyStore = KeyStoreHelper.getKeyStore();
        PrivateKey privateKey = (PrivateKey) keyStore.getKey(KEY_ALIAS_RSA, null);

        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = signature.sign();

        return Base64.encodeToString(signatureBytes, Base64.NO_WRAP);
    }

    public static boolean verifySignature(String data, String signatureBase64) throws Exception {
        KeyStore keyStore = KeyStoreHelper.getKeyStore();
        PublicKey publicKey = keyStore.getCertificate(KEY_ALIAS_RSA).getPublicKey();

        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initVerify(publicKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = Base64.decode(signatureBase64, Base64.NO_WRAP);

        return signature.verify(signatureBytes);
    }
}
