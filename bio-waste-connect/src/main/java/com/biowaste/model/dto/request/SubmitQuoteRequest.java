package com.biowaste.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SubmitQuoteRequest {
    @NotNull @PositiveOrZero
    private BigDecimal pickupCost;

    private BigDecimal additionalCharges;

    private String disposalMethod;

    private String remarks;
}
