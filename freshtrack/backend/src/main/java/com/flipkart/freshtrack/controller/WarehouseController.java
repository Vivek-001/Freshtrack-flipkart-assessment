package com.flipkart.freshtrack.controller;

import com.flipkart.freshtrack.dto.WarehouseDto;
import com.flipkart.freshtrack.service.WarehouseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WarehouseController {
    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping("/warehouses/my")
    public List<WarehouseDto> myWarehouses() {
        return warehouseService.getMyWarehouses();
    }

    @GetMapping("/admin/warehouses")
    public List<WarehouseDto> allWarehouses() {
        return warehouseService.getAllActiveWarehouses();
    }

    @PostMapping("/admin/warehouses")
    @ResponseStatus(HttpStatus.CREATED)
    public WarehouseDto createWarehouse(@Valid @RequestBody WarehouseDto request) {
        return warehouseService.createWarehouse(request);
    }
}
