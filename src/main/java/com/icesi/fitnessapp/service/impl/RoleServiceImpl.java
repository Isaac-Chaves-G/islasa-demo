package com.icesi.fitnessapp.service.impl;

import com.icesi.fitnessapp.entity.Permission;
import com.icesi.fitnessapp.entity.Role;
import com.icesi.fitnessapp.exception.BusinessException;
import com.icesi.fitnessapp.exception.ResourceNotFoundException;
import com.icesi.fitnessapp.repository.PermissionRepository;
import com.icesi.fitnessapp.repository.RoleRepository;
import com.icesi.fitnessapp.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public Role createRole(Role role, List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            throw new BusinessException("Un rol debe tener al menos un permiso asignado.");
        }
        if (roleRepository.existsByName(role.getName())) {
            throw new BusinessException("Ya existe un rol con el nombre: " + role.getName());
        }
        Set<Permission> permissions = resolvePermissions(permissionIds);
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    @Override
    public Role createRole(Role role) {
        if (roleRepository.existsByName(role.getName())) {
            throw new BusinessException("Ya existe un rol con el nombre: " + role.getName());
        }
        return roleRepository.save(role);
    }

    @Override
    @Transactional(readOnly = true)
    public Role findById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con nombre: " + name));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Role updateRole(Long id, Role updated) {
        Role existing = findById(id);
        if (!existing.getName().equals(updated.getName())
                && roleRepository.existsByName(updated.getName())) {
            throw new BusinessException("Ya existe un rol con el nombre: " + updated.getName());
        }
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return roleRepository.save(existing);
    }

    @Override
    public Role addPermission(Long roleId, Long permissionId) {
        Role role = findById(roleId);
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + permissionId));
        role.getPermissions().add(permission);
        return roleRepository.save(role);
    }

    @Override
    public Role removePermission(Long roleId, Long permissionId) {
        Role role = findById(roleId);
        if (role.getPermissions().size() <= 1) {
            throw new BusinessException("Un rol debe tener al menos un permiso. No se puede eliminar el último.");
        }
        role.getPermissions().removeIf(p -> p.getIdPermission().equals(permissionId));
        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(Long id) {
        Role role = findById(id);
        if (role.getUsuarios() != null && !role.getUsuarios().isEmpty()) {
            throw new BusinessException("No se puede eliminar el rol porque tiene usuarios asignados.");
        }
        roleRepository.delete(role);
    }

    // ── helpers ────────────────────────────────────────────────────────────
    private Set<Permission> resolvePermissions(List<Long> ids) {
        Set<Permission> result = new HashSet<>();
        for (Long pid : ids) {
            Permission p = permissionRepository.findById(pid)
                    .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + pid));
            result.add(p);
        }
        return result;
    }
}
