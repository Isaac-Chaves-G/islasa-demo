package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Role;

import java.util.List;

public interface RoleService {
    Role createRole(Role role, List<Long> permissionIds);
    Role createRole(Role role);
    Role findById(Long id);
    Role findByName(String name);
    List<Role> findAll();
    Role updateRole(Long id, Role role);
    Role addPermission(Long roleId, Long permissionId);
    Role removePermission(Long roleId, Long permissionId);
    void deleteRole(Long id);
}
