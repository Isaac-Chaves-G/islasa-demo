package com.icesi.fitnessapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RoleForm {

    @NotBlank(message = "El nombre del rol es obligatorio.")
    private String name;

    private String description;

    private List<Long> permissionIds;
}
