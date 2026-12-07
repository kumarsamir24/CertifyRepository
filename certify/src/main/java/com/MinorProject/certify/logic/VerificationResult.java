package com.MinorProject.certify.logic;

/** The answer of the certificate check: a status (VERIFIED, PENDING or REJECTED) and a short note. */
public class VerificationResult {
    private final String status;
    private final String note;

    public VerificationResult(String status, String note) {
        this.status = status;
        this.note = note;
    }

    public String getStatus() { return status; }
    public String getNote() { return note; }
}
