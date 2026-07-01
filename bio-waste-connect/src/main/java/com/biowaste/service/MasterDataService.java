package com.biowaste.service;

import com.biowaste.exception.BadRequestException;
import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.entity.District;
import com.biowaste.model.entity.State;
import com.biowaste.model.entity.City;
import com.biowaste.model.entity.WasteCategory;
import com.biowaste.model.entity.Vendor;
import com.biowaste.model.dto.response.VendorSelectResponse;
import com.biowaste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MasterDataService {

    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final VendorRepository vendorRepository;

    public List<State> getStates() {
        return stateRepository.findAll();
    }

    public List<District> getDistricts(Long stateId) {
        if (!stateRepository.existsById(stateId)) {
            throw new ResourceNotFoundException("State not found");
        }
        return districtRepository.findByStateId(stateId);
    }

    public List<City> getCities(Long districtId) {
        if (!districtRepository.existsById(districtId)) {
            throw new ResourceNotFoundException("District not found");
        }
        return cityRepository.findByDistrictId(districtId);
    }

    public List<WasteCategory> getWasteCategories() {
        return wasteCategoryRepository.findAll();
    }

    public List<VendorSelectResponse> getAvailableVendors(Long stateId, Long districtId, Long categoryId) {
        List<Vendor> vendors;

        if (districtId != null) {
            vendors = vendorRepository.findByDistrictIdAndActiveTrue(districtId);
        } else if (stateId != null) {
            vendors = vendorRepository.findByStateIdAndActiveTrue(stateId);
        } else {
            vendors = vendorRepository.findByActiveTrue();
        }

        return vendors.stream()
                .filter(v -> v.getSubscriptionStatus() != null && 
                        "ACTIVE".equals(v.getSubscriptionStatus().name()))
                .map(v -> {
                    boolean matchesCategory = false;
                    if (categoryId != null && v.getPreferredCategories() != null) {
                        matchesCategory = v.getPreferredCategories().stream()
                                .anyMatch(c -> c.getId().equals(categoryId));
                    }
                    return new Object[] { v, matchesCategory };
                })
                .sorted((a, b) -> {
                    boolean matchA = (Boolean) a[1];
                    boolean matchB = (Boolean) b[1];
                    if (matchA && !matchB) return -1;
                    if (!matchA && matchB) return 1;
                    return 0;
                })
                .map(arr -> {
                    Vendor v = (Vendor) arr[0];
                    return VendorSelectResponse.builder()
                            .id(v.getId())
                            .name(v.getName())
                            .district(v.getDistrict().getName())
                            .city(v.getCity().getName())
                            .rating(v.getRating())
                            .completedPickups(v.getCompletedPickups())
                            .avgResponseTime(v.getAvgResponseTime())
                            .serviceArea(v.getServiceArea())
                            .preferredCategories(v.getPreferredCategories().stream()
                                    .map(c -> c.getName()).collect(Collectors.toSet()))
                            .build();
                })
                .collect(Collectors.toList());
    }
}
