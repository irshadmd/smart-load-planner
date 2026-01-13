package com.teleport.planner.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.teleport.planner.dto.OptimizationResponse;
import com.teleport.planner.model.Order;
import com.teleport.planner.model.Truck;
import com.teleport.planner.util.CacheKeyUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class LoadOptimizationService {

    private final ConstraintValidator constraintValidator;
    private final Cache<String, Object> optimizationCache;

    public LoadOptimizationService(
            ConstraintValidator constraintValidator,
            @Qualifier("optimizationCache") Cache<String, Object> optimizationCache) {
        this.constraintValidator = constraintValidator;
        this.optimizationCache = optimizationCache;
    }

    /**
     * Finds the optimal combination of orders that maximizes payout
     * while respecting all constraints using Dynamic Programming with bitmask.
     * Results are cached to improve performance for repeated requests.
     */
    public OptimizationResponse optimize(Truck truck, List<Order> orders) {
        // Handle edge cases
        if (orders == null || orders.isEmpty()) {
            return createEmptyResponse(truck.getId());
        }

        // Check cache first
        String cacheKey = CacheKeyUtil.generateOptimizationKey(truck, orders);
        if (cacheKey != null) {
            Object cached = optimizationCache.getIfPresent(cacheKey);
            if (cached instanceof OptimizationResponse) {
                return (OptimizationResponse) cached;
            }
        }

        // Filter out orders that exceed truck capacity individually
        List<Order> feasibleOrders = orders.stream()
                .filter(order -> order.getWeightLbs() <= truck.getMaxWeightLbs() &&
                        order.getVolumeCuft() <= truck.getMaxVolumeCuft())
                .toList();

        if (feasibleOrders.isEmpty()) {
            return createEmptyResponse(truck.getId());
        }

        int n = feasibleOrders.size();
        // Safety check: limit to 25 orders to prevent excessive computation
        if (n > 25) {
            n = 25;
        }

        // DP with bitmask: iterate through all possible subsets to find maximum payout
        // We use long for mask to support up to 64 orders, but we limit to 25
        long maxMask = 1L << n;

        long bestMask = 0;
        long bestPayout = 0;

        // Iterate through all possible subsets (bitmasks)
        for (long mask = 1; mask < maxMask; mask++) {
            List<Order> currentOrders = getOrdersFromMask(feasibleOrders, mask, n);

            // Early pruning: skip if exceeds weight or volume
            int totalWeight = constraintValidator.calculateTotalWeight(currentOrders);
            int totalVolume = constraintValidator.calculateTotalVolume(currentOrders);

            if (totalWeight > truck.getMaxWeightLbs() || totalVolume > truck.getMaxVolumeCuft()) {
                continue;
            }

            // Check if this combination is valid (route compatibility, time windows)
            if (!constraintValidator.isValidCombination(truck, currentOrders)) {
                continue;
            }

            // Calculate payout for this combination
            long payout = constraintValidator.calculateTotalPayout(currentOrders);

            // Update best solution
            if (payout > bestPayout) {
                bestPayout = payout;
                bestMask = mask;
            }
        }

        // Reconstruct solution
        if (bestMask == 0) {
            return createEmptyResponse(truck.getId());
        }

        List<Order> selectedOrders = getOrdersFromMask(feasibleOrders, bestMask, n);
        OptimizationResponse response = buildResponse(truck, selectedOrders);

        // Cache the result
        if (cacheKey != null) {
            optimizationCache.put(cacheKey, response);
        }

        return response;
    }

    /**
     * Extracts orders from a bitmask representation
     */
    private List<Order> getOrdersFromMask(List<Order> orders, long mask, int n) {
        List<Order> result = new ArrayList<>();
        for (int i = 0; i < n && i < orders.size(); i++) {
            if ((mask & (1L << i)) != 0) {
                result.add(orders.get(i));
            }
        }
        return result;
    }

    /**
     * Builds the optimization response from selected orders
     */
    private OptimizationResponse buildResponse(Truck truck, List<Order> selectedOrders) {
        int totalWeight = constraintValidator.calculateTotalWeight(selectedOrders);
        int totalVolume = constraintValidator.calculateTotalVolume(selectedOrders);
        long totalPayout = constraintValidator.calculateTotalPayout(selectedOrders);

        double utilizationWeight = (double) totalWeight / truck.getMaxWeightLbs() * 100.0;
        double utilizationVolume = (double) totalVolume / truck.getMaxVolumeCuft() * 100.0;

        List<String> orderIds = selectedOrders.stream()
                .map(Order::getId)
                .toList();

        return new OptimizationResponse(
                truck.getId(),
                orderIds,
                totalPayout,
                totalWeight,
                totalVolume,
                Math.round(utilizationWeight * 100.0) / 100.0, // Round to 2 decimal places
                Math.round(utilizationVolume * 100.0) / 100.0
        );
    }

    /**
     * Creates an empty response when no feasible solution exists
     */
    private OptimizationResponse createEmptyResponse(String truckId) {
        return new OptimizationResponse(
                truckId,
                Collections.emptyList(),
                0L,
                0,
                0,
                0.0,
                0.0
        );
    }
}
