package com.biowaste.repository;

import com.biowaste.model.entity.DisposalReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DisposalReportRepository extends JpaRepository<DisposalReport, Long> {
    Optional<DisposalReport> findByPickupRequestIdAndRole(Long requestId, String role);
    boolean existsByPickupRequestIdAndRole(Long requestId, String role);
}
