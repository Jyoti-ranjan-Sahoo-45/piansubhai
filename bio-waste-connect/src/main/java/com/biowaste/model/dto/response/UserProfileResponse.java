package com.biowaste.model.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfileResponse {
    private Long id;
    private String name;
    private String mobile;
    private String email;
    private String company;
    private String state;
    private String district;
    private String city;
    private String pincode;
    private LocalDateTime createdAt;
    private boolean active;
}
