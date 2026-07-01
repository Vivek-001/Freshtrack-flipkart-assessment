package com.flipkart.freshtrack.dto;

public record ReportDto(
        String invoiceId,
        String vendorName,
        String warehouseId,
        String itemSku,
        String itemName,
        int expectedQuantity,
        int receivedQuantity,
        int variance
) {}
