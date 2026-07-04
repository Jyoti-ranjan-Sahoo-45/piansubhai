package com.biowaste.service;

import com.biowaste.exception.BadRequestException;
import com.biowaste.exception.ResourceNotFoundException;
import com.biowaste.model.dto.request.CreatePickupRequest;
import com.biowaste.model.dto.response.PickupRequestResponse;
import com.biowaste.model.entity.*;
import com.biowaste.model.enums.ImageType;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.model.enums.WasteUnit;
import com.biowaste.repository.*;
import com.biowaste.util.RequestIdGenerator;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final PickupRequestRepository pickupRequestRepository;
    private final RequestStatusHistoryRepository statusHistoryRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final RequestImageRepository requestImageRepository;
    private final UserService userService;
    private final VendorService vendorService;
    private final RequestIdGenerator requestIdGenerator;
    private final NotificationService notificationService;
    private final SubscriptionService subscriptionService;
    private final AuditLogRepository auditLogRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public PickupRequestResponse createRequest(String userEmail, CreatePickupRequest req) {
        User user = userService.getUserByEmail(userEmail);
        boolean isDraft = req.getIsDraft() != null && req.getIsDraft();

        Vendor vendor = null;
        if (req.getVendorId() != null) {
            vendor = vendorService.getVendorById(req.getVendorId());
        }

        WasteCategory category = null;
        if (req.getCategoryId() != null) {
            category = wasteCategoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        }

        if (!isDraft) {
            if (category == null) {
                throw new BadRequestException("Waste category is required");
            }
            if ("Others".equalsIgnoreCase(category.getName()) && (req.getCustomCategory() == null || req.getCustomCategory().isBlank())) {
                throw new BadRequestException("Custom category is required when selecting 'Others'");
            }
            if (req.getQuantity() == null || req.getQuantity() <= 0) {
                throw new BadRequestException("Quantity must be greater than zero");
            }
            if (req.getUnit() == null || req.getUnit().isBlank()) {
                throw new BadRequestException("Unit is required");
            }
            if (req.getPickupLocation() == null || req.getPickupLocation().isBlank()) {
                throw new BadRequestException("Pickup location is required");
            }
            if (req.getPickupDate() == null) {
                throw new BadRequestException("Pickup date is required");
            }
            if (req.getPickupDate().isBefore(LocalDate.now())) {
                throw new BadRequestException("Pickup date must be today or in the future");
            }
            if (req.getPickupTime() == null) {
                throw new BadRequestException("Pickup time is required");
            }
            if (vendor == null) {
                throw new BadRequestException("Vendor selection is required");
            }
        }

        RequestStatus initialStatus = isDraft ? RequestStatus.DRAFT : RequestStatus.SUBMITTED;

        PickupRequest request = PickupRequest.builder()
                .requestId(requestIdGenerator.generate())
                .user(user)
                .vendor(vendor)
                .category(category)
                .customCategory(req.getCustomCategory())
                .subCategory(req.getSubCategory())
                .quantity(req.getQuantity())
                .unit(req.getUnit() != null ? WasteUnit.valueOf(req.getUnit().toUpperCase()) : null)
                .pickupLocation(req.getPickupLocation())
                .pickupDate(req.getPickupDate())
                .pickupTime(req.getPickupTime())
                .status(initialStatus)
                .hazardous(req.getHazardous() != null && req.getHazardous())
                .contactPerson(req.getContactPerson())
                .alternateContact(req.getAlternateContact())
                .specialInstructions(req.getSpecialInstructions())
                .remarks(req.getRemarks())
                .build();

        request = pickupRequestRepository.save(request);

        if (req.getWasteImages() != null) {
            for (String imgPath : req.getWasteImages()) {
                requestImageRepository.save(RequestImage.builder()
                        .pickupRequest(request)
                        .imagePath(imgPath)
                        .type(ImageType.WASTE_IMAGE)
                        .build());
            }
        }

        saveStatusHistory(request, null, initialStatus, user.getEmail(), "USER");

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor(user.getName())
                .action(isDraft ? "Draft Request Created" : "Pickup Request Created")
                .entity(request.getRequestId())
                .createdAt(LocalDateTime.now())
                .build());

        if (!isDraft && vendor != null) {
            notificationService.createNotification(
                    vendor.getId(), "VENDOR",
                    "New Pickup Request",
                    "New pickup request " + request.getRequestId() + " received from " + user.getName(),
                    "NEW_REQUEST"
            );
        }

        return toResponse(request);
    }

    public Page<PickupRequestResponse> getUserRequests(String email, String status, String category,
                                                         String search, Long vendorId, String paymentStatus,
                                                         LocalDate startDate, LocalDate endDate, Pageable pageable) {
        User user = userService.getUserByEmail(email);

        Specification<PickupRequest> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user"), user));
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), RequestStatus.valueOf(status)));
            }
            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category").get("name"), category));
            }
            if (vendorId != null) {
                predicates.add(cb.equal(root.get("vendor").get("id"), vendorId));
            }
            if (paymentStatus != null && !paymentStatus.isEmpty()) {
                predicates.add(cb.equal(root.get("paymentStatus"), com.biowaste.model.enums.PaymentStatus.valueOf(paymentStatus)));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate.atStartOfDay()));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate.atTime(23, 59, 59)));
            }
            if (search != null && !search.isEmpty()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("requestId")), pattern),
                        cb.like(cb.lower(root.get("vendor").get("name")), pattern),
                        cb.like(cb.lower(root.get("category").get("name")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return pickupRequestRepository.findAll(spec, pageable).map(this::toResponse);
    }

    public Page<PickupRequestResponse> getVendorRequests(String email, String status, String category,
                                                           String search, String paymentStatus,
                                                           LocalDate startDate, LocalDate endDate, Pageable pageable) {
        Vendor vendor = vendorService.getVendorByEmail(email);
        validateVendorSubscription(vendor);

        Specification<PickupRequest> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("vendor"), vendor));
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), RequestStatus.valueOf(status)));
            }
            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category").get("name"), category));
            }
            if (paymentStatus != null && !paymentStatus.isEmpty()) {
                predicates.add(cb.equal(root.get("paymentStatus"), com.biowaste.model.enums.PaymentStatus.valueOf(paymentStatus)));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate.atStartOfDay()));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate.atTime(23, 59, 59)));
            }
            if (search != null && !search.isEmpty()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("requestId")), pattern),
                        cb.like(cb.lower(root.get("user").get("name")), pattern),
                        cb.like(cb.lower(root.get("category").get("name")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return pickupRequestRepository.findAll(spec, pageable).map(this::toResponse);
    }

    public PickupRequestResponse getRequestDetail(Long requestId) {
        PickupRequest request = pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        return toResponse(request);
    }

    public PickupRequestResponse getVendorRequestDetail(Long requestId, String vendorEmail) {
        PickupRequest request = pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        if (request.getVendor() == null || !request.getVendor().getId().equals(vendor.getId())) {
            throw new BadRequestException("Request not assigned to this vendor");
        }
        return toResponse(request);
    }

    public PickupRequest getRequestEntity(Long requestId) {
        return pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
    }

    private void validateVendorSubscription(Vendor vendor) {
        if (!subscriptionService.isSubscriptionActive(vendor)) {
            throw new BadRequestException("Active subscription required. Please check subscription status.");
        }
    }

    @Transactional
    public PickupRequestResponse acceptRequest(Long requestId, String vendorEmail, BigDecimal pickupCost, String disposalMethod) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (request.getStatus() != RequestStatus.SUBMITTED && request.getStatus() != RequestStatus.VENDOR_REVIEW) {
            throw new BadRequestException("Request is not in SUBMITTED or VENDOR_REVIEW status");
        }
        if (!request.getVendor().getId().equals(vendor.getId())) {
            throw new BadRequestException("Request not assigned to this vendor");
        }

        RequestStatus oldStatus = request.getStatus();

        if (pickupCost != null) {
            request.setVendorCost(pickupCost);
            request.setPlatformFee(pickupCost.multiply(BigDecimal.valueOf(0.05)));
            request.setTotalAmount(pickupCost.add(request.getPlatformFee()));
            request.setDisposalMethod(disposalMethod);
            request.setStatus(RequestStatus.AWAITING_USER_APPROVAL);
            request = pickupRequestRepository.save(request);

            saveStatusHistory(request, oldStatus, RequestStatus.AWAITING_USER_APPROVAL, vendor.getEmail(), "VENDOR");

            notificationService.createNotification(
                    request.getUser().getId(), "USER",
                    "Quote Provided",
                    "Vendor " + vendor.getName() + " quoted Rs. " + pickupCost + " for request " + request.getRequestId(),
                    "QUOTE_PROVIDED"
            );
        } else {
            request.setStatus(RequestStatus.ACCEPTED);
            request = pickupRequestRepository.save(request);

            saveStatusHistory(request, oldStatus, RequestStatus.ACCEPTED, vendor.getEmail(), "VENDOR");

            notificationService.createNotification(
                    request.getUser().getId(), "USER",
                    "Request Accepted",
                    "Vendor " + vendor.getName() + " accepted request " + request.getRequestId(),
                    "REQUEST_ACCEPTED"
            );
        }

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse submitQuote(Long requestId, String vendorEmail, BigDecimal pickupCost, BigDecimal additionalCharges, String disposalMethod, String remarks) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (request.getStatus() != RequestStatus.ACCEPTED && request.getStatus() != RequestStatus.SUBMITTED && request.getStatus() != RequestStatus.VENDOR_REVIEW) {
            throw new BadRequestException("Request is not in ACCEPTED, SUBMITTED or VENDOR_REVIEW status");
        }
        if (!request.getVendor().getId().equals(vendor.getId())) {
            throw new BadRequestException("Request not assigned to this vendor");
        }

        RequestStatus oldStatus = request.getStatus();

        request.setVendorCost(pickupCost);
        BigDecimal addCharges = additionalCharges != null ? additionalCharges : BigDecimal.ZERO;
        request.setAdditionalCharges(addCharges);
        BigDecimal vendorTotal = pickupCost.add(addCharges);
        BigDecimal platformFee = vendorTotal.multiply(BigDecimal.valueOf(0.05));
        request.setPlatformFee(platformFee);
        request.setTotalAmount(vendorTotal.add(platformFee));
        request.setDisposalMethod(disposalMethod);
        request.setVendorRemarks(remarks);
        request.setStatus(RequestStatus.AWAITING_USER_APPROVAL);
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.AWAITING_USER_APPROVAL, vendor.getEmail(), "VENDOR");

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Quote Provided",
                "Vendor " + vendor.getName() + " submitted a quote of Rs. " + request.getTotalAmount() + " for request " + request.getRequestId(),
                "QUOTE_PROVIDED"
        );

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse acceptQuote(Long requestId, String userEmail) {
        PickupRequest request = getRequestEntity(requestId);
        User user = userService.getUserByEmail(userEmail);

        if (request.getStatus() != RequestStatus.AWAITING_USER_APPROVAL && request.getStatus() != RequestStatus.QUOTE_SUBMITTED) {
            throw new BadRequestException("Request is not in AWAITING_USER_APPROVAL status");
        }
        if (!request.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Not your request");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.AWAITING_PAYMENT);
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.AWAITING_PAYMENT, user.getEmail(), "USER");

        if (request.getVendor() != null) {
            notificationService.createNotification(
                    request.getVendor().getId(), "VENDOR",
                    "Quote Approved",
                    "User approved your quote for request " + request.getRequestId() + ". Awaiting payment.",
                    "QUOTE_APPROVED"
            );
        }

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse rejectQuote(Long requestId, String userEmail) {
        PickupRequest request = getRequestEntity(requestId);
        User user = userService.getUserByEmail(userEmail);

        if (request.getStatus() != RequestStatus.AWAITING_USER_APPROVAL && request.getStatus() != RequestStatus.QUOTE_SUBMITTED) {
            throw new BadRequestException("Request is not in AWAITING_USER_APPROVAL status");
        }
        if (!request.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Not your request");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectReason("Quote rejected by user");
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.REJECTED, user.getEmail(), "USER", "Quote rejected by user");

        if (request.getVendor() != null) {
            notificationService.createNotification(
                    request.getVendor().getId(), "VENDOR",
                    "Quote Rejected",
                    "User rejected your quote for request " + request.getRequestId(),
                    "QUOTE_REJECTED"
            );
        }

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse rejectRequest(Long requestId, String vendorEmail, String remarks) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (request.getStatus() != RequestStatus.SUBMITTED && request.getStatus() != RequestStatus.VENDOR_REVIEW && request.getStatus() != RequestStatus.ACCEPTED) {
            throw new BadRequestException("Request is not in a rejectable status");
        }
        if (!request.getVendor().getId().equals(vendor.getId())) {
            throw new BadRequestException("Request not assigned to this vendor");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectReason(remarks);
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.REJECTED, vendor.getEmail(), "VENDOR", remarks);

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Request Rejected",
                "Vendor " + vendor.getName() + " rejected request " + request.getRequestId() + 
                (remarks != null ? ". Reason: " + remarks : ""),
                "REQUEST_REJECTED"
        );

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse completePickup(Long requestId, String vendorEmail) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (request.getStatus() != RequestStatus.SCHEDULED && request.getStatus() != RequestStatus.PICKUP_IN_PROGRESS && request.getStatus() != RequestStatus.PAID) {
            throw new BadRequestException("Request must be in PAID, SCHEDULED or PICKUP_IN_PROGRESS status");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.USER_CONFIRMATION_PENDING);
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.USER_CONFIRMATION_PENDING, vendor.getEmail(), "VENDOR");

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Pickup Completed - Confirm Required",
                "Vendor completed pickup for request " + request.getRequestId() + ". Please confirm.",
                "PICKUP_COMPLETED"
        );

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse confirmPickup(Long requestId, String userEmail) {
        PickupRequest request = getRequestEntity(requestId);
        User user = userService.getUserByEmail(userEmail);

        if (request.getStatus() != RequestStatus.USER_CONFIRMATION_PENDING && request.getStatus() != RequestStatus.PICKUP_COMPLETED) {
            throw new BadRequestException("Vendor has not completed pickup yet");
        }
        if (!request.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Not your request");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.CONFIRMED);
        request = pickupRequestRepository.save(request);

        saveStatusHistory(request, oldStatus, RequestStatus.CONFIRMED, user.getEmail(), "USER");

        if (request.getVendor() != null) {
            notificationService.createNotification(
                    request.getVendor().getId(), "VENDOR",
                    "Pickup Confirmed",
                    "User confirmed pickup for request " + request.getRequestId(),
                    "PICKUP_CONFIRMED"
            );
        }

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse raiseIssue(Long requestId, String userEmail, String remarks) {
        PickupRequest request = getRequestEntity(requestId);
        User user = userService.getUserByEmail(userEmail);

        if (!request.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Not your request");
        }

        saveStatusHistory(request, request.getStatus(), request.getStatus(), user.getEmail(), "USER", "User raised issue: " + remarks);

        if (request.getVendor() != null) {
            notificationService.createNotification(
                    request.getVendor().getId(), "VENDOR",
                    "Issue Raised by User",
                    "User raised an issue on request " + request.getRequestId() + ": " + remarks,
                    "ISSUE_RAISED"
            );
        }

        return toResponse(request);
    }

    @Transactional
    public PickupRequestResponse disposeRequest(Long requestId, String vendorEmail, String facility, LocalDate disposalDate) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (request.getStatus() != RequestStatus.CONFIRMED && request.getStatus() != RequestStatus.DISPOSED_OFF && request.getStatus() != RequestStatus.CLOSED) {
            throw new BadRequestException("Request must be in CONFIRMED status");
        }

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(RequestStatus.CLOSED);
        request.setDisposalFacility(facility);
        request.setDisposalDate(disposalDate);
        request = pickupRequestRepository.save(request);

        vendor.setCompletedPickups(vendor.getCompletedPickups() + 1);
        vendorRepository.save(vendor);

        saveStatusHistory(request, oldStatus, RequestStatus.CLOSED, vendor.getEmail(), "VENDOR");

        notificationService.createNotification(
                request.getUser().getId(), "USER",
                "Disposal Completed",
                "Waste for request " + request.getRequestId() + " has been disposed. Report available.",
                "DISPOSAL_COMPLETED"
        );

        return toResponse(request);
    }

    @Transactional
    public void saveDisposalEvidence(Long requestId, String vendorEmail, String path) {
        PickupRequest request = getRequestEntity(requestId);
        Vendor vendor = vendorService.getVendorByEmail(vendorEmail);
        validateVendorSubscription(vendor);

        if (!request.getVendor().getId().equals(vendor.getId())) {
            throw new BadRequestException("Request not assigned to this vendor");
        }
        request.setDisposalEvidencePath(path);
        pickupRequestRepository.save(request);
    }

    public void saveStatusHistory(PickupRequest request, RequestStatus from, RequestStatus to, String changedBy, String role) {
        saveStatusHistory(request, from, to, changedBy, role, null);
    }

    public void saveStatusHistory(PickupRequest request, RequestStatus from, RequestStatus to, String changedBy, String role, String remarks) {
        RequestStatusHistory history = RequestStatusHistory.builder()
                .pickupRequest(request)
                .fromStatus(from)
                .toStatus(to)
                .changedBy(changedBy)
                .changedByRole(role)
                .remarks(remarks)
                .build();
        statusHistoryRepository.save(history);

        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.now())
                .actor(changedBy != null ? changedBy : "System")
                .action("Status Transition: " + (from != null ? from.name() : "START") + " -> " + (to != null ? to.name() : "END"))
                .entity(request.getRequestId())
                .createdAt(LocalDateTime.now())
                .build());
    }

    private PickupRequestResponse toResponse(PickupRequest request) {
        List<String> wasteImages = requestImageRepository.findByPickupRequestIdAndType(request.getId(), ImageType.WASTE_IMAGE)
                .stream().map(RequestImage::getImagePath).collect(Collectors.toList());

        Payment payment = paymentRepository.findByPickupRequestId(request.getId()).orElse(null);

        return PickupRequestResponse.builder()
                .id(request.getId())
                .requestId(request.getRequestId())
                .userName(request.getUser().getName())
                .vendorName(request.getVendor() != null ? request.getVendor().getName() : null)
                .category(request.getCategory().getName())
                .customCategory(request.getCustomCategory())
                .subCategory(request.getSubCategory())
                .quantity(request.getQuantity())
                .unit(request.getUnit().name())
                .pickupLocation(request.getPickupLocation())
                .pickupDate(request.getPickupDate())
                .pickupTime(request.getPickupTime())
                .status(request.getStatus().name())
                .vendorCost(request.getVendorCost())
                .additionalCharges(request.getAdditionalCharges())
                .platformFee(request.getPlatformFee())
                .totalAmount(request.getTotalAmount())
                .paymentStatus(request.getPaymentStatus().name())
                .disposalMethod(request.getDisposalMethod())
                .disposalFacility(request.getDisposalFacility())
                .disposalDate(request.getDisposalDate())
                .rejectReason(request.getRejectReason())
                .vendorRemarks(request.getVendorRemarks())
                .hazardous(request.getHazardous())
                .contactPerson(request.getContactPerson())
                .alternateContact(request.getAlternateContact())
                .specialInstructions(request.getSpecialInstructions())
                .remarks(request.getRemarks())
                .wasteImages(wasteImages)
                .disposalEvidencePath(request.getDisposalEvidencePath())
                .paymentScreenshotPath(payment != null ? payment.getScreenshotPath() : null)
                .transactionRef(payment != null ? payment.getTransactionRef() : null)
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }

    private final VendorRepository vendorRepository;
}
