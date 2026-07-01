package com.biowaste.model.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendorKpiResponse {
    private long totalRequestsReceived;
    private long pendingRequests;
    private long pendingPaymentRequests;
    private long inProgressRequests;
    private long completedRequests;
    private double totalEarnings;
    private double totalQuantityCollected;
    private double acceptanceRate;
    private double avgResponseTimeHours;
}
