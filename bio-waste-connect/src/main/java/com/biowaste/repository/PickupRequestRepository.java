package com.biowaste.repository;

import com.biowaste.model.entity.PickupRequest;
import com.biowaste.model.entity.User;
import com.biowaste.model.entity.Vendor;
import com.biowaste.model.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface PickupRequestRepository extends JpaRepository<PickupRequest, Long>, JpaSpecificationExecutor<PickupRequest> {
    List<PickupRequest> findByUserOrderByCreatedAtDesc(User user);
    List<PickupRequest> findByVendorOrderByCreatedAtDesc(Vendor vendor);
    List<PickupRequest> findByVendorAndStatusOrderByCreatedAtDesc(Vendor vendor, RequestStatus status);
    long countByUser(User user);
    long countByUserAndStatus(User user, RequestStatus status);
    long countByVendor(Vendor vendor);
    long countByVendorAndStatus(Vendor vendor, RequestStatus status);
    long countByStatus(RequestStatus status);
    boolean existsByRequestId(String requestId);
    long countByRequestIdStartingWith(String prefix);
}
