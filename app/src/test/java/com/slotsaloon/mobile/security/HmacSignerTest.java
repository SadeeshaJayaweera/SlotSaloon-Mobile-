package com.slotsaloon.mobile.security;

import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class HmacSignerTest {

    @Test
    public void testHmacVerificationAndTamperDetection() throws Exception {
        byte[] secret = "enterprise-salon-hmac-secret-key-32b".getBytes(StandardCharsets.UTF_8);
        String payload = "appointment_id:ss-9901|timestamp:1789123000|fee:50.00";

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        assertNotNull(signature);
        assertEquals(32, signature.length);

        // Verification of unaltered payload
        Mac verifier = Mac.getInstance("HmacSHA256");
        verifier.init(new SecretKeySpec(secret, "HmacSHA256"));
        byte[] checkSig = verifier.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        assertArrayEquals(signature, checkSig);

        // Tampered payload must fail
        String tampered = "appointment_id:ss-9901|timestamp:1789123000|fee:0.00";
        byte[] tamperedSig = verifier.doFinal(tampered.getBytes(StandardCharsets.UTF_8));
        assertFalse(java.util.Arrays.equals(signature, tamperedSig));
    }
}
