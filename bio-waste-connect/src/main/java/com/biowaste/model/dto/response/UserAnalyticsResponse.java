package com.biowaste.model.dto.response;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAnalyticsResponse {
    private Map<String, Double> wasteByCategory;
    private List<ChartDataPoint> monthlyTrend;
    private List<ChartDataPoint> spendTrend;
    private Map<String, Long> statusDistribution;
    private Map<String, Long> vendorUsage;
}
