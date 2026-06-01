package com.icesi.fitnessapp.api.mapper;

import com.icesi.fitnessapp.api.dto.RoleRequestDTO;
import com.icesi.fitnessapp.api.dto.RoleResponseDTO;
import com.icesi.fitnessapp.entity.Role;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "idRole", ignore = true)
    @Mapping(target = "permissions", ignore = true)
    @Mapping(target = "usuarios", ignore = true)
    Role dtoToEntity(RoleRequestDTO dto);

    @Mapping(target = "permissions", expression = "java(mapPermissions(role))")
    RoleResponseDTO entityToDto(Role role);

    default Set<String> mapPermissions(Role role) {
        if (role.getPermissions() == null) return Set.of();
        return role.getPermissions().stream()
                .map(p -> p.getName())
                .collect(Collectors.toSet());
    }
}
