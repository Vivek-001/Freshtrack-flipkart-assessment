package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.entity.Role;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.exception.ForbiddenException;
import com.flipkart.freshtrack.exception.NotFoundException;
import com.flipkart.freshtrack.repository.UserWarehouseMappingRepository;
import com.flipkart.freshtrack.repository.WarehouseRepository;
import org.springframework.stereotype.Service;

@Service
public class WarehouseAccessService {
    private final WarehouseRepository warehouseRepository;
    private final UserWarehouseMappingRepository mappingRepository;

    public WarehouseAccessService(WarehouseRepository warehouseRepository, UserWarehouseMappingRepository mappingRepository) {
        this.warehouseRepository = warehouseRepository;
        this.mappingRepository = mappingRepository;
    }

    public void assertWarehouseExists(String warehouseId) {
        if (!warehouseRepository.existsById(warehouseId)) {
            throw new NotFoundException("Warehouse_ID does not exist: " + warehouseId);
        }
    }

    public void assertUserCanAccess(UserEntity user, String warehouseId) {
        assertWarehouseExists(warehouseId);
        if (user.getRole() == Role.CENTRAL_ADMIN) {
            return;
        }
        boolean hasAccess = mappingRepository.existsByUserIdAndWarehouseWarehouseId(user.getId(), warehouseId);
        if (!hasAccess) {
            throw new ForbiddenException("User is not mapped to warehouse: " + warehouseId);
        }
    }
}
