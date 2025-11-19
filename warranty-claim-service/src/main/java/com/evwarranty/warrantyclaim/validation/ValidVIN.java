package com.evwarranty.warrantyclaim.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = VINValidator.class)
@Documented
public @interface ValidVIN {

    String message() default "Invalid VIN format";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}