package com.biowaste.service;

import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.response.UserProfileResponse;
import com.biowaste.model.dto.response.VendorProfileResponse;
import com.biowaste.model.entity.*;
import com.biowaste.model.enums.PaymentStatus;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.biowaste.util.PdfGeneratorUtil;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final DisposalReportRepository disposalReportRepository;
    private final PaymentRepository paymentRepository;
    private final RequestStatusHistoryRepository requestStatusHistoryRepository;
    private final RequestImageRepository requestImageRepository;
    private final AuditLogRepository auditLogRepository;
    private final VendorSubscriptionRepository vendorSubscriptionRepository;
    private final PdfGeneratorUtil pdfGeneratorUtil;
    private final JdbcTemplate jdbcTemplate;

    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .filter(u -> !u.getEmail().equalsIgnoreCase("admin@biowaste.io"))
                .map(u -> UserProfileResponse.builder()
                        .id(u.getId()).name(u.getName()).mobile(u.getMobile())
                        .email(u.getEmail()).company(u.getCompany())
                        .state(u.getState() != null ? u.getState().getName() : null)
                        .district(u.getDistrict() != null ? u.getDistrict().getName() : null)
                        .city(u.getCity() != null ? u.getCity().getName() : null)
                        .pincode(u.getPincode()).createdAt(u.getCreatedAt())
                        .active(u.isActive())
                        .build())
                .collect(Collectors.toList());
    }

    public List<VendorProfileResponse> getAllVendors() {
        return vendorRepository.findAll().stream()
                .map(v -> VendorProfileResponse.builder()
                        .id(v.getId()).name(v.getName()).contact(v.getContact())
                        .email(v.getEmail()).company(v.getCompany())
                        .state(v.getState() != null ? v.getState().getName() : null)
                        .district(v.getDistrict() != null ? v.getDistrict().getName() : null)
                        .city(v.getCity() != null ? v.getCity().getName() : null)
                        .pincode(v.getPincode())
                        .subscriptionStatus(v.getSubscriptionStatus().name())
                        .subscriptionExpiry(v.getSubscriptionExpiry())
                        .rating(v.getRating()).completedPickups(v.getCompletedPickups())
                        .createdAt(v.getCreatedAt())
                        .active(v.isActive())
                        .serviceArea(v.getServiceArea())
                        .build())
                .collect(Collectors.toList());
    }

    public void toggleUserActive(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!user.isActive());
        userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor("Platform Admin")
                .action(user.isActive() ? "Activate User" : "Suspend User")
                .entity(user.getName())
                .createdAt(LocalDateTime.now())
                .build());
    }

    public void toggleVendorActive(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        vendor.setActive(!vendor.isActive());
        vendorRepository.save(vendor);

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor("Platform Admin")
                .action(vendor.isActive() ? "Activate Vendor" : "Suspend Vendor")
                .entity(vendor.getName())
                .createdAt(LocalDateTime.now())
                .build());
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<PickupRequest> requests = pickupRequestRepository.findByUserOrderByCreatedAtDesc(user);
        for (PickupRequest req : requests) {
            paymentRepository.findByPickupRequestId(req.getId()).ifPresent(paymentRepository::delete);
            List<RequestStatusHistory> histories = requestStatusHistoryRepository.findByPickupRequestIdOrderByCreatedAtAsc(req.getId());
            requestStatusHistoryRepository.deleteAll(histories);
            disposalReportRepository.findByPickupRequestIdAndRole(req.getId(), "USER").ifPresent(disposalReportRepository::delete);
            disposalReportRepository.findByPickupRequestIdAndRole(req.getId(), "VENDOR").ifPresent(disposalReportRepository::delete);
            List<RequestImage> images = requestImageRepository.findByPickupRequestId(req.getId());
            requestImageRepository.deleteAll(images);
            pickupRequestRepository.delete(req);
        }

        userRepository.delete(user);

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor("Platform Admin")
                .action("Delete User")
                .entity(user.getName())
                .createdAt(LocalDateTime.now())
                .build());
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteVendor(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        List<PickupRequest> requests = pickupRequestRepository.findByVendorOrderByCreatedAtDesc(vendor);
        for (PickupRequest req : requests) {
            paymentRepository.findByPickupRequestId(req.getId()).ifPresent(paymentRepository::delete);
            List<RequestStatusHistory> histories = requestStatusHistoryRepository.findByPickupRequestIdOrderByCreatedAtAsc(req.getId());
            requestStatusHistoryRepository.deleteAll(histories);
            disposalReportRepository.findByPickupRequestIdAndRole(req.getId(), "USER").ifPresent(disposalReportRepository::delete);
            disposalReportRepository.findByPickupRequestIdAndRole(req.getId(), "VENDOR").ifPresent(disposalReportRepository::delete);
            List<RequestImage> images = requestImageRepository.findByPickupRequestId(req.getId());
            requestImageRepository.deleteAll(images);
            pickupRequestRepository.delete(req);
        }

        // Delete vendor subscriptions via native query to avoid adding new repo
        jdbcTemplate.update("DELETE FROM vendor_subscriptions WHERE vendor_id = ?", vendorId);

        vendorRepository.delete(vendor);

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor("Platform Admin")
                .action("Delete Vendor")
                .entity(vendor.getName())
                .createdAt(LocalDateTime.now())
                .build());
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogRepository.findAllByOrderByTimeDesc();
    }

    public List<Map<String, Object>> getAllRequests() {
        return pickupRequestRepository.findAll().stream()
                .sorted(Comparator.comparing(PickupRequest::getCreatedAt).reversed())
                .map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", r.getId());
                    map.put("requestId", r.getRequestId());
                    map.put("userName", r.getUser() != null ? r.getUser().getName() : "—");
                    map.put("vendorName", r.getVendor() != null ? r.getVendor().getName() : "—");
                    map.put("category", r.getCategory() != null ? r.getCategory().getName() : "—");
                    map.put("quantity", r.getQuantity());
                    map.put("unit", r.getUnit() != null ? r.getUnit().name() : "—");
                    map.put("city", r.getUser() != null && r.getUser().getCity() != null ? r.getUser().getCity().getName() : "—");
                    map.put("createdAt", r.getCreatedAt());
                    map.put("status", r.getStatus() != null ? r.getStatus().name() : "—");
                    map.put("amount", r.getTotalAmount());
                    return map;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAllSubscriptions() {
        return vendorSubscriptionRepository.findAll().stream()
                .map(sub -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", sub.getId());
                    map.put("vendorName", sub.getVendor() != null ? sub.getVendor().getName() : "—");
                    map.put("vendorEmail", sub.getVendor() != null ? sub.getVendor().getEmail() : "—");
                    map.put("plan", sub.getPlanName() != null ? sub.getPlanName() : "—");
                    map.put("billingCycle", sub.getBillingCycle());
                    map.put("amount", sub.getAmount());
                    map.put("transactionRef", sub.getTransactionRef());
                    map.put("screenshot", sub.getPaymentScreenshot());
                    map.put("status", sub.getStatus() != null ? sub.getStatus().name() : "—");
                    map.put("expiry", sub.getValidUntil());
                    map.put("createdAt", sub.getCreatedAt());

                    long daysLeft = 0;
                    if (sub.getValidUntil() != null) {
                        daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), sub.getValidUntil());
                    }
                    map.put("daysLeft", daysLeft);
                    return map;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalVendors = vendorRepository.count();
        
        long activeRequests = pickupRequestRepository.findAll().stream()
                .filter(r -> r.getStatus() != RequestStatus.CLOSED 
                        && r.getStatus() != RequestStatus.REJECTED 
                        && r.getStatus() != RequestStatus.DRAFT)
                .count();

        // Dynamically compute sum of PAID request amounts
        BigDecimal totalRevenue = pickupRequestRepository.findAll().stream()
                .filter(r -> r.getPaymentStatus() == PaymentStatus.PAID && r.getTotalAmount() != null)
                .map(PickupRequest::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal platformFees = pickupRequestRepository.findAll().stream()
                .filter(r -> r.getPaymentStatus() == PaymentStatus.PAID && r.getPlatformFee() != null)
                .map(PickupRequest::getPlatformFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long reportsGenerated = disposalReportRepository.count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalVendors", totalVendors);
        stats.put("activeRequests", activeRequests);
        stats.put("totalRevenue", totalRevenue);
        stats.put("platformFees", platformFees);
        stats.put("reportsGenerated", reportsGenerated);
        
        // Payouts = Revenue - Platform Fees
        stats.put("vendorPayouts", totalRevenue.subtract(platformFees));
        
        return stats;
    }

    public Map<String, Object> getDashboardCharts() {
        // Group by month for Jan-Jun
        List<PickupRequest> paidRequests = pickupRequestRepository.findAll().stream()
                .filter(r -> r.getPaymentStatus() == PaymentStatus.PAID && r.getCreatedAt() != null)
                .collect(Collectors.toList());

        // Array matching Jan, Feb, Mar, Apr, May, Jun
        double[] monthlyRevenue = new double[6];
        double[] monthlyFees = new double[6];
        double[] monthlyPayouts = new double[6];

        for (PickupRequest r : paidRequests) {
            int monthValue = r.getCreatedAt().getMonthValue(); // 1 to 12
            if (monthValue >= 1 && monthValue <= 6) {
                double amt = r.getTotalAmount() != null ? r.getTotalAmount().doubleValue() : 0.0;
                double fee = r.getPlatformFee() != null ? r.getPlatformFee().doubleValue() : 0.0;
                monthlyRevenue[monthValue - 1] += amt;
                monthlyFees[monthValue - 1] += fee;
                monthlyPayouts[monthValue - 1] += (amt - fee);
            }
        }

        // Requests by status
        List<PickupRequest> allRequests = pickupRequestRepository.findAll();
        long submitted = allRequests.stream().filter(r -> r.getStatus() == RequestStatus.SUBMITTED).count();
        long awaitingPayment = allRequests.stream().filter(r -> r.getStatus() == RequestStatus.AWAITING_PAYMENT).count();
        long disposedOff = allRequests.stream().filter(r -> r.getStatus() == RequestStatus.DISPOSED_OFF).count();
        long closed = allRequests.stream().filter(r -> r.getStatus() == RequestStatus.CLOSED).count();

        Map<String, Object> charts = new HashMap<>();
        charts.put("months", Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun"));
        charts.put("revenueTrend", monthlyRevenue);
        charts.put("feesTrend", monthlyFees);
        charts.put("payoutsTrend", monthlyPayouts);
        
        Map<String, Long> statusDistribution = new HashMap<>();
        statusDistribution.put("Submitted", submitted);
        statusDistribution.put("Awaiting Payment", awaitingPayment);
        statusDistribution.put("Disposed Off", disposedOff);
        statusDistribution.put("Closed", closed);
        charts.put("statusDistribution", statusDistribution);

        return charts;
    }

    public UserProfileResponse getUserById(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserProfileResponse.builder()
                .id(u.getId()).name(u.getName()).mobile(u.getMobile())
                .email(u.getEmail()).company(u.getCompany())
                .state(u.getState() != null ? u.getState().getName() : null)
                .district(u.getDistrict() != null ? u.getDistrict().getName() : null)
                .city(u.getCity() != null ? u.getCity().getName() : null)
                .pincode(u.getPincode()).createdAt(u.getCreatedAt())
                .active(u.isActive())
                .build();
    }

    public VendorProfileResponse getVendorById(Long id) {
        Vendor v = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        return VendorProfileResponse.builder()
                .id(v.getId()).name(v.getName()).contact(v.getContact())
                .email(v.getEmail()).company(v.getCompany())
                .state(v.getState() != null ? v.getState().getName() : null)
                .district(v.getDistrict() != null ? v.getDistrict().getName() : null)
                .city(v.getCity() != null ? v.getCity().getName() : null)
                .pincode(v.getPincode())
                .subscriptionStatus(v.getSubscriptionStatus().name())
                .subscriptionExpiry(v.getSubscriptionExpiry())
                .rating(v.getRating()).completedPickups(v.getCompletedPickups())
                .createdAt(v.getCreatedAt())
                .active(v.isActive())
                .serviceArea(v.getServiceArea())
                .build();
    }

    public Map<String, Object> getSubscriptionById(Long id) {
        VendorSubscription sub = vendorSubscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        Map<String, Object> map = new HashMap<>();
        map.put("id", sub.getId());
        map.put("vendorName", sub.getVendor() != null ? sub.getVendor().getName() : "—");
        map.put("vendorEmail", sub.getVendor() != null ? sub.getVendor().getEmail() : "—");
        map.put("amount", sub.getAmount());
        map.put("plan", sub.getPlanName());
        map.put("billingCycle", sub.getBillingCycle());
        map.put("transactionRef", sub.getTransactionRef());
        map.put("screenshot", sub.getPaymentScreenshot());
        map.put("status", sub.getStatus() != null ? sub.getStatus().name() : "—");
        map.put("expiry", sub.getValidUntil());
        map.put("createdAt", sub.getCreatedAt());
        return map;
    }

    public byte[] downloadUserProfilePdf(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return pdfGeneratorUtil.generateUserProfilePdf(u);
    }

    public byte[] downloadVendorProfilePdf(Long vendorId) {
        Vendor v = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        return pdfGeneratorUtil.generateVendorProfilePdf(v);
    }

    public byte[] downloadSubscriptionPdf(Long subscriptionId) {
        VendorSubscription sub = vendorSubscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        return pdfGeneratorUtil.generateSubscriptionPdf(sub, sub.getPlanName());
    }
}
