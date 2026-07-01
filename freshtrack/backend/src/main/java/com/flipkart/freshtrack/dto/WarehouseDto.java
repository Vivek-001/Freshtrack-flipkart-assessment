package com.flipkart.freshtrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WarehouseDto(
        @NotBlank @Size(max = 60) String warehouseId,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 180) String location,
        boolean active
) {}
