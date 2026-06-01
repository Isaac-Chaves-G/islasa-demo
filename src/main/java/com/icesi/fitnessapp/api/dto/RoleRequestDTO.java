package com.icesi.fitnessapp.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Set;

@Data
public class RoleRequestDTO {
    @NotBlank
    private String name;
    private String description;
    private Set<Long> permissionIds;
}
