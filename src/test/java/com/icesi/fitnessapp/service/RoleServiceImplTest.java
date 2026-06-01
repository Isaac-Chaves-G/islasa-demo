package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.PermissionRepository;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role role;
    private Permission permission;

    @BeforeEach
    void setUp() {
        permission = Permission.builder()
                .idPermission(1L)
                .name("READ_USERS")
                .roles(new HashSet<>())
                .build();

        role = Role.builder()
                .idRole(1L)
                .name("ENTRENADOR")
                .permissions(new HashSet<>(Set.of(permission)))
                .usuarios(new HashSet<>())
                .build();
    }

    // ── CREATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createRole: debe crear rol con permisos correctamente")
    void createRole_success() {
        when(roleRepository.existsByName("ENTRENADOR")).thenReturn(false);
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));
        when(roleRepository.save(any())).thenReturn(role);

        Role result = roleService.createRole(role, List.of(1L));

        assertThat(result.getName()).isEqualTo("ENTRENADOR");
        verify(roleRepository).save(any());
    }

    @Test
    @DisplayName("createRole: debe lanzar BusinessException si no tiene permisos")
    void createRole_noPermissions_throwsException() {
        assertThatThrownBy(() -> roleService.createRole(role, Collections.emptyList()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("permiso");
    }

    @Test
    @DisplayName("createRole: debe lanzar BusinessException si nombre ya existe")
    void createRole_duplicateName_throwsException() {
        when(roleRepository.existsByName("ENTRENADOR")).thenReturn(true);

        assertThatThrownBy(() -> roleService.createRole(role, List.of(1L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ENTRENADOR");
    }

    // ── READ ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById: debe retornar rol existente")
    void findById_found() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        Role result = roleService.findById(1L);

        assertThat(result.getIdRole()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findById: debe lanzar ResourceNotFoundException si no existe")
    void findById_notFound() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roleService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findAll: debe retornar todos los roles")
    void findAll_returnsList() {
        when(roleRepository.findAll()).thenReturn(List.of(role));

        List<Role> result = roleService.findAll();

        assertThat(result).hasSize(1);
    }

    // ── UPDATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateRole: debe actualizar nombre y descripción")
    void updateRole_success() {
        Role updated = Role.builder().name("ADMIN").description("Administrador").build();

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepository.existsByName("ADMIN")).thenReturn(false);
        when(roleRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Role result = roleService.updateRole(1L, updated);

        assertThat(result.getName()).isEqualTo("ADMIN");
    }

    // ── PERMISSIONS ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("addPermission: debe agregar permiso al rol")
    void addPermission_success() {
        Permission newPerm = Permission.builder().idPermission(2L).name("WRITE").build();
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(2L)).thenReturn(Optional.of(newPerm));
        when(roleRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Role result = roleService.addPermission(1L, 2L);

        assertThat(result.getPermissions()).contains(newPerm);
    }

    @Test
    @DisplayName("removePermission: debe lanzar BusinessException si es el último permiso")
    void removePermission_lastOne_throwsException() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role)); // tiene solo 1 permiso

        assertThatThrownBy(() -> roleService.removePermission(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("último");
    }

    // ── DELETE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteRole: debe eliminar cuando no tiene usuarios")
    void deleteRole_success() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        roleService.deleteRole(1L);

        verify(roleRepository).delete(role);
    }

    @Test
    @DisplayName("deleteRole: debe lanzar BusinessException si tiene usuarios")
    void deleteRole_withUsers_throwsException() {
        Usuario u = Usuario.builder().idUsuario(1L).nombre("Juan").build();
        role.getUsuarios().add(u);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        assertThatThrownBy(() -> roleService.deleteRole(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("usuarios");
    }
}
