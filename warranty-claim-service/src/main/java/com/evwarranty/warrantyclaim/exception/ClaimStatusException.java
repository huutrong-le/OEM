package com.evwarranty.warrantyclaim.exception;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;

public class ClaimStatusException extends RuntimeException {

    private final ClaimStatus currentStatus;
    private final ClaimStatus requiredStatus;

    public ClaimStatusException(String message, ClaimStatus currentStatus, ClaimStatus requiredStatus) {
        super(message);
        this.currentStatus = currentStatus;
        this.requiredStatus = requiredStatus;
    }

    public ClaimStatusException(String message) {
        super(message);
        this.currentStatus = null;
        this.requiredStatus = null;
    }

    public ClaimStatus getCurrentStatus() {
        return currentStatus;
    }

    public ClaimStatus getRequiredStatus() {
        return requiredStatus;
    }
}