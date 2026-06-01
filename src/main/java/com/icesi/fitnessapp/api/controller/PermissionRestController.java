package com.icesi.fitnessapp.api.controller;

import com.icesi.fitnessapp.api.dto.PermissionRequestDTO;
import com.icesi.fitnessapp.api.dto.PermissionResponseDTO;
import com.icesi.fitnessapp.api.mapper.PermissionMapper;
import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.service.PermissionService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
@Tag(name = "Permisos REST", description = "CRUD de permisos")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente o inválido",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token requerido o inválido\"}"))),
    @ApiResponse(responseCode = "403", description = "Sin permisos suficientes",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Acceso denegado\"}")))
})
public class PermissionRestController {

    private final PermissionService permissionService;
    private final PermissionMapper permissionMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener permiso por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Permiso encontrado"),
        @ApiResponse(responseCode = "404", description = "Permiso no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Permiso no encontrado\"}")))
    })
    public ResponseEntity<PermissionResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(permissionMapper.entityToDto(permissionService.findById(id)));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los permisos")
    @ApiResponse(responseCode = "200", description = "Lista de permisos")
    public ResponseEntity<List<PermissionResponseDTO>> getAll() {
        return ResponseEntity.ok(permissionService.findAll().stream()
                .map(permissionMapper::entityToDto).toList());
    }

    @PostMapping
    @Operation(summary = "Crear permiso")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Permiso creado exitosamente"),
        @ApiResponse(responseCode = "409", description = "El permiso ya existe",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"El permiso ya existe\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<PermissionResponseDTO> create(@Valid @RequestBody PermissionRequestDTO dto) {
        Permission saved = permissionService.createPermission(permissionMapper.dtoToEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(permissionMapper.entityToDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar permiso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Permiso actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Permiso no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Permiso no encontrado\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<PermissionResponseDTO> update(@PathVariable Long id,
                                                         @Valid @RequestBody PermissionRequestDTO dto) {
        Permission updated = permissionService.updatePermission(id, permissionMapper.dtoToEntity(dto));
        return ResponseEntity.ok(permissionMapper.entityToDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar permiso por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Permiso eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Permiso no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Permiso no encontrado\"}")))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}