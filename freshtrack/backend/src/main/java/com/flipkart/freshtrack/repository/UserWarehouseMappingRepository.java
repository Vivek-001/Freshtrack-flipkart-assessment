package com.flipkart.freshtrack.repository;

import com.flipkart.freshtrack.entity.UserWarehouseMapping;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserWarehouseMappingRepository extends JpaRepository<UserWarehouseMapping, Long> {
    List<UserWarehouseMapping> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    boolean existsByUserIdAndWarehouseWarehouseId(Long userId, String warehouseId);
}
