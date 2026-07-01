package com.flipkart.freshtrack.repository;

import com.flipkart.freshtrack.entity.ScanAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanAuditRepository extends JpaRepository<ScanAudit, Long> {
}
