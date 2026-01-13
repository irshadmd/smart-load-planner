package com.teleport.planner.dto;

import com.teleport.planner.model.Order;
import com.teleport.planner.model.Truck;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationRequest {
    @NotNull(message = "Truck is required")
    @Valid
    private Truck truck;

    @NotNull(message = "Orders list is required")
    @Size(max = 25, message = "Maximum 25 orders allowed")
    @Valid
    private List<Order> orders;
}
