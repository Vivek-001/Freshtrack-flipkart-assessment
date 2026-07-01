package com.flipkart.freshtrack.repository;

import com.flipkart.freshtrack.entity.InvoiceLine;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Long> {
    Optional<InvoiceLine> findByInvoiceIdAndItemSkuAndTargetWarehouseWarehouseId(String invoiceId, String itemSku, String warehouseId);

    List<InvoiceLine> findByTargetWarehouseWarehouseIdAndInvoiceIdOrderByItemNameAsc(String warehouseId, String invoiceId);

    @Query("select distinct l.invoiceId from InvoiceLine l where l.targetWarehouse.warehouseId = :warehouseId order by l.invoiceId")
    List<String> findDistinctInvoiceIdsByWarehouse(@Param("warehouseId") String warehouseId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from InvoiceLine l where l.invoiceId = :invoiceId and l.itemSku = :itemSku and l.targetWarehouse.warehouseId = :warehouseId")
    Optional<InvoiceLine> findForUpdate(@Param("invoiceId") String invoiceId,
                                        @Param("itemSku") String itemSku,
                                        @Param("warehouseId") String warehouseId);

    @Query("""
            select l from InvoiceLine l
            where (:warehouseId is null or l.targetWarehouse.warehouseId = :warehouseId)
              and (:vendorName is null or lower(l.vendorName) like lower(concat('%', :vendorName, '%')))
              and (:fromTime is null or l.createdAt >= :fromTime)
              and (:toTime is null or l.createdAt <= :toTime)
            order by l.createdAt desc, l.invoiceId asc, l.itemSku asc
            """)
    List<InvoiceLine> searchForReport(@Param("fromTime") Instant fromTime,
                                      @Param("toTime") Instant toTime,
                                      @Param("warehouseId") String warehouseId,
                                      @Param("vendorName") String vendorName);
}
