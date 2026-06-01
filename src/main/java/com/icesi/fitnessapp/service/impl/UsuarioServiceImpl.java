package com.icesi.fitnessapp.service.impl;

import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.entity.Usuario;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.repository.UsuarioRepository;
import com.icesi.fitnessapp.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;

    @Override
    public Usuario createUsuario(Usuario usuario, Long roleId) {
        if (roleId == null) {
            throw new BusinessException("El usuario debe tener un rol asignado.");
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + usuario.getEmail());
        }
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + roleId));

        usuario.setRole(role);
        if (usuario.getFechaRegistro() == null) {
            usuario.setFechaRegistro(LocalDate.now());
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario findById(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario findByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findByRole(String roleName) {
        return usuarioRepository.findByRole_Name(roleName);
    }

    @Override
    public Usuario updateUsuario(Long id, Usuario updated) {
        Usuario existing = findById(id);
        if (!existing.getEmail().equals(updated.getEmail())
                && usuarioRepository.existsByEmail(updated.getEmail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + updated.getEmail());
        }
        existing.setNombre(updated.getNombre());
        existing.setApellido(updated.getApellido());
        existing.setEmail(updated.getEmail());
        if (updated.getPasswordHash() != null && !updated.getPasswordHash().isBlank()) {
            existing.setPasswordHash(updated.getPasswordHash());
        }
        return usuarioRepository.save(existing);
    }

    @Override
    public Usuario changeRole(Long userId, Long newRoleId) {
        Usuario usuario = findById(userId);
        Role newRole = roleRepository.findById(newRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + newRoleId));
        usuario.setRole(newRole);
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario removeRole(Long userId) {
        Usuario usuario = findById(userId);
        Role sinRol = roleRepository.findByName("SIN_ROL")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("SIN_ROL")
                                .description("Rol sin permisos asignados")
                                .build()));
        usuario.setRole(sinRol);
        return usuarioRepository.save(usuario);
    }

    @Override
    public void deleteUsuario(Long id) {
        Usuario usuario = findById(id);
        usuarioRepository.delete(usuario);
    }
}
