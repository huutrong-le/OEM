package com.evwarranty.warrantyclaim.model.enums;

public enum ClaimStatus {
    DRAFT("Draft - Being prepared by service center"),
    SUBMITTED("Submitted - Waiting for EVM review"),
    UNDER_REVIEW("Under Review - Being reviewed by EVM staff"),
    APPROVED("Approved - Claim has been approved"),
    REJECTED("Rejected - Claim has been rejected"),
    IN_PROGRESS("In Progress - Repair work is ongoing"),
    COMPLETED("Completed - Repair work is finished"),
    CANCELLED("Cancelled - Claim has been cancelled");

    private final String description;

    ClaimStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}