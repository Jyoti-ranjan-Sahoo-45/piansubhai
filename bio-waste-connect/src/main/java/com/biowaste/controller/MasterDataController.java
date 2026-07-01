package com.biowaste.controller;

import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.VendorSelectResponse;
import com.biowaste.model.entity.City;
import com.biowaste.model.entity.District;
import com.biowaste.model.entity.State;
import com.biowaste.model.entity.WasteCategory;
import com.biowaste.service.MasterDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/master")
@RequiredArgsConstructor
public class MasterDataController {

    private final MasterDataService masterDataService;

    @GetMapping("/states")
    public ResponseEntity<ApiResponse<List<State>>> getStates() {
        return ResponseEntity.ok(ApiResponse.success(masterDataService.getStates()));
    }

    @GetMapping("/districts")
    public ResponseEntity<ApiResponse<List<District>>> getDistricts(@RequestParam Long stateId) {
        return ResponseEntity.ok(ApiResponse.success(masterDataService.getDistricts(stateId)));
    }

    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<List<City>>> getCities(@RequestParam Long districtId) {
        return ResponseEntity.ok(ApiResponse.success(masterDataService.getCities(districtId)));
    }

    @GetMapping("/waste-categories")
    public ResponseEntity<ApiResponse<List<WasteCategory>>> getWasteCategories() {
        return ResponseEntity.ok(ApiResponse.success(masterDataService.getWasteCategories()));
    }

    @GetMapping("/vendors/available")
    public ResponseEntity<ApiResponse<List<VendorSelectResponse>>> getAvailableVendors(
            @RequestParam(required = false) Long stateId,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(
                masterDataService.getAvailableVendors(stateId, districtId, categoryId)));
    }
}
