package com.teleport.planner.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.teleport.planner.model.Order;
import com.teleport.planner.model.Truck;
import com.teleport.planner.util.CacheKeyUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ConstraintValidator {

    private final Cache<String, Boolean> constraintValidationCache;

    public ConstraintValidator(
            @Qualifier("constraintValidationCache") Cache<String, Boolean> constraintValidationCache) {
        this.constraintValidationCache = constraintValidationCache;
    }

    /**
     * Validates if a combination of orders can be loaded on the truck
     * respecting all constraints: weight, volume, route compatibility, and time windows.
     * Uses caching to improve performance for repeated validations.
     */
    public boolean isValidCombination(Truck truck, List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return false;
        }

        // Check cache first
        String cacheKey = CacheKeyUtil.generateConstraintValidationKey(truck, orders);
        if (cacheKey != null) {
            Boolean cached = constraintValidationCache.getIfPresent(cacheKey);
            if (cached != null) {
                return cached;
            }
        }

        // Check weight constraint
        int totalWeight = orders.stream()
                .mapToInt(Order::getWeightLbs)
                .sum();
        if (totalWeight > truck.getMaxWeightLbs()) {
            cacheResult(cacheKey, false);
            return false;
        }

        // Check volume constraint
        int totalVolume = orders.stream()
                .mapToInt(Order::getVolumeCuft)
                .sum();
        if (totalVolume > truck.getMaxVolumeCuft()) {
            cacheResult(cacheKey, false);
            return false;
        }

        // Check route compatibility - all orders must have same origin and destination
        String firstOrigin = orders.get(0).getOrigin();
        String firstDestination = orders.get(0).getDestination();

        for (Order order : orders) {
            if (!order.getOrigin().equals(firstOrigin) ||
                    !order.getDestination().equals(firstDestination)) {
                cacheResult(cacheKey, false);
                return false;
            }
        }

        // Check time windows - each order must have pickupDate <= deliveryDate
        // (This is already validated at the model level, but we double-check here)
        for (Order order : orders) {
            if (order.getPickupDate().isAfter(order.getDeliveryDate())) {
                cacheResult(cacheKey, false);
                return false;
            }
        }

        // For same-route orders, ensure that all orders can be serviced in a single trip
        // This means: earliest pickup date <= latest delivery date for all orders
        // (Since they share the same origin and destination, this ensures feasibility)
        LocalDate earliestPickup = orders.stream()
                .map(Order::getPickupDate)
                .min(LocalDate::compareTo)
                .orElse(null);
        LocalDate latestDelivery = orders.stream()
                .map(Order::getDeliveryDate)
                .max(LocalDate::compareTo)
                .orElse(null);

        if (earliestPickup != null && latestDelivery != null && earliestPickup.isAfter(latestDelivery)) {
            cacheResult(cacheKey, false);
            return false;
        }

        boolean isValid = true;
        cacheResult(cacheKey, isValid);
        return isValid;
    }

    /**
     * Helper method to cache validation results
     */
    private void cacheResult(String cacheKey, boolean result) {
        if (cacheKey != null) {
            constraintValidationCache.put(cacheKey, result);
        }
    }

    /**
     * Calculates total weight for a list of orders
     */
    public int calculateTotalWeight(List<Order> orders) {
        return orders.stream()
                .mapToInt(Order::getWeightLbs)
                .sum();
    }

    /**
     * Calculates total volume for a list of orders
     */
    public int calculateTotalVolume(List<Order> orders) {
        return orders.stream()
                .mapToInt(Order::getVolumeCuft)
                .sum();
    }

    /**
     * Calculates total payout for a list of orders
     */
    public long calculateTotalPayout(List<Order> orders) {
        return orders.stream()
                .mapToLong(Order::getPayoutCents)
                .sum();
    }
}
