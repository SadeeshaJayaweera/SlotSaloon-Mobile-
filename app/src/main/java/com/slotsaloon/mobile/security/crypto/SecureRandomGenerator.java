package com.slotsaloon.mobile.security.crypto;

import android.util.Base64;
import java.security.SecureRandom;

public class SecureRandomGenerator {
    private static final SecureRandom sRandom = new SecureRandom();

    public static String generateToken(int byteLength) {
        byte[] bytes = new byte[byteLength];
        sRandom.nextBytes(bytes);
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    public static byte[] generateRandomBytes(int length) {
        byte[] bytes = new byte[length];
        sRandom.nextBytes(bytes);
        return bytes;
    }
}
