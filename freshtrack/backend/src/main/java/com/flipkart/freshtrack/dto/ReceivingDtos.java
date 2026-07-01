package com.flipkart.freshtrack.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ReceivingDtos {
    public record ScanRequest(
            @NotBlank String warehouseId,
            @NotBlank String invoiceId,
            @NotBlank String itemSku
    ) {}

    public record ManualAdjustRequest(
            @NotBlank String warehouseId,
            @NotBlank String invoiceId,
            @NotBlank String itemSku,
            @NotNull Integer delta,
            String reason
    ) {}

    public record OverrideRequest(
            @NotBlank String warehouseId,
            @NotBlank String invoiceId,
            @NotBlank String itemSku,
            @NotNull @Min(0) Integer newQuantity,
            @NotBlank String reason
    ) {}
}
