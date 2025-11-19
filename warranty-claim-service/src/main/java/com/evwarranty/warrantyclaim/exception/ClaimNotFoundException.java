package com.evwarranty.warrantyclaim.exception;

public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(String message) {
        super(message);
    }

    public ClaimNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ClaimNotFoundException(Long claimId) {
        super("Warranty claim with ID " + claimId + " not found");
    }
}