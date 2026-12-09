package com.project.mostrador_api.mapper;

import com.project.mostrador_api.dto.productoDTO.ProductoRequestDTO;
import com.project.mostrador_api.dto.productoDTO.ProductoResponseDTO;
import com.project.mostrador_api.entity.Producto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductoMapper {

    //response
    @Mapping(target = "tiendaId", source = "tienda.id")
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    @Mapping(target = "imagenes", ignore = true)
    ProductoResponseDTO toDto(Producto producto);

    // request -> entity (id, tienda y categoria se asignan/validan en el Service)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tienda", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    Producto toEntity(ProductoRequestDTO dto);

    List<ProductoResponseDTO> toDtoList(List<Producto> productos);
}
