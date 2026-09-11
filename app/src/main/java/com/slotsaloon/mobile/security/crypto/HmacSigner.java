package com.slotsaloon.mobile.security.crypto;

import android.util.Base64;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class HmacSigner {
    private static final String HMAC_SHA256 = "HmacSHA256";

    public static String sign(String message, byte[] secretKey) throws Exception {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        SecretKeySpec keySpec = new SecretKeySpec(secretKey, HMAC_SHA256);
        mac.init(keySpec);
        byte[] rawHmac = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(rawHmac, Base64.NO_WRAP);
    }

    public static boolean verify(String message, String signature, byte[] secretKey) throws Exception {
        String expected = sign(message, secretKey);
        return expected.equals(signature);
    }
}
