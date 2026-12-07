package com.MinorProject.certify.logic;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Checks a certificate by its credential ID.
 *
 * DEMO RULES:
 *   - ID found in the registry below            -> VERIFIED
 *   - ID looks right (AWS-2024-ABC123) but unknown -> PENDING  (an admin can approve or reject it later)
 *   - ID does not look right                    -> REJECTED
 *
 * FUTURE: replace the registry with a call to the company that issued the certificate
 * (AWS, Google, Microsoft ...) or with a table in your database.
 */
public class CertificateVerifier {

    public static final String VERIFIED = "VERIFIED";
    public static final String PENDING = "PENDING";
    public static final String REJECTED = "REJECTED";

    // Known demo credentials: ID -> issuer
    private static final Map<String, String> REGISTRY = new HashMap<>();
    static {
        REGISTRY.put("AWS-2024-SAA7X2", "Amazon Web Services");
        REGISTRY.put("GCP-2023-ACE91Q", "Google Cloud");
        REGISTRY.put("MSFT-2024-AZ9001", "Microsoft");
        REGISTRY.put("NPTEL-2023-DS4821", "NPTEL");
        REGISTRY.put("META-2024-FE5521", "Meta");
    }

    // 2-6 letters, a dash, 4 digits, a dash, 4-10 letters or digits
    private static final Pattern LOOKS_VALID = Pattern.compile("^[A-Z]{2,6}-\\d{4}-[A-Z0-9]{4,10}$");

    public static VerificationResult verify(String credentialId) {
        String id = credentialId == null ? "" : credentialId.trim().toUpperCase();

        if (REGISTRY.containsKey(id)) {
            return new VerificationResult(VERIFIED, "Matched the issuer record (" + REGISTRY.get(id) + ").");
        }
        if (LOOKS_VALID.matcher(id).matches()) {
            return new VerificationResult(PENDING, "The ID format is valid but it is not in the demo list. Waiting for a manual check by the hiring team.");
        }
        return new VerificationResult(REJECTED, "Credential ID format not recognised. Check the ID printed on your certificate.");
    }
}
