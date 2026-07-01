package com.biowaste.controller;

import com.biowaste.model.dto.request.AcceptRequest;
import com.biowaste.model.dto.request.CreatePickupRequest;
import com.biowaste.model.dto.request.RejectRequest;
import com.biowaste.model.dto.request.SubmitPaymentRequest;
import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.model.dto.response.PickupRequestResponse;
import com.biowaste.model.dto.response.UserProfileResponse;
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

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RequestService requestService;
    private final PaymentService paymentService;
    private final ReportService reportService;
    private final FileStorageService fileStorageService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(auth.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @Valid @RequestBody com.biowaste.model.dto.request.UpdateUserProfileRequest request, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", userService.updateProfile(auth.getName(), request)));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<Page<PickupRequestResponse>>> getRequests(
            Authentication auth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long vendorId,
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
        Page<PickupRequestResponse> requests = requestService.getUserRequests(
                auth.getName(), status, category, search, vendorId, paymentStatus, start, end, PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(requests));
    }

    @PostMapping("/requests")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> createRequest(
            Authentication auth, @Valid @RequestBody CreatePickupRequest request) {
        PickupRequestResponse response = requestService.createRequest(auth.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Request created successfully", response));
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> getRequestDetail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(requestService.getRequestDetail(id)));
    }

    @PostMapping("/requests/{id}/accept-quote")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> acceptQuote(@PathVariable Long id, Authentication auth) {
        PickupRequestResponse response = requestService.acceptQuote(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Quote accepted. Please proceed to payment.", response));
    }

    @PostMapping("/requests/{id}/reject-quote")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> rejectQuote(@PathVariable Long id, Authentication auth) {
        PickupRequestResponse response = requestService.rejectQuote(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Quote rejected successfully", response));
    }

    @PostMapping("/requests/{id}/raise-issue")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> raiseIssue(
            @PathVariable Long id,
            @RequestParam String remarks,
            Authentication auth) {
        PickupRequestResponse response = requestService.raiseIssue(id, auth.getName(), remarks);
        return ResponseEntity.ok(ApiResponse.success("Issue raised successfully", response));
    }

    @PostMapping("/requests/{id}/submit-payment")
    public ResponseEntity<ApiResponse<Void>> submitPayment(
            @PathVariable Long id,
            @RequestParam String transactionRef,
            @RequestParam("screenshot") MultipartFile screenshot,
            Authentication auth) {
        String screenshotPath = fileStorageService.storeFile(screenshot);
        paymentService.submitPayment(id, auth.getName(), transactionRef, screenshotPath);
        return ResponseEntity.ok(ApiResponse.success("Payment submitted for verification", null));
    }

    @PostMapping("/requests/{id}/confirm-pickup")
    public ResponseEntity<ApiResponse<PickupRequestResponse>> confirmPickup(
            @PathVariable Long id, Authentication auth) {
        PickupRequestResponse response = requestService.confirmPickup(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Pickup confirmed", response));
    }

    @GetMapping("/requests/{id}/report")
    public ResponseEntity<Resource> downloadReport(@PathVariable Long id) {
        byte[] pdfBytes = reportService.generateUserReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=disposal_report_" + id + ".pdf")
                .body(new org.springframework.core.io.ByteArrayResource(pdfBytes));
    }

    @GetMapping("/requests/{id}/details-pdf")
    public ResponseEntity<Resource> downloadRequestDetails(@PathVariable Long id) {
        byte[] pdfBytes = reportService.generateRequestDetailsPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=request_" + id + ".pdf")
                .body(new org.springframework.core.io.ByteArrayResource(pdfBytes));
    }
}
