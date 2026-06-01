package com.icesi.fitnessapp.service.impl;

import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.PermissionRepository;
import com.icesi.fitnessapp.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public Permission createPermission(Permission permission) {
        if (permissionRepository.existsByName(permission.getName())) {
            throw new BusinessException("Ya existe un permiso con el nombre: " + permission.getName());
        }
        return permissionRepository.save(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public Permission findById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Permission findByName(String name) {
        return permissionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con nombre: " + name));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> findAll() {
        return permissionRepository.findAll();
    }

    @Override
    public Permission updatePermission(Long id, Permission updated) {
        Permission existing = findById(id);
        if (!existing.getName().equals(updated.getName())
                && permissionRepository.existsByName(updated.getName())) {
            throw new BusinessException("Ya existe un permiso con el nombre: " + updated.getName());
        }
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return permissionRepository.save(existing);
    }

    @Override
    public void deletePermission(Long id) {
        Permission permission = findById(id);
        if (permission.getRoles() != null && !permission.getRoles().isEmpty()) {
            throw new BusinessException("No se puede eliminar el permiso porque está asignado a uno o más roles.");
        }
        permissionRepository.delete(permission);
    }
}
