package com.biowaste.service;

import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.response.VendorProfileResponse;
import com.biowaste.model.entity.Vendor;
import com.biowaste.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository vendorRepository;

    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
    }

    public Vendor getVendorByEmail(String email) {
        return vendorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
    }

    public VendorProfileResponse getProfile(String email) {
        Vendor vendor = getVendorByEmail(email);
        return VendorProfileResponse.builder()
                .id(vendor.getId())
                .name(vendor.getName())
                .contact(vendor.getContact())
                .company(vendor.getCompany())
                .email(vendor.getEmail())
                .state(vendor.getState() != null ? vendor.getState().getName() : null)
                .district(vendor.getDistrict() != null ? vendor.getDistrict().getName() : null)
                .city(vendor.getCity() != null ? vendor.getCity().getName() : null)
                .pincode(vendor.getPincode())
                .subscriptionStatus(vendor.getSubscriptionStatus() != null ? vendor.getSubscriptionStatus().name() : null)
                .subscriptionExpiry(vendor.getSubscriptionExpiry())
                .rating(vendor.getRating())
                .completedPickups(vendor.getCompletedPickups())
                .avgResponseTime(vendor.getAvgResponseTime())
                .serviceArea(vendor.getServiceArea())
                .preferredCategories(vendor.getPreferredCategories() != null ? vendor.getPreferredCategories().stream()
                        .map(c -> c.getName()).collect(Collectors.toSet()) : java.util.Set.of())
                .createdAt(vendor.getCreatedAt())
                .build();
    }

    @org.springframework.transaction.annotation.Transactional
    public VendorProfileResponse updateProfile(String email, com.biowaste.model.dto.request.UpdateVendorProfileRequest request) {
        Vendor vendor = getVendorByEmail(email);
        vendor.setName(request.getName());
        vendor.setContact(request.getContact());
        vendor.setServiceArea(request.getServiceArea());
        vendorRepository.save(vendor);
        return getProfile(email);
    }
}
