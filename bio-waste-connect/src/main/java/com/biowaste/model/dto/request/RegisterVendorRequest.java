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

    @NotBlank
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,100}$", message = "Password must be at least 8 characters long, contain at least one uppercase letter, one lowercase letter, one digit, and one special character")
    private String password;

    private Set<Long> preferredCategoryIds;
}
