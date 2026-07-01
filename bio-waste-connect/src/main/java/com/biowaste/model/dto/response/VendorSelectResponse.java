package com.biowaste.model.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendorSelectResponse {
    private Long id;
    private String name;
    private String district;
    private String city;
    private Double rating;
    private Integer completedPickups;
    private Double avgResponseTime;
    private String serviceArea;
    private java.util.Set<String> preferredCategories;
}
