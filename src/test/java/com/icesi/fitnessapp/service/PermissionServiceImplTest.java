package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.PermissionRepository;
import com.icesi.fitnessapp.service.impl.PermissionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private Permission permission;

    @BeforeEach
    void setUp() {
        permission = Permission.builder()
                .idPermission(1L)
                .name("READ_USERS")
                .description("Puede leer usuarios")
                .roles(new HashSet<>())
                .build();
    }

    // ── CREATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createPermission: debe guardar y retornar el permiso")
    void createPermission_success() {
        when(permissionRepository.existsByName("READ_USERS")).thenReturn(false);
        when(permissionRepository.save(any(Permission.class))).thenReturn(permission);

        Permission result = permissionService.createPermission(permission);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("READ_USERS");
        verify(permissionRepository).save(permission);
    }

    @Test
    @DisplayName("createPermission: debe lanzar BusinessException si el nombre ya existe")
    void createPermission_duplicateName_throwsBusinessException() {
        when(permissionRepository.existsByName("READ_USERS")).thenReturn(true);

        assertThatThrownBy(() -> permissionService.createPermission(permission))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("READ_USERS");

        verify(permissionRepository, never()).save(any());
    }

    // ── READ ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById: debe retornar permiso cuando existe")
    void findById_found() {
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));

        Permission result = permissionService.findById(1L);

        assertThat(result.getIdPermission()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findById: debe lanzar ResourceNotFoundException cuando no existe")
    void findById_notFound_throwsException() {
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> permissionService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findAll: debe retornar lista de permisos")
    void findAll_returnsList() {
        when(permissionRepository.findAll()).thenReturn(List.of(permission));

        List<Permission> result = permissionService.findAll();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findByName: debe retornar permiso cuando existe")
    void findByName_found() {
        when(permissionRepository.findByName("READ_USERS")).thenReturn(Optional.of(permission));

        Permission result = permissionService.findByName("READ_USERS");

        assertThat(result.getName()).isEqualTo("READ_USERS");
    }

    // ── UPDATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updatePermission: debe actualizar campos correctamente")
    void updatePermission_success() {
        Permission updated = Permission.builder()
                .name("READ_USERS_V2")
                .description("Nueva descripción")
                .build();

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));
        when(permissionRepository.existsByName("READ_USERS_V2")).thenReturn(false);
        when(permissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Permission result = permissionService.updatePermission(1L, updated);

        assertThat(result.getName()).isEqualTo("READ_USERS_V2");
        assertThat(result.getDescription()).isEqualTo("Nueva descripción");
    }

    @Test
    @DisplayName("updatePermission: debe lanzar BusinessException si nuevo nombre ya existe en otro permiso")
    void updatePermission_duplicateName_throwsException() {
        Permission updated = Permission.builder().name("OTHER_PERMISSION").description("d").build();

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));
        when(permissionRepository.existsByName("OTHER_PERMISSION")).thenReturn(true);

        assertThatThrownBy(() -> permissionService.updatePermission(1L, updated))
                .isInstanceOf(BusinessException.class);
    }

    // ── DELETE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deletePermission: debe eliminar cuando no tiene roles asociados")
    void deletePermission_success() {
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));

        permissionService.deletePermission(1L);

        verify(permissionRepository).delete(permission);
    }

    @Test
    @DisplayName("deletePermission: debe lanzar BusinessException si está asignado a roles")
    void deletePermission_withRoles_throwsException() {
        com.icesi.fitnessapp.entity.Role role = com.icesi.fitnessapp.entity.Role.builder()
                .idRole(1L).name("ADMIN").build();
        permission.getRoles().add(role);

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));

        assertThatThrownBy(() -> permissionService.deletePermission(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("rol");

        verify(permissionRepository, never()).delete(any());
    }
}
