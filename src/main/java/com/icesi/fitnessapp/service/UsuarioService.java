package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Usuario;

import java.util.List;

public interface UsuarioService {
    Usuario createUsuario(Usuario usuario, Long roleId);
    Usuario findById(Long id);
    Usuario findByEmail(String email);
    List<Usuario> findAll();
    List<Usuario> findByRole(String roleName);
    Usuario updateUsuario(Long id, Usuario usuario);
    Usuario changeRole(Long userId, Long newRoleId);
    Usuario removeRole(Long userId);
    void deleteUsuario(Long id);
}
