package com.biowaste.service;

import com.biowaste.exception.BadRequestException;
import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.entity.Vendor;
import com.biowaste.model.entity.VendorSubscription;
import com.biowaste.model.enums.SubscriptionStatus;
import com.biowaste.repository.VendorRepository;
import com.biowaste.repository.VendorSubscriptionRepository;
import com.biowaste.repository.AuditLogRepository;
import com.biowaste.model.entity.AuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final VendorSubscriptionRepository subscriptionRepository;
    private final VendorRepository vendorRepository;
    private final VendorService vendorService;
    private final NotificationService notificationService;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.platform.subscription-amount}")
    private BigDecimal subscriptionAmount;

    @Value("${app.platform.subscription-days}")
    private int subscriptionDays;

    @Transactional
    public void initiateSubscription(String vendorEmail, String screenshotPath) {
        initiateSubscription(vendorEmail, screenshotPath, null, null, null, null);
    }

    @Transactional
    public void initiateSubscription(String vendorEmail, String screenshotPath, String planName,
                                     BigDecimal amount, String billingCycle, String transactionRef) {
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);

        // The amount must reflect the plan the vendor actually selected (Bug 46),
        // falling back to the configured platform default if not supplied.
        BigDecimal effectiveAmount = amount != null ? amount : subscriptionAmount;

        VendorSubscription subscription = VendorSubscription.builder()
                .vendor(vendor)
                .amount(effectiveAmount)
                .planName(planName != null ? planName : "Professional")
                .billingCycle(billingCycle != null ? billingCycle : "monthly")
                .transactionRef(transactionRef)
                .paymentScreenshot(screenshotPath)
                .status(SubscriptionStatus.PENDING)
                .build();

        subscriptionRepository.save(subscription);

        notificationService.createNotification(
                vendor.getId(), "VENDOR",
                "Payment Submitted",
                "Your subscription payment for the " + subscription.getPlanName()
                        + " plan was submitted and is awaiting admin approval.",
                "SUBSCRIPTION_SUBMITTED"
        );

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor(vendor.getName())
                .action("Subscription Initiated: " + subscription.getPlanName())
                .entity("SUB-" + subscription.getId())
                .createdAt(LocalDateTime.now())
                .build());
    }

    /** Detailed status used by the vendor subscription screen (Bug 13/15). */
    public java.util.Map<String, Object> getSubscriptionStatusDetails(String vendorEmail) {
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("status", vendor.getSubscriptionStatus().name());
        response.put("expiry", vendor.getSubscriptionExpiry());

        // Latest ACTIVE subscription provides the current cycle's start date.
        subscriptionRepository.findTopByVendorIdAndStatusOrderByCreatedAtDesc(vendor.getId(), SubscriptionStatus.ACTIVE)
                .ifPresent(active -> {
                    response.put("cycleStart", active.getValidFrom());
                    response.put("cycleEnd", active.getValidUntil());
                    response.put("planName", active.getPlanName());
                });

        // A PENDING subscription means the vendor is waiting for admin approval.
        subscriptionRepository.findTopByVendorIdAndStatusOrderByCreatedAtDesc(vendor.getId(), SubscriptionStatus.PENDING)
                .ifPresent(pending -> {
                    response.put("pendingApproval", true);
                    response.put("pendingPlan", pending.getPlanName());
                    response.put("pendingAmount", pending.getAmount());
                    response.put("pendingSince", pending.getCreatedAt());
                });

        return response;
    }

    @Transactional
    public void activateSubscription(Long adminId, Long subscriptionId) {
        VendorSubscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new BadRequestException("Subscription already processed");
        }

        LocalDateTime now = LocalDateTime.now();
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setActivatedBy(adminId);
        subscription.setValidFrom(now);
        subscription.setValidUntil(now.plusDays(subscriptionDays));
        subscriptionRepository.save(subscription);

        Vendor vendor = subscription.getVendor();
        vendor.setSubscriptionStatus(SubscriptionStatus.ACTIVE);
        vendor.setSubscriptionExpiry(now.plusDays(subscriptionDays));
        vendorRepository.save(vendor);

        notificationService.createNotification(
                vendor.getId(), "VENDOR",
                "Subscription Activated",
                "Your subscription is active until " + now.plusDays(subscriptionDays).toLocalDate() + ". You can now accept requests.",
                "SUBSCRIPTION_ACTIVATED"
        );

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor("Admin")
                .action("Subscription Activated: " + subscription.getPlanName())
                .entity("SUB-" + subscription.getId())
                .createdAt(LocalDateTime.now())
                .build());
    }

    public List<VendorSubscription> getPendingSubscriptions() {
        return subscriptionRepository.findByStatus(SubscriptionStatus.PENDING);
    }

    public boolean isSubscriptionActive(Vendor vendor) {
        if (vendor.getSubscriptionStatus() != SubscriptionStatus.ACTIVE) {
            return false;
        }
        if (vendor.getSubscriptionExpiry() != null && vendor.getSubscriptionExpiry().isBefore(LocalDateTime.now())) {
            vendor.setSubscriptionStatus(SubscriptionStatus.EXPIRED);
            vendorRepository.save(vendor);
            return false;
        }
        return true;
    }
}
