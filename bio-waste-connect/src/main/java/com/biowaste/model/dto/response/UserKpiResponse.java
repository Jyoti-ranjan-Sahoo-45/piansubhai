package com.biowaste.model.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserKpiResponse {
    private long totalRequests;
    private long activeRequests;
    private long completedRequests;
    private double totalQuantityDisposed;
    private double totalAmountSpent;
    private long pendingPaymentRequests;
    private long pendingQuotes;
    private double avgTurnaroundHours;
}
