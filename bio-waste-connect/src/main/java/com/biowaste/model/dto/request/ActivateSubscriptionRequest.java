package com.biowaste.model.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActivateSubscriptionRequest {

    @NotNull
    private Long subscriptionId;
}
