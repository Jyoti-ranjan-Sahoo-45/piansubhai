package com.biowaste.model.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreatePickupRequest {

    private Long categoryId;

    private String customCategory;

    private String subCategory;

    private Double quantity;

    private String unit;

    private String pickupLocation;

    private LocalDate pickupDate;

    private LocalTime pickupTime;

    private Long vendorId;

    private Boolean hazardous;

    private String contactPerson;

    private String alternateContact;

    private String specialInstructions;

    private String remarks;

    private Boolean isDraft;

    private java.util.List<String> wasteImages;
}
