package com.icesi.fitnessapp.api.controller;

import com.icesi.fitnessapp.api.dto.RoleRequestDTO;
import com.icesi.fitnessapp.api.dto.RoleResponseDTO;
import com.icesi.fitnessapp.api.mapper.RoleMapper;
import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.repository.PermissionRepository;
import com.icesi.fitnessapp.service.RoleService;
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
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles REST", description = "CRUD de roles")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente o inválido",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token requerido o inválido\"}"))),
    @ApiResponse(responseCode = "403", description = "Sin permisos suficientes",
        content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Acceso denegado\"}")))
})
public class RoleRestController {

    private final RoleService roleService;
    private final RoleMapper roleMapper;
    private final PermissionRepository permissionRepository;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener rol por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol encontrado"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Rol no encontrado\"}")))
    })
    public ResponseEntity<RoleResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(roleMapper.entityToDto(roleService.findById(id)));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los roles")
    @ApiResponse(responseCode = "200", description = "Lista de roles")
    public ResponseEntity<List<RoleResponseDTO>> getAll() {
        return ResponseEntity.ok(roleService.findAll().stream()
                .map(roleMapper::entityToDto).toList());
    }

    @PostMapping
    @Operation(summary = "Crear rol")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Rol creado exitosamente"),
        @ApiResponse(responseCode = "409", description = "El nombre del rol ya existe",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"El rol ya existe\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<RoleResponseDTO> create(@Valid @RequestBody RoleRequestDTO dto) {
        Role role = roleMapper.dtoToEntity(dto);
        role.setPermissions(resolvePermissions(dto.getPermissionIds()));
        Role saved = roleService.createRole(role);
        return ResponseEntity.status(HttpStatus.CREATED).body(roleMapper.entityToDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar rol")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Rol no encontrado\"}"))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":400,\"error\":\"Bad Request\",\"fieldErrors\":{}}")))
    })
    public ResponseEntity<RoleResponseDTO> update(@PathVariable Long id,
                                                   @Valid @RequestBody RoleRequestDTO dto) {
        Role role = roleMapper.dtoToEntity(dto);
        role.setPermissions(resolvePermissions(dto.getPermissionIds()));
        Role updated = roleService.updateRole(id, role);
        return ResponseEntity.ok(roleMapper.entityToDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar rol por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Rol eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado",
            content = @Content(mediaType = "application/json",
                schema = @Schema(example = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Rol no encontrado\"}")))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

    private Set<Permission> resolvePermissions(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Set.of();
        return ids.stream()
                .map(permissionRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toSet());
    }
}