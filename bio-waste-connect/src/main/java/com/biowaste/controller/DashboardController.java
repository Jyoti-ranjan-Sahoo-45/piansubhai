package com.biowaste.controller;

import com.biowaste.model.dto.response.*;
import com.biowaste.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/user/kpis")
    public ResponseEntity<ApiResponse<UserKpiResponse>> getUserKpis(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getUserKpis(auth.getName())));
    }

    @GetMapping("/user/analytics")
    public ResponseEntity<ApiResponse<UserAnalyticsResponse>> getUserAnalytics(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getUserAnalytics(auth.getName())));
    }

    @GetMapping("/vendor/kpis")
    public ResponseEntity<ApiResponse<VendorKpiResponse>> getVendorKpis(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getVendorKpis(auth.getName())));
    }

    @GetMapping("/vendor/analytics")
    public ResponseEntity<ApiResponse<VendorAnalyticsResponse>> getVendorAnalytics(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getVendorAnalytics(auth.getName())));
    }
}
