package com.icesi.fitnessapp.api.mapper;

import com.icesi.fitnessapp.api.dto.PermissionRequestDTO;
import com.icesi.fitnessapp.api.dto.PermissionResponseDTO;
import com.icesi.fitnessapp.entity.Permission;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    @Mapping(target = "idPermission", ignore = true)
    @Mapping(target = "roles", ignore = true)
    Permission dtoToEntity(PermissionRequestDTO dto);

    PermissionResponseDTO entityToDto(Permission permission);
}
