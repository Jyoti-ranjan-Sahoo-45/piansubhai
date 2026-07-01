package com.biowaste.repository;

import com.biowaste.model.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
    Optional<Vendor> findByEmail(String email);
    Optional<Vendor> findByContact(String contact);
    boolean existsByEmail(String email);
    boolean existsByContact(String contact);
    List<Vendor> findByDistrictIdAndActiveTrue(Long districtId);
    List<Vendor> findByStateIdAndActiveTrue(Long stateId);
    List<Vendor> findByActiveTrue();
}
