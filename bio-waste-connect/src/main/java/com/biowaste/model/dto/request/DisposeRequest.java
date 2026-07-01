package com.biowaste.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DisposeRequest {

    @NotBlank
    private String disposalFacility;

    @NotBlank
    private String disposalDate;
}
