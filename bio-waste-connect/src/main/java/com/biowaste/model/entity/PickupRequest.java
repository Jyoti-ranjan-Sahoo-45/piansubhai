package com.biowaste.model.entity;

import com.biowaste.model.enums.PaymentStatus;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.model.enums.WasteUnit;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pickup_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PickupRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private WasteCategory category;

    private String customCategory;

    private String subCategory;

    @Column(nullable = false)
    private Double quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WasteUnit unit;

    @Column(nullable = false)
    private String pickupLocation;

    @Column(nullable = false)
    private LocalDate pickupDate;

    @Column(nullable = false)
    private LocalTime pickupTime;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.SUBMITTED;

    private BigDecimal vendorCost;

    private BigDecimal additionalCharges;

    private BigDecimal platformFee;

    private BigDecimal totalAmount;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    private String disposalMethod;

    private String disposalFacility;

    private LocalDate disposalDate;

    private String disposalEvidencePath;

    private String rejectReason;

    private String vendorRemarks;

    @Builder.Default
    private Boolean hazardous = false;

    private String contactPerson;

    private String alternateContact;

    private String specialInstructions;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @OneToMany(mappedBy = "pickupRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RequestImage> images = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
