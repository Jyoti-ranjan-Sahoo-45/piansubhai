package com.biowaste.model.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendorProfileResponse {
    private Long id;
    private String name;
    private String contact;
    private String company;
    private String email;
    private String state;
    private String district;
    private String city;
    private String pincode;
    private String subscriptionStatus;
    private LocalDateTime subscriptionExpiry;
    private Double rating;
    private Integer completedPickups;
    private Double avgResponseTime;
    private String serviceArea;
    private Set<String> preferredCategories;
    private LocalDateTime createdAt;
    private boolean active;
}
