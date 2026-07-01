package com.flipkart.freshtrack.service;

import com.flipkart.freshtrack.dto.WarehouseDto;
import com.flipkart.freshtrack.entity.Role;
import com.flipkart.freshtrack.entity.UserEntity;
import com.flipkart.freshtrack.entity.Warehouse;
import com.flipkart.freshtrack.repository.UserWarehouseMappingRepository;
import com.flipkart.freshtrack.repository.WarehouseRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final UserWarehouseMappingRepository mappingRepository;
    private final CurrentUserService currentUserService;

    public WarehouseService(WarehouseRepository warehouseRepository,
                            UserWarehouseMappingRepository mappingRepository,
                            CurrentUserService currentUserService) {
        this.warehouseRepository = warehouseRepository;
        this.mappingRepository = mappingRepository;
        this.currentUserService = currentUserService;
    }

    public List<WarehouseDto> getAllActiveWarehouses() {
        return warehouseRepository.findByActiveTrueOrderByWarehouseIdAsc().stream()
                .map(Mapper::toWarehouseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WarehouseDto> getMyWarehouses() {
        UserEntity user = currentUserService.getCurrentUser();
        if (user.getRole() == Role.CENTRAL_ADMIN) {
            return getAllActiveWarehouses();
        }
        return mappingRepository.findByUserId(user.getId()).stream()
                .map(mapping -> mapping.getWarehouse())
                .sorted(Comparator.comparing(Warehouse::getWarehouseId))
                .map(Mapper::toWarehouseDto)
                .toList();
    }

    @Transactional
    public WarehouseDto createWarehouse(WarehouseDto dto) {
        Warehouse warehouse = new Warehouse();
        warehouse.setWarehouseId(dto.warehouseId().trim());
        warehouse.setName(dto.name().trim());
        warehouse.setLocation(dto.location());
        warehouse.setActive(dto.active());
        return Mapper.toWarehouseDto(warehouseRepository.save(warehouse));
    }
}
