package com.evwarranty.warrantyclaim.validation;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class ClaimStatusValidator implements ConstraintValidator<ValidClaimStatus, ClaimStatus> {

    private List<ClaimStatus> allowedStatuses;

    @Override
    public void initialize(ValidClaimStatus constraintAnnotation) {
        this.allowedStatuses = Arrays.asList(constraintAnnotation.allowedStatuses());
    }

    @Override
    public boolean isValid(ClaimStatus status, ConstraintValidatorContext context) {
        if (status == null) {
            return true; // Use @NotNull for null checks
        }

        return allowedStatuses.isEmpty() || allowedStatuses.contains(status);
    }
}