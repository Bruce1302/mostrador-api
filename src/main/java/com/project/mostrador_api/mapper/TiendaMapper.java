package com.project.mostrador_api.mapper;

import com.project.mostrador_api.dto.tiendaDTO.TiendaPublicaResponseDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaRequestDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaResponseDTO;
import com.project.mostrador_api.entity.Tienda;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TiendaMapper {

    TiendaResponseDTO toDto(Tienda tienda);

    @Mapping(target = "id", ignore = true)
    Tienda toEntity(TiendaRequestDTO dto);

    List<TiendaResponseDTO> toDtoList(List<Tienda> tiendas);

    TiendaPublicaResponseDTO toPublicDto(Tienda tienda);
}
