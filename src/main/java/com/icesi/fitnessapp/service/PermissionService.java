package com.icesi.fitnessapp.service;

import com.icesi.fitnessapp.entity.Permission;

import java.util.List;

public interface PermissionService {
    Permission createPermission(Permission permission);
    Permission findById(Long id);
    Permission findByName(String name);
    List<Permission> findAll();
    Permission updatePermission(Long id, Permission permission);
    void deletePermission(Long id);
}
