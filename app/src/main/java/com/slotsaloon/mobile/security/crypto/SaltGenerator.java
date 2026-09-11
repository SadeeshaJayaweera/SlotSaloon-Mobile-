package com.slotsaloon.mobile.security.crypto;

import java.security.SecureRandom;

public class SaltGenerator {
    public static byte[] createSalt(int size) {
        byte[] salt = new byte[size];
        new SecureRandom().nextBytes(salt);
        return salt;
    }
}
