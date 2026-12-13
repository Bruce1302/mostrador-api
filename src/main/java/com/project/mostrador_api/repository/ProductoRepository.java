package com.project.mostrador_api.repository;

import com.project.mostrador_api.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    boolean existsByCategoriaId(UUID categoriaId);

    @EntityGraph(attributePaths = {"categoria"})
    @Query("""
            SELECT p FROM Producto p
            WHERE p.activo = true
              AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
              AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :buscar, '%'))
            ORDER BY p.destacado DESC, p.fechaCreacion DESC
            """)
    Page<Producto> listarParaDashboard(@Param("categoriaId") UUID categoriaId, @Param("buscar") String buscar, Pageable pageable);

    @EntityGraph(attributePaths = {"categoria"})
    @Query("""
            SELECT p FROM Producto p
            WHERE p.tienda.id = :tiendaId
              AND p.activo = true
              AND (:soloDisponibles = false OR p.disponible = true)
              AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
              AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :buscar, '%'))
            ORDER BY p.destacado DESC, p.fechaCreacion DESC
            """)
    Page<Producto> listarParaVitrinaPublica(@Param("tiendaId") UUID tiendaId, @Param("categoriaId") UUID categoriaId, @Param("buscar") String buscar, @Param("soloDisponibles") boolean soloDisponibles, Pageable pageable);

    @EntityGraph(attributePaths = {"categoria"})
    Optional<Producto> findByIdAndTiendaIdAndActivoTrue(UUID id, UUID tiendaId);

}
