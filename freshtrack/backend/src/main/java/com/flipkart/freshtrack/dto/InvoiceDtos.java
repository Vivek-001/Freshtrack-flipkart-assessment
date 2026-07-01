package com.flipkart.freshtrack.dto;

import java.util.List;

public class InvoiceDtos {
    public record InvoiceUploadResult(
            int totalRows,
            int insertedRows,
            int updatedRows,
            List<String> warnings
    ) {}

    public record InvoiceSummaryResponse(
            String invoiceId,
            String vendorName,
            String warehouseId,
            int totalExpectedQuantity,
            int totalReceivedQuantity,
            int lineCount
    ) {}

    public record InvoiceLineResponse(
            Long id,
            String invoiceId,
            String vendorName,
            String warehouseId,
            String itemSku,
            String itemName,
            int expectedQuantity,
            int receivedQuantity,
            int variance
    ) {}
}
