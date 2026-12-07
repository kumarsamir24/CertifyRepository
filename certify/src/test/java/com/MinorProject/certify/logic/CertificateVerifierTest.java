package com.MinorProject.certify.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CertificateVerifierTest {

    @Test
    void knownIdIsVerifiedEvenWithSmallLettersAndSpaces() {
        assertEquals(CertificateVerifier.VERIFIED, CertificateVerifier.verify("  aws-2024-saa7x2 ").getStatus());
    }

    @Test
    void unknownButWellFormedIdIsPending() {
        assertEquals(CertificateVerifier.PENDING, CertificateVerifier.verify("ORCL-2022-OCP12345").getStatus());
    }

    @Test
    void badIdIsRejected() {
        assertEquals(CertificateVerifier.REJECTED, CertificateVerifier.verify("12345").getStatus());
        assertEquals(CertificateVerifier.REJECTED, CertificateVerifier.verify("").getStatus());
        assertEquals(CertificateVerifier.REJECTED, CertificateVerifier.verify(null).getStatus());
    }
}
