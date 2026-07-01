package com.biowaste.controller;

import com.biowaste.model.dto.request.AcceptRequest;
import com.biowaste.model.dto.request.DisposeRequest;
import com.biowaste.model.dto.request.RejectRequest;
import com.biowaste.model.dto.request.SubmitQuoteRequest;
import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.PickupRequestResponse;
import com.biowaste.model.dto.response.VendorKpiResponse;
import com.biowaste.model.dto.response.VendorProfileResponse;
import com.biowaste.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;
    private final RequestService requestService;
    private final DashboardService dashboardService;
    private final ReportService reportService;
    private final SubscriptionService subscriptionService;
    private final FileStorageService fileStorageService;
    private final com.biowaste.config.DataInitializer dataInitializer;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<VendorProfileResponse>> getProfile(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(vendorService.getProfile(auth.getName())));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<Page<PickupRequestResponse>>> getRequests(
            Authentication auth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        java.time.LocalDate start = startDate != null ? java.time.LocalDate.parse(startDate) : null;
        java.time.LocalDate end = endDate != null ? java.time.LocalDate.parse(endDate) : null;
        Page<PickupRequestResponse> requests = requestService.getVendorRequests(
                auth.getName(), status, category, search, paymentStatus, start, end, PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(requests));
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> getRequestDetail(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(requestService.getVendorRequestDetail(id, auth.getName())));
    }

    @PostMapping("/requests/{id}/accept")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> acceptRequest(
            @PathVariable Long id, @Valid @RequestBody AcceptRequest request, Authentication auth) {
        PickupRequestResponse response = requestService.acceptRequest(
                id, auth.getName(), request.getPickupCost(), request.getDisposalMethod());
        return ResponseEntity.ok(ApiResponse.success("Request accepted", response));
    }

    @PostMapping("/requests/{id}/quote")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> submitQuote(
            @PathVariable Long id, @Valid @RequestBody SubmitQuoteRequest request, Authentication auth) {
        PickupRequestResponse response = requestService.submitQuote(
                id, auth.getName(), request.getPickupCost(), request.getAdditionalCharges(), request.getDisposalMethod(), request.getRemarks());
        return ResponseEntity.ok(ApiResponse.success("Quote submitted successfully", response));
    }

    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> rejectRequest(
            @PathVariable Long id, @RequestBody RejectRequest request, Authentication auth) {
        PickupRequestResponse response = requestService.rejectRequest(id, auth.getName(), request.getRemarks());
        return ResponseEntity.ok(ApiResponse.success("Request rejected", response));
    }

    @PostMapping("/requests/{id}/complete-pickup")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> completePickup(
            @PathVariable Long id, Authentication auth) {
        PickupRequestResponse response = requestService.completePickup(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Pickup completed. Awaiting user confirmation.", response));
    }

    @PostMapping("/requests/{id}/dispose")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> disposeRequest(
            @PathVariable Long id, @RequestBody DisposeRequest request, Authentication auth) {
        PickupRequestResponse response = requestService.disposeRequest(
                id, auth.getName(), request.getDisposalFacility(), LocalDate.parse(request.getDisposalDate()));
        return ResponseEntity.ok(ApiResponse.success("Waste disposed successfully", response));
    }

    @PostMapping("/requests/{id}/dispose-evidence")
    public ResponseEntity<ApiResponse<Void>> uploadDisposalEvidence(
            @PathVariable Long id, @RequestParam("file") MultipartFile file, Authentication auth) {
        String filePath = fileStorageService.storeFile(file);
        requestService.saveDisposalEvidence(id, auth.getName(), filePath);
        return ResponseEntity.ok(ApiResponse.success("Evidence uploaded", null));
    }

    @GetMapping("/requests/{id}/report")
    public ResponseEntity<Resource> downloadReport(@PathVariable Long id) {
        byte[] pdfBytes = reportService.generateVendorReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=disposal_report_" + id + ".pdf")
                .body(new org.springframework.core.io.ByteArrayResource(pdfBytes));
    }

    @GetMapping("/requests/{id}/details-pdf")
    public ResponseEntity<Resource> downloadRequestDetails(@PathVariable Long id, Authentication auth) {
        requestService.getVendorRequestDetail(id, auth.getName()); // ownership check
        byte[] pdfBytes = reportService.generateRequestDetailsPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=request_" + id + ".pdf")
                .body(new org.springframework.core.io.ByteArrayResource(pdfBytes));
    }

    @GetMapping("/dashboard/kpis")
    public ResponseEntity<ApiResponse<VendorKpiResponse>> getKpis(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getVendorKpis(auth.getName())));
    }

    @PostMapping("/subscription/initiate")
    public ResponseEntity<ApiResponse<Void>> initiateSubscription(
            @RequestParam("screenshot") MultipartFile screenshot,
            @RequestParam(value = "planName", required = false) String planName,
            @RequestParam(value = "amount", required = false) BigDecimal amount,
            @RequestParam(value = "billingCycle", required = false) String billingCycle,
            @RequestParam(value = "transactionRef", required = false) String transactionRef,
            Authentication auth) {
        String screenshotPath = fileStorageService.storeFile(screenshot);
        subscriptionService.initiateSubscription(auth.getName(), screenshotPath, planName, amount, billingCycle, transactionRef);
        return ResponseEntity.ok(ApiResponse.success("Subscription payment submitted for verification", null));
    }

    @GetMapping("/subscription/status")
    public ResponseEntity<ApiResponse<?>> getSubscriptionStatus(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.getSubscriptionStatusDetails(auth.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<VendorProfileResponse>> updateProfile(
            @Valid @RequestBody com.biowaste.model.dto.request.UpdateVendorProfileRequest request, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", vendorService.updateProfile(auth.getName(), request)));
    }

    @PostMapping("/reset-data")
    public ResponseEntity<ApiResponse<Void>> resetDemoData() {
        dataInitializer.run();
        return ResponseEntity.ok(ApiResponse.success("Demo data reset successfully", null));
    }
}
