package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.InvoiceDtos.InvoiceLineResponse;
import com.flipkart.freshtrack.dto.ReportDto;
import com.flipkart.freshtrack.dto.UserDtos.UserResponse;
import com.flipkart.freshtrack.dto.WarehouseDto;
import com.flipkart.freshtrack.entity.InvoiceLine;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.entity.UserWarehouseMapping;
import com.flipkart.freshtrack.entity.Warehouse;
import java.util.Comparator;
import java.util.List;

public final class Mapper {
    private Mapper() {}

    public static WarehouseDto toWarehouseDto(Warehouse warehouse) {
        return new WarehouseDto(
                warehouse.getWarehouseId(),
                warehouse.getName(),
                warehouse.getLocation(),
                warehouse.isActive()
        );
    }

    public static UserResponse toUserResponse(UserEntity user, List<UserWarehouseMapping> mappings) {
        List<WarehouseDto> warehouses = mappings.stream()
                .map(UserWarehouseMapping::getWarehouse)
                .sorted(Comparator.comparing(Warehouse::getWarehouseId))
                .map(Mapper::toWarehouseDto)
                .toList();
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isActive(), warehouses);
    }

    public static InvoiceLineResponse toInvoiceLineResponse(InvoiceLine line) {
        return new InvoiceLineResponse(
                line.getId(),
                line.getInvoiceId(),
                line.getVendorName(),
                line.getTargetWarehouse().getWarehouseId(),
                line.getItemSku(),
                line.getItemName(),
                line.getExpectedQuantity(),
                line.getReceivedQuantity(),
                line.getExpectedQuantity() - line.getReceivedQuantity()
        );
    }

    public static ReportDto toReportDto(InvoiceLine line) {
        return new ReportDto(
                line.getInvoiceId(),
                line.getVendorName(),
                line.getTargetWarehouse().getWarehouseId(),
                line.getItemSku(),
                line.getItemName(),
                line.getExpectedQuantity(),
                line.getReceivedQuantity(),
                line.getExpectedQuantity() - line.getReceivedQuantity()
        );
    }
}
