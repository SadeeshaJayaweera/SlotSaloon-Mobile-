package com.slotsaloon.mobile.triage.engine;

import com.slotsaloon.mobile.security.audit.Sha256Hasher;
import com.slotsaloon.mobile.security.crypto.RsaSigner;
import com.slotsaloon.mobile.triage.model.DigitalWaiver;

public class DigitalWaiverManager {
    public static DigitalWaiver signWaiver(String customerId, String bookingId, String terms, String signatureBase64) throws Exception {
        String signatureHash = Sha256Hasher.hash(signatureBase64);
        String combinedContract = customerId + ":" + bookingId + ":" + terms + ":" + signatureHash;

        // Digital cryptographic seal
        String rsaSeal = RsaSigner.signData(combinedContract);

        DigitalWaiver waiver = new DigitalWaiver(
                "w-" + System.currentTimeMillis(),
                customerId,
                bookingId,
                terms,
                signatureBase64,
                signatureHash
        );
        return waiver;
    }
}
