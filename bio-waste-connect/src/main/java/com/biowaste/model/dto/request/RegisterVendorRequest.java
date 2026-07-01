package com.biowaste.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterVendorRequest {

    @NotBlank @Size(min = 2, max = 100)
    private String name;

    @NotBlank @Pattern(regexp = "^[0-9]{10}$")
    private String contact;

    private String company;

    @NotBlank @Email
    private String email;

    @NotNull
    private Long stateId;

    @NotNull
    private Long districtId;

    @NotNull
    private Long cityId;

    @NotBlank @Pattern(regexp = "^[0-9]{6}$")
    private String pincode;

    @NotBlank @Size(min = 6, max = 100)
    private String password;

    private Set<Long> preferredCategoryIds;
}
