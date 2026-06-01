package com.icesi.fitnessapp.api.controller;

import com.icesi.fitnessapp.api.dto.UsuarioRequestDTO;
import com.icesi.fitnessapp.api.dto.UsuarioResponseDTO;
import com.icesi.fitnessapp.api.mapper.UsuarioMapper;
import com.icesi.fitnessapp.api.websocket.ActivityNotificationService;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios REST", description = "CRUD de usuarios")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente o inválido",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token requerido o inválido\"}"))),
    @ApiResponse(responseCode = "403", description = "Sin permisos suficientes",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Acceso denegado\"}")))
})
public class UsuarioRestController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final ActivityNotificationService activityNotificationService;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado\"}")))
    })
    public ResponseEntity<UsuarioResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioMapper.entityToDto(usuarioService.findById(id)));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los usuarios")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios")
    public ResponseEntity<List<UsuarioResponseDTO>> getAll() {
        return ResponseEntity.ok(usuarioService.findAll().stream()
                .map(usuarioMapper::entityToDto).toList());
    }

    @PostMapping
    @Operation(summary = "Crear usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "409", description = "El email ya está registrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"El email ya existe\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<UsuarioResponseDTO> create(@Valid @RequestBody UsuarioRequestDTO dto) {
        validateInstitutionalEmail(dto.getEmail());
        Usuario entity = usuarioMapper.dtoToEntity(dto);
        entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        Usuario saved = usuarioService.createUsuario(entity, dto.getRoleId());
        activityNotificationService.broadcast(
                "USUARIO",
                "Usuario creado: " + saved.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioMapper.entityToDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<UsuarioResponseDTO> update(@PathVariable Long id,
                                                      @Valid @RequestBody UsuarioRequestDTO dto) {
        validateInstitutionalEmail(dto.getEmail());
        Usuario entity = usuarioMapper.dtoToEntity(dto);
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        Usuario updated = usuarioService.updateUsuario(id, entity);
        activityNotificationService.broadcast(
                "USUARIO",
                "Usuario actualizado: " + updated.getEmail());
        return ResponseEntity.ok(usuarioMapper.entityToDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado\"}")))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        usuarioService.deleteUsuario(id);
        activityNotificationService.broadcast(
                "USUARIO",
                "Usuario eliminado (id=" + id + ")");
        return ResponseEntity.noContent().build();
    }

    private void validateInstitutionalEmail(String email) {
        if (email == null || !email.toLowerCase().endsWith("@icesi.edu.co")) {
            throw new BusinessException("Debes usar una cuenta institucional @icesi.edu.co.");
        }
    }
}
