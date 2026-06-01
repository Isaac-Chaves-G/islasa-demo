package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.repository.UsuarioRepository;
import com.icesi.fitnessapp.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Role role;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        role = Role.builder()
                .idRole(1L)
                .name("USUARIO")
                .permissions(new HashSet<>())
                .usuarios(new HashSet<>())
                .build();

        usuario = Usuario.builder()
                .idUsuario(1L)
                .nombre("Carlos")
                .apellido("Pérez")
                .email("carlos@icesi.edu.co")
                .passwordHash("hashed123")
                .fechaRegistro(LocalDate.now())
                .role(role)
                .rutinas(new ArrayList<>())
                .build();
    }

    // ── CREATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createUsuario: debe crear usuario con rol")
    void createUsuario_success() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(usuarioRepository.save(any())).thenReturn(usuario);

        Usuario result = usuarioService.createUsuario(usuario, 1L);

        assertThat(result.getNombre()).isEqualTo("Carlos");
        assertThat(result.getRole()).isEqualTo(role);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    @DisplayName("createUsuario: debe lanzar BusinessException si roleId es null")
    void createUsuario_nullRoleId_throwsException() {
        assertThatThrownBy(() -> usuarioService.createUsuario(usuario, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("rol");
    }

    @Test
    @DisplayName("createUsuario: debe lanzar BusinessException si email ya existe")
    void createUsuario_duplicateEmail_throwsException() {
        when(usuarioRepository.existsByEmail("carlos@icesi.edu.co")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.createUsuario(usuario, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("carlos@icesi.edu.co");
    }

    @Test
    @DisplayName("createUsuario: debe lanzar ResourceNotFoundException si rol no existe")
    void createUsuario_roleNotFound_throwsException() {
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.createUsuario(usuario, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── READ ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById: debe retornar usuario existente")
    void findById_found() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        Usuario result = usuarioService.findById(1L);

        assertThat(result.getEmail()).isEqualTo("carlos@icesi.edu.co");
    }

    @Test
    @DisplayName("findById: debe lanzar ResourceNotFoundException si no existe")
    void findById_notFound() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findAll: debe retornar lista de usuarios")
    void findAll_returnsList() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));

        List<Usuario> result = usuarioService.findAll();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findByRole: debe retornar usuarios filtrados por rol")
    void findByRole_returnsList() {
        when(usuarioRepository.findByRole_Name("USUARIO")).thenReturn(List.of(usuario));

        List<Usuario> result = usuarioService.findByRole("USUARIO");

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getRole().getName()).isEqualTo("USUARIO");
    }

    // ── UPDATE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateUsuario: debe actualizar campos básicos")
    void updateUsuario_success() {
        Usuario updated = Usuario.builder()
                .nombre("Carlos Updated")
                .apellido("Pérez")
                .email("carlos@icesi.edu.co")
                .passwordHash("")
                .build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.updateUsuario(1L, updated);

        assertThat(result.getNombre()).isEqualTo("Carlos Updated");
    }

    @Test
    @DisplayName("changeRole: debe asignar nuevo rol al usuario")
    void changeRole_success() {
        Role newRole = Role.builder().idRole(2L).name("ENTRENADOR").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.changeRole(1L, 2L);

        assertThat(result.getRole().getName()).isEqualTo("ENTRENADOR");
    }

    @Test
    @DisplayName("removeRole: debe asignar rol SIN_ROL al usuario")
    void removeRole_success() {
        Role sinRol = Role.builder().idRole(3L).name("SIN_ROL").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(roleRepository.findByName("SIN_ROL")).thenReturn(Optional.of(sinRol));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.removeRole(1L);

        assertThat(result.getRole().getName()).isEqualTo("SIN_ROL");
    }

    @Test
    @DisplayName("removeRole: debe crear rol SIN_ROL si no existe")
    void removeRole_createsRoleIfMissing() {
        Role sinRol = Role.builder().idRole(3L).name("SIN_ROL").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(roleRepository.findByName("SIN_ROL")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(sinRol);
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario result = usuarioService.removeRole(1L);

        assertThat(result.getRole().getName()).isEqualTo("SIN_ROL");
        verify(roleRepository).save(any(Role.class));
    }

    // ── DELETE ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteUsuario: debe eliminar usuario existente")
    void deleteUsuario_success() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        usuarioService.deleteUsuario(1L);

        verify(usuarioRepository).delete(usuario);
    }

    @Test
    @DisplayName("deleteUsuario: debe lanzar ResourceNotFoundException si no existe")
    void deleteUsuario_notFound_throwsException() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.deleteUsuario(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
