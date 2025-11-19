package com.evwarranty.warrantyclaim.exception;

public class InvalidClaimException extends RuntimeException {

    public InvalidClaimException(String message) {
        super(message);
    }

    public InvalidClaimException(String message, Throwable cause) {
        super(message, cause);
    }
}