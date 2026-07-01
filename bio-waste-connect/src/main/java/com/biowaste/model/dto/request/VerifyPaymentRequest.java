package com.biowaste.model.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VerifyPaymentRequest {

    @NotNull
    private Long paymentId;

    private String adminRemarks;
}
