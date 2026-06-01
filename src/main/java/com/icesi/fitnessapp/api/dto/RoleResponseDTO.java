package com.icesi.fitnessapp.api.dto;

import lombok.Data;
import java.util.Set;

@Data
public class RoleResponseDTO {
    private Long idRole;
    private String name;
    private String description;
    private Set<String> permissions;
}
