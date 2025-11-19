package com.evwarranty.warrantyclaim.exception;

import java.time.LocalDateTime;

public class WarrantyExpiredException extends RuntimeException {

    private final LocalDateTime expiryDate;

    public WarrantyExpiredException(String message, LocalDateTime expiryDate) {
        super(message);
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }
}