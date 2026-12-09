package com.project.mostrador_api.mapper;

import com.project.mostrador_api.dto.usuarioDTO.UsuarioRequestDTO;
import com.project.mostrador_api.dto.usuarioDTO.UsuarioResponseDTO;
import com.project.mostrador_api.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "tiendaId", source = "tienda.id")
    UsuarioResponseDTO toDto(Usuario usuario);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tienda", ignore = true)
    Usuario toEntity(UsuarioRequestDTO dto);

    List<UsuarioResponseDTO> toDtoList(List<Usuario> usuarios);
}
