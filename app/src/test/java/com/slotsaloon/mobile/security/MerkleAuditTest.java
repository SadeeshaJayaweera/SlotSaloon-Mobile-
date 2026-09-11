package com.slotsaloon.mobile.security;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.security.audit.MerkleTree;
import com.slotsaloon.mobile.security.audit.Sha256Hasher;
import java.util.Arrays;
import java.util.List;

public class MerkleAuditTest {

    @Test
    public void testMerkleTreeRootCalculationAndLeafMembership() {
        String leaf1 = Sha256Hasher.hash("event:client_booking_created:b001");
        String leaf2 = Sha256Hasher.hash("event:client_waiver_signed:w001");
        String leaf3 = Sha256Hasher.hash("event:staff_assigned:s001");
        String leaf4 = Sha256Hasher.hash("event:payment_captured:p001");

        List<String> leaves = Arrays.asList(leaf1, leaf2, leaf3, leaf4);
        MerkleTree tree = new MerkleTree(leaves);

        String root = tree.getRoot();
        assertNotNull(root);
        assertEquals(64, root.length()); // SHA-256 hex string

        assertTrue(tree.verifyLeaf(leaf1));
        assertTrue(tree.verifyLeaf(leaf2));
        assertFalse(tree.verifyLeaf(Sha256Hasher.hash("tampered_non_existent_event")));
    }
}
