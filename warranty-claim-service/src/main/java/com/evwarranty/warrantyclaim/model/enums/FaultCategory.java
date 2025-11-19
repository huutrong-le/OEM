package com.evwarranty.warrantyclaim.model.enums;

public enum FaultCategory {
    BATTERY("Battery System"),
    MOTOR("Electric Motor"),
    BMS("Battery Management System"),
    INVERTER("Power Inverter"),
    CHARGER("Charging System"),
    ELECTRICAL("Electrical System"),
    MECHANICAL("Mechanical Components"),
    SOFTWARE("Software/Firmware"),
    OTHER("Other Issues");

    private final String description;

    FaultCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}