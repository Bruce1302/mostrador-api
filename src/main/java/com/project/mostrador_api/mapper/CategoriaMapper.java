package com.project.mostrador_api.mapper;

import com.project.mostrador_api.dto.categoriaDTO.CategoriaRequestDTO;
import com.project.mostrador_api.dto.categoriaDTO.CategoriaResponseDTO;
import com.project.mostrador_api.entity.Categoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "tiendaId", source = "tienda.id")
    CategoriaResponseDTO toDto(Categoria categoria);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tienda", ignore = true)
    Categoria toEntity(CategoriaRequestDTO dto);

    List<CategoriaResponseDTO> toDtoList(List<Categoria> categorias);
}
