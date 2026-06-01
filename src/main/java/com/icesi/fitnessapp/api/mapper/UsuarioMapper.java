package com.icesi.fitnessapp.api.mapper;

import com.icesi.fitnessapp.api.dto.UsuarioRequestDTO;
import com.icesi.fitnessapp.api.dto.UsuarioResponseDTO;
import com.icesi.fitnessapp.entity.Usuario;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "idUsuario", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "fechaRegistro", ignore = true)
    @Mapping(target = "rutinas", ignore = true)
    @Mapping(target = "registrosProgreso", ignore = true)
    @Mapping(target = "notificaciones", ignore = true)
    @Mapping(target = "reportes", ignore = true)
    @Mapping(target = "recomendaciones", ignore = true)
    @Mapping(target = "asignaciones", ignore = true)
    @Mapping(target = "rolLegacy", ignore = true)
    Usuario dtoToEntity(UsuarioRequestDTO dto);

    @Mapping(target = "roleName", source = "role.name")
    UsuarioResponseDTO entityToDto(Usuario usuario);
}
