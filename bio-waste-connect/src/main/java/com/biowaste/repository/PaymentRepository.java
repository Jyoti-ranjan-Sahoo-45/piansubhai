package com.biowaste.repository;

import com.biowaste.model.entity.Payment;
import com.biowaste.model.enums.PaymentVerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByPickupRequestId(Long requestId);
    List<Payment> findByStatus(PaymentVerificationStatus status);
    long countByStatus(PaymentVerificationStatus status);
}
