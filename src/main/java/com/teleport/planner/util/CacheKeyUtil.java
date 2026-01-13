package com.teleport.planner.util;

import com.teleport.planner.model.Order;
import com.teleport.planner.model.Truck;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

public class CacheKeyUtil {

    /**
     * Generates a cache key for optimization request based on truck and orders
     */
    public static String generateOptimizationKey(Truck truck, List<Order> orders) {
        if (truck == null || orders == null || orders.isEmpty()) {
            return null;
        }

        // Create a deterministic key from truck and sorted order IDs
        String truckKey = truck.getId() + ":" + truck.getMaxWeightLbs() + ":" + truck.getMaxVolumeCuft();
        String ordersKey = orders.stream()
                .map(Order::getId)
                .sorted()
                .collect(Collectors.joining(","));

        return hashKey(truckKey + "|" + ordersKey);
    }

    /**
     * Generates a cache key for constraint validation
     */
    public static String generateConstraintValidationKey(Truck truck, List<Order> orders) {
        if (truck == null || orders == null || orders.isEmpty()) {
            return null;
        }

        String truckKey = truck.getMaxWeightLbs() + ":" + truck.getMaxVolumeCuft();
        String ordersKey = orders.stream()
                .map(o -> o.getId() + ":" + o.getWeightLbs() + ":" + o.getVolumeCuft() +
                        ":" + o.getOrigin() + ":" + o.getDestination())
                .sorted()
                .collect(Collectors.joining("|"));

        return hashKey("constraint:" + truckKey + "|" + ordersKey);
    }

    /**
     * Generates a hash of the key for consistent cache key generation
     */
    private static String hashKey(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(key.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // Fallback to key itself if hashing fails
            return key.replaceAll("[^a-zA-Z0-9]", "_");
        }
    }
}
