package com.evwarranty.warrantyclaim.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VINValidator implements ConstraintValidator<ValidVIN, String> {

    private static final String VIN_PATTERN = "^[A-HJ-NPR-Z0-9]{17}$";

    @Override
    public boolean isValid(String vin, ConstraintValidatorContext context) {
        if (vin == null || vin.isEmpty()) {
            return true; // Use @NotNull for null checks
        }

        // Check length
        if (vin.length() != 17) {
            return false;
        }

        // Check pattern (no I, O, Q allowed)
        if (!vin.matches(VIN_PATTERN)) {
            return false;
        }

        // Additional VIN validation logic can be added here
        // (e.g., check digit validation)

        return true;
    }
}