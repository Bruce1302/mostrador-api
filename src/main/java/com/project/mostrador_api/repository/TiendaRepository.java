package com.project.mostrador_api.repository;

import com.project.mostrador_api.entity.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TiendaRepository extends JpaRepository<Tienda, UUID> {

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, UUID id);

    Optional<Tienda> findBySlugIgnoreCaseAndActivoTrue(String slug);
}
