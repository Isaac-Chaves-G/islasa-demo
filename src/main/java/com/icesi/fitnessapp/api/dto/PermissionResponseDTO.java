package com.icesi.fitnessapp.api.dto;

import lombok.Data;

@Data
public class PermissionResponseDTO {
    private Long idPermission;
    private String name;
    private String description;
}
