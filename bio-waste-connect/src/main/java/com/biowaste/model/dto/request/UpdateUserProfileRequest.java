package com.biowaste.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateUserProfileRequest {

    @NotBlank @Size(min = 2, max = 100)
    private String name;

    @NotBlank @Pattern(regexp = "^[0-9]{10}$")
    private String mobile;

    private String company;

    private String state;

    private String district;

    private String city;

    private String pincode;
}
