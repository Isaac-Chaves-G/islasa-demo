package com.icesi.fitnessapp.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionRequestDTO {
    @NotBlank
    private String name;
    private String description;
}
