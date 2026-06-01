package com.icesi.fitnessapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionForm {

    @NotBlank(message = "El nombre del permiso es obligatorio.")
    private String name;

    private String description;
}
