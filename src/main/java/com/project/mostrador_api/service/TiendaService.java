package com.project.mostrador_api.service;

import com.project.mostrador_api.dto.tiendaDTO.TiendaPerfilRequestDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaResponseDTO;
import com.project.mostrador_api.entity.Tienda;
import com.project.mostrador_api.enums.EstadoTienda;
import com.project.mostrador_api.exception.BusinessException;
import com.project.mostrador_api.exception.RecursoNoEncontradoException;
import com.project.mostrador_api.mapper.TiendaMapper;
import com.project.mostrador_api.repository.TiendaRepository;
import com.project.mostrador_api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TiendaService {

    private static final Set<String> SLUGS_RESERVADOS = Set.of(
            "dashboard", "login", "admin", "api", "public",
            "auth", "health", "swagger-ui", "v3", "error"
    );

    private final TiendaRepository tiendaRepository;
    private final TiendaMapper tiendaMapper;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public TiendaResponseDTO obtenerMiTienda()
    {
        Tienda tienda = buscarTiendaActual();
        return tiendaMapper.toDto(tienda);
    }

    @Transactional
    public TiendaResponseDTO actualizarPerfil(TiendaPerfilRequestDTO dto)
    {
        Tienda tienda = buscarTiendaActual();

        String slugNormalizado = dto.getSlug().trim().toLowerCase();
        validarSlug(slugNormalizado, tienda.getId());

        tienda.setNombre(dto.getNombre().trim());
        tienda.setSlug(slugNormalizado);
        tienda.setWhatsapp(dto.getWhatsapp().trim());
        tienda.setHorario(dto.getHorario() != null ? dto.getHorario().trim() : null);
        tienda.setDireccion(dto.getDireccion() != null ? dto.getDireccion().trim() : null);

        if (dto.getColorPrimario() != null && !dto.getColorPrimario().isBlank())
            tienda.setColorPrimario(dto.getColorPrimario().trim());

        if (dto.getColorSecundario() != null && !dto.getColorSecundario().isBlank())
            tienda.setColorSecundario(dto.getColorSecundario().trim());

        // El dueño solo puede alternar entre ACTIVA y PAUSADA (SUSPENDIDA es exclusivo del admin)
        if (dto.getEstado() != null)
        {
            if (tienda.getEstado() == EstadoTienda.SUSPENDIDA)
                throw new BusinessException("La tienda está suspendida y no puede cambiar de estado");

            if (dto.getEstado() == EstadoTienda.SUSPENDIDA)
                throw new BusinessException("No tienes permisos para suspender la tienda");

            tienda.setEstado(dto.getEstado());
        }

        Tienda actualizada = tiendaRepository.save(tienda);
        return tiendaMapper.toDto(actualizada);
    }

    @Transactional
    public TiendaResponseDTO actualizarLogo(MultipartFile archivo)
    {
        Tienda tienda = buscarTiendaActual();
        String logoAnterior = tienda.getLogoUrl();

        String carpeta = "tiendas/" + tienda.getId() + "/logo";
        String nuevaUrl = storageService.subirImagen(archivo, carpeta);

        tienda.setLogoUrl(nuevaUrl);
        Tienda actualizada = tiendaRepository.save(tienda);

        // Si ya tenía un logo previo en R2, lo eliminamos para no acumular basura
        if (logoAnterior != null && !logoAnterior.isBlank())
            storageService.eliminarImagen(logoAnterior);

        return tiendaMapper.toDto(actualizada);
    }

    private Tienda buscarTiendaActual()
    {
        UUID tiendaId = TenantContext.getCurrentTenant();

        if (tiendaId == null)
            throw new BusinessException("No se pudo identificar la tienda en la sesión actual");

        return tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tienda no encontrada"));
    }

    private void validarSlug(String slug, UUID tiendaId)
    {
        if (SLUGS_RESERVADOS.contains(slug))
            throw new BusinessException("El enlace '" + slug + "' está reservado por el sistema");

        if (tiendaRepository.existsBySlugIgnoreCaseAndIdNot(slug, tiendaId))
            throw new BusinessException("Ese enlace ya está en uso por otra tienda");

    }
}
