package com.biowaste.controller;

import com.biowaste.model.dto.request.ActivateSubscriptionRequest;
import com.biowaste.model.dto.request.VerifyPaymentRequest;
import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.UserProfileResponse;
import com.biowaste.model.dto.response.VendorProfileResponse;
import com.biowaste.model.entity.AuditLog;
import com.biowaste.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import com.biowaste.model.dto.response.PickupRequestResponse;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;
    private final RequestService requestService;
    private final ReportService reportService;

    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardStats()));
    }

    @GetMapping("/dashboard/charts")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardCharts() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardCharts()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @PutMapping("/users/{id}/toggle-active")
    public ResponseEntity<ApiResponse<Void>> toggleUserActive(@PathVariable Long id) {
        adminService.toggleUserActive(id);
        return ResponseEntity.ok(ApiResponse.success("User status updated", null));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @GetMapping("/vendors")
    public ResponseEntity<ApiResponse<List<VendorProfileResponse>>> getAllVendors() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllVendors()));
    }

    @PutMapping("/vendors/{id}/toggle-active")
    public ResponseEntity<ApiResponse<Void>> toggleVendorActive(@PathVariable Long id) {
        adminService.toggleVendorActive(id);
        return ResponseEntity.ok(ApiResponse.success("Vendor status updated", null));
    }

    @DeleteMapping("/vendors/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVendor(@PathVariable Long id) {
        adminService.deleteVendor(id);
        return ResponseEntity.ok(ApiResponse.success("Vendor deleted successfully", null));
    }

    @GetMapping("/payments/pending")
    public ResponseEntity<ApiResponse<List<?>>> getPendingPayments() {
        var payments = paymentService.getPendingVerifications();
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @PutMapping("/payments/verify")
    public ResponseEntity<ApiResponse<Void>> verifyPayment(
            @RequestBody VerifyPaymentRequest request, Authentication auth) {
        paymentService.verifyPayment(1L, request.getPaymentId(), request.getAdminRemarks());
        return ResponseEntity.ok(ApiResponse.success("Payment verified", null));
    }

    @PutMapping("/payments/reject")
    public ResponseEntity<ApiResponse<Void>> rejectPayment(
            @RequestBody VerifyPaymentRequest request, Authentication auth) {
        paymentService.rejectPayment(1L, request.getPaymentId(), request.getAdminRemarks());
        return ResponseEntity.ok(ApiResponse.success("Payment rejected", null));
    }

    @GetMapping("/subscriptions/pending")
    public ResponseEntity<ApiResponse<List<?>>> getPendingSubscriptions() {
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.getPendingSubscriptions()));
    }

    @PutMapping("/subscriptions/activate")
    public ResponseEntity<ApiResponse<Void>> activateSubscription(
            @RequestBody ActivateSubscriptionRequest request, Authentication auth) {
        subscriptionService.activateSubscription(1L, request.getSubscriptionId());
        return ResponseEntity.ok(ApiResponse.success("Subscription activated", null));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllRequests() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllRequests()));
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllSubscriptions() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllSubscriptions()));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAuditLogs()));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserById(id)));
    }

    @GetMapping("/users/{id}/download")
    public ResponseEntity<Resource> downloadUserPdf(@PathVariable Long id) {
        byte[] pdfBytes = adminService.downloadUserProfilePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=user_profile_" + id + ".pdf")
                .body(new ByteArrayResource(pdfBytes));
    }

    @GetMapping("/vendors/{id}")
    public ResponseEntity<ApiResponse<VendorProfileResponse>> getVendorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getVendorById(id)));
    }

    @GetMapping("/vendors/{id}/download")
    public ResponseEntity<Resource> downloadVendorPdf(@PathVariable Long id) {
        byte[] pdfBytes = adminService.downloadVendorProfilePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vendor_profile_" + id + ".pdf")
                .body(new ByteArrayResource(pdfBytes));
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(requestService.getRequestDetail(id)));
    }

    @GetMapping("/requests/{id}/download")
    public ResponseEntity<Resource> downloadRequestPdf(@PathVariable Long id) {
        byte[] pdfBytes = reportService.generateRequestDetailsPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=request_details_" + id + ".pdf")
                .body(new ByteArrayResource(pdfBytes));
    }

    @GetMapping("/subscriptions/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSubscriptionById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSubscriptionById(id)));
    }

    @GetMapping("/subscriptions/{id}/download")
    public ResponseEntity<Resource> downloadSubscriptionPdf(@PathVariable Long id) {
        byte[] pdfBytes = adminService.downloadSubscriptionPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=subscription_invoice_" + id + ".pdf")
                .body(new ByteArrayResource(pdfBytes));
    }
}
