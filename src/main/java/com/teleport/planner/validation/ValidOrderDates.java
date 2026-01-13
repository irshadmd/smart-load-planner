package com.teleport.planner.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = OrderDatesValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidOrderDates {
    String message() default "Pickup date must be before or equal to delivery date";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
