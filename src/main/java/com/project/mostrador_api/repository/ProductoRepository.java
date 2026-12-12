package com.project.mostrador_api.repository;

import com.project.mostrador_api.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    boolean existsByCategoriaId(UUID categoriaId);
}
