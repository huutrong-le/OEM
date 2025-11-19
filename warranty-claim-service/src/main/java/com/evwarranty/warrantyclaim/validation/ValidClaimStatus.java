package com.evwarranty.warrantyclaim.validation;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ClaimStatusValidator.class)
@Documented
public @interface ValidClaimStatus {

    String message() default "Invalid claim status";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    ClaimStatus[] allowedStatuses() default {};
}