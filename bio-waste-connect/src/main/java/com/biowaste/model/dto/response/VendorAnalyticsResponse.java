package com.biowaste.model.dto.response;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendorAnalyticsResponse {
    private List<ChartDataPoint> earningsTrend;
    private Map<String, Long> requestsByCategory;
    private Map<String, Long> requestsByGeography;
    private List<ChartDataPoint> acceptanceVsRejection;
    private List<ChartDataPoint> cycleTime;
    private Map<String, Double> quantityByCategory;
}
