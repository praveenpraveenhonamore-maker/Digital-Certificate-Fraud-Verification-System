package com.certverify.service;

import com.certverify.model.Cert;

/** The ONLY place a verification result is decided: SHA-256 match + database records. No AI input. */
public final class VerificationDecider {
    public static final String CAVEAT = "A scan, screenshot or re-saved copy changes the file hash, so a mismatch alone is not proof of fraud.";
    private VerificationDecider() {}

    public static final class Outcome {
        private final String result, message; private final Cert record;
        Outcome(String result, String message, Cert record) { this.result = result; this.message = message; this.record = record; }
        public String getResult() { return result; }
        public String getMessage() { return message; }
        public Cert getRecord() { return record; }
    }

    /** byHash: record whose stored hash equals the uploaded file's hash; byId: record for the supplied ID (either may be null). */
    public static Outcome decide(Cert byHash, Cert byId) {
        if (byHash != null && (byId == null || byId.getCertificateId().equals(byHash.getCertificateId()))) {
            if ("REVOKED".equals(byHash.getStatus()))
                return new Outcome("REVOKED", "This file matches a certificate that the issuing institution has revoked.", byHash);
            return new Outcome("VALID", "The file is byte-for-byte identical to the registered certificate.", byHash);
        }
        if (byId != null)
            return new Outcome("TAMPERED", "The certificate ID exists, but the uploaded file's hash differs from the registered file. " + CAVEAT, byId);
        return new Outcome("NOT_FOUND", "No registered certificate matches this file or ID. " + CAVEAT, null);
    }
}
