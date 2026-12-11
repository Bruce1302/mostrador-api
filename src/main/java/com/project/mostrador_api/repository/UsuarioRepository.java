package com.project.mostrador_api.repository;

import com.project.mostrador_api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    @Query("""
        SELECT u FROM Usuario u
        JOIN FETCH u.tienda t
        WHERE UPPER(t.codigoTienda) = UPPER(:codigoTienda)
          AND LOWER(u.username) = LOWER(:username)
          AND u.activo = true
          AND t.activo = true
    """)
    Optional<Usuario> findActivoByCodigoTiendaAndUsername(@Param("codigoTienda") String codigoTienda, @Param("username") String username);

    boolean existsByTiendaIdAndUsernameIgnoreCase(UUID tiendaId, String username);
}
