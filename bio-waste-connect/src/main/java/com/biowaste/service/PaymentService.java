package com.biowaste.service;

import com.biowaste.exception.BadRequestException;
import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.response.PickupRequestResponse;
import com.biowaste.model.entity.Payment;
import com.biowaste.model.entity.PickupRequest;
import com.biowaste.model.enums.PaymentStatus;
import com.biowaste.model.enums.PaymentVerificationStatus;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.repository.PaymentRepository;
import com.biowaste.repository.PickupRequestRepository;
import com.biowaste.repository.AuditLogRepository;
import com.biowaste.model.entity.AuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final RequestService requestService;
    private final NotificationService notificationService;
    private final VendorService vendorService;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.platform.fee-percent}")
    private double feePercent;

    @Transactional
    public void submitPayment(Long requestId, String userEmail, String transactionRef, String screenshotPath) {
        PickupRequest request = requestService.getRequestEntity(requestId);

        if (request.getStatus() != RequestStatus.AWAITING_PAYMENT) {
            throw new BadRequestException("Request is not awaiting payment");
        }

        if (paymentRepository.findByPickupRequestId(requestId).isPresent()) {
            throw new BadRequestException("Payment already submitted for this request");
        }

        BigDecimal vendorAmount = request.getVendorCost();
        BigDecimal platformFee = vendorAmount.multiply(BigDecimal.valueOf(feePercent / 100));
        BigDecimal totalAmount = vendorAmount.add(platformFee);

        Payment payment = Payment.builder()
                .pickupRequest(request)
                .vendorAmount(vendorAmount)
                .platformFee(platformFee)
                .totalAmount(totalAmount)
                .transactionRef(transactionRef)
                .screenshotPath(screenshotPath)
                .status(PaymentVerificationStatus.PENDING_VERIFICATION)
                .build();

        paymentRepository.save(payment);

        request.setPlatformFee(platformFee);
        request.setTotalAmount(totalAmount);
        request.setStatus(RequestStatus.PAID);
        request.setPaymentStatus(PaymentStatus.PAID);
        pickupRequestRepository.save(request);

        requestService.saveStatusHistory(request, RequestStatus.AWAITING_PAYMENT, RequestStatus.PAID, userEmail, "USER");
    }

    @Transactional
    public void verifyPayment(Long adminId, Long paymentId, String remarks) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentVerificationStatus.PENDING_VERIFICATION) {
            throw new BadRequestException("Payment already verified or rejected");
        }

        payment.setStatus(PaymentVerificationStatus.VERIFIED);
        payment.setVerifiedBy(adminId);
        payment.setVerifiedAt(LocalDateTime.now());
        payment.setAdminRemarks(remarks);
        paymentRepository.save(payment);

        PickupRequest request = payment.getPickupRequest();
        request.setStatus(RequestStatus.SCHEDULED);
        pickupRequestRepository.save(request);

        requestService.saveStatusHistory(request, RequestStatus.PAID, RequestStatus.SCHEDULED, "Admin", "ADMIN");

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Payment Verified",
                "Your payment for request " + request.getRequestId() + " is verified. Pickup scheduled.",
                "PAYMENT_VERIFIED"
        );

        notificationService.createNotification(
                request.getVendor().getId(), "VENDOR",
                "Payment Confirmed",
                "Payment confirmed for request " + request.getRequestId() + ". Pickup scheduled on " + request.getPickupDate(),
                "PAYMENT_CONFIRMED"
        );
    }

    @Transactional
    public void rejectPayment(Long adminId, Long paymentId, String remarks) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentVerificationStatus.PENDING_VERIFICATION) {
            throw new BadRequestException("Payment already processed");
        }

        payment.setStatus(PaymentVerificationStatus.REJECTED);
        payment.setVerifiedBy(adminId);
        payment.setVerifiedAt(LocalDateTime.now());
        payment.setAdminRemarks(remarks);
        paymentRepository.save(payment);

        PickupRequest request = payment.getPickupRequest();
        request.setStatus(RequestStatus.AWAITING_PAYMENT);
        request.setPaymentStatus(PaymentStatus.PENDING);
        pickupRequestRepository.save(request);

        requestService.saveStatusHistory(request, RequestStatus.PAID, RequestStatus.AWAITING_PAYMENT, "Admin", "ADMIN", "Payment rejected: " + remarks);

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Payment Rejected",
                "Your payment for request " + request.getRequestId() + " was rejected. " + 
                (remarks != null ? "Reason: " + remarks : "Please re-upload."),
                "PAYMENT_REJECTED"
        );
    }

    public List<Payment> getPendingVerifications() {
        return paymentRepository.findByStatus(PaymentVerificationStatus.PENDING_VERIFICATION);
    }
}
