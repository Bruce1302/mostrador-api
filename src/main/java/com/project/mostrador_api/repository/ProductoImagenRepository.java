package com.project.mostrador_api.repository;

import com.project.mostrador_api.entity.ProductoImagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductoImagenRepository extends JpaRepository<ProductoImagen, UUID>
{

    List<ProductoImagen> findByProductoIdOrderByOrdenAsc(UUID productoId);

    List<ProductoImagen> findByProductoIdInOrderByProductoIdAscOrdenAsc(List<UUID> productoIds);

    void deleteByProductoId(UUID productoId);
}
