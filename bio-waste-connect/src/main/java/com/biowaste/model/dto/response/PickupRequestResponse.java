package com.biowaste.model.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PickupRequestResponse {
    private Long id;
    private String requestId;
    private String userName;
    private String vendorName;
    private String category;
    private String customCategory;
    private String subCategory;
    private Double quantity;
    private String unit;
    private String pickupLocation;
    private LocalDate pickupDate;
    private LocalTime pickupTime;
    private String status;
    private BigDecimal vendorCost;
    private BigDecimal additionalCharges;
    private BigDecimal platformFee;
    private BigDecimal totalAmount;
    private String paymentStatus;
    private String disposalMethod;
    private String disposalFacility;
    private LocalDate disposalDate;
    private String rejectReason;
    private String vendorRemarks;
    private Boolean hazardous;
    private String contactPerson;
    private String alternateContact;
    private String specialInstructions;
    private String remarks;
    private List<String> wasteImages;
    private String disposalEvidencePath;
    private String paymentScreenshotPath;
    private String transactionRef;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
