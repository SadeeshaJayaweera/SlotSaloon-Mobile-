package com.slotsaloon.mobile.security;

import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AesGcmCipherTest {

    @Test
    public void testAesGcmEncryptionDecryptionRoundTrip() throws Exception {
        byte[] keyBytes = new byte[32]; // 256 bits
        new SecureRandom().nextBytes(keyBytes);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        byte[] iv = new byte[12]; // 96 bits IV
        new SecureRandom().nextBytes(iv);

        String sampleText = "SlotSaloon-Zero-Trust-Secret-Client-PII";
        String aad = "context:client-waiver-48h";

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
        byte[] ciphertext = cipher.doFinal(sampleText.getBytes(StandardCharsets.UTF_8));

        assertNotNull(ciphertext);
        assertTrue(ciphertext.length > 0);

        Cipher decryptCipher = Cipher.getInstance("AES/GCM/NoPadding");
        decryptCipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        decryptCipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
        byte[] decrypted = decryptCipher.doFinal(ciphertext);

        assertEquals(sampleText, new String(decrypted, StandardCharsets.UTF_8));
    }
}
