package com.teleport.planner.controller;

import com.teleport.planner.dto.OptimizationRequest;
import com.teleport.planner.dto.OptimizationResponse;
import com.teleport.planner.service.LoadOptimizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/load-optimizer")
@RequiredArgsConstructor
public class LoadOptimizerController {

    private final LoadOptimizationService optimizationService;

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@Valid @RequestBody OptimizationRequest request) {
        // Additional validation: check if orders list is too large
        if (request.getOrders() != null && request.getOrders().size() > 25) {
            return ResponseEntity.status(413).build();
        }

        OptimizationResponse response = optimizationService.optimize(
                request.getTruck(),
                request.getOrders()
        );

        return ResponseEntity.ok(response);
    }
}
