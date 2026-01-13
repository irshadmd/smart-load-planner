package com.teleport.planner.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Truck {
    @NotBlank(message = "Truck ID is required")
    private String id;

    @NotNull(message = "Max weight is required")
    @Min(value = 1, message = "Max weight must be positive")
    @JsonProperty("max_weight_lbs")
    private Integer maxWeightLbs;

    @NotNull(message = "Max volume is required")
    @Min(value = 1, message = "Max volume must be positive")
    @JsonProperty("max_volume_cuft")
    private Integer maxVolumeCuft;
}
