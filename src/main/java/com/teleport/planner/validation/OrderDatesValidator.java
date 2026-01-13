package com.teleport.planner.validation;

import com.teleport.planner.model.Order;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OrderDatesValidator implements ConstraintValidator<ValidOrderDates, Order> {

    @Override
    public void initialize(ValidOrderDates constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(Order order, ConstraintValidatorContext context) {
        if (order == null || order.getPickupDate() == null || order.getDeliveryDate() == null) {
            return true; // Let @NotNull handle null checks
        }

        return !order.getPickupDate().isAfter(order.getDeliveryDate());
    }
}
