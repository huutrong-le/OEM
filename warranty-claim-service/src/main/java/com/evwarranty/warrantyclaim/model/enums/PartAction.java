package com.evwarranty.warrantyclaim.model.enums;

public enum PartAction {
    REPLACE("Replace the part"),
    REPAIR("Repair the part"),
    INSPECT("Inspect the part");

    private final String description;

    PartAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}