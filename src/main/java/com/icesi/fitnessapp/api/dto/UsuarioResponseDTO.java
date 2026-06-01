package com.icesi.fitnessapp.api.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioResponseDTO {
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private LocalDate fechaRegistro;
    private String roleName;
}
