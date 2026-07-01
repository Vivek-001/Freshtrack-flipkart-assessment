package com.flipkart.freshtrack.repository;

import com.flipkart.freshtrack.entity.Warehouse;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, String> {
    List<Warehouse> findByActiveTrueOrderByWarehouseIdAsc();
}
