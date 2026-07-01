package com.biowaste.repository;

import com.biowaste.model.entity.VendorSubscription;
import com.biowaste.model.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VendorSubscriptionRepository extends JpaRepository<VendorSubscription, Long> {
    List<VendorSubscription> findByVendorIdOrderByCreatedAtDesc(Long vendorId);
    Optional<VendorSubscription> findTopByVendorIdAndStatusOrderByCreatedAtDesc(Long vendorId, SubscriptionStatus status);
    List<VendorSubscription> findByStatus(SubscriptionStatus status);
}
