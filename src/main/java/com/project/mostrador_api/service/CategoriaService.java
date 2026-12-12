package com.project.mostrador_api.service;

import com.project.mostrador_api.dto.categoriaDTO.CategoriaRequestDTO;
import com.project.mostrador_api.dto.categoriaDTO.CategoriaResponseDTO;
import com.project.mostrador_api.entity.Categoria;
import com.project.mostrador_api.exception.BusinessException;
import com.project.mostrador_api.exception.RecursoNoEncontradoException;
import com.project.mostrador_api.mapper.CategoriaMapper;
import com.project.mostrador_api.repository.CategoriaRepository;
import com.project.mostrador_api.repository.ProductoRepository;
import com.project.mostrador_api.repository.TiendaRepository;
import com.project.mostrador_api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final TiendaRepository tiendaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaMapper categoriaMapper;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listar()
    {
        List<Categoria> categorias = categoriaRepository.findAllByOrderByNombreAsc();
        return categoriaMapper.toDtoList(categorias);
    }

    @Transactional
    public CategoriaResponseDTO crear(CategoriaRequestDTO dto)
    {
        UUID tiendaId = obtenerTiendaIdActual();
        String nombreNormalizado = dto.getNombre().trim();

        if (categoriaRepository.existsByNombreIgnoreCase(nombreNormalizado))
            throw new BusinessException("Ya existe una categoría con ese nombre en tu tienda");

        Categoria categoria = categoriaMapper.toEntity(dto);
        categoria.setNombre(nombreNormalizado);
        categoria.setTienda(tiendaRepository.getReferenceById(tiendaId));

        Categoria guardada = categoriaRepository.save(categoria);
        return categoriaMapper.toDto(guardada);
    }

    @Transactional
    public CategoriaResponseDTO actualizar(UUID id, CategoriaRequestDTO dto)
    {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));

        String nombreNormalizado = dto.getNombre().trim();

        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, id))
            throw new BusinessException("Ya existe otra categoría con ese nombre en tu tienda");

        categoria.setNombre(nombreNormalizado);
        Categoria actualizada = categoriaRepository.save(categoria);
        return categoriaMapper.toDto(actualizada);
    }

    @Transactional
    public void eliminar(UUID id)
    {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));

        if (productoRepository.existsByCategoriaId(id))
            throw new BusinessException("No se puede eliminar la categoría porque tiene productos asociados");

        categoriaRepository.delete(categoria);
    }

    private UUID obtenerTiendaIdActual()
    {
        UUID tiendaId = TenantContext.getCurrentTenant();

        if (tiendaId == null)
            throw new BusinessException("No se pudo identificar la tienda en la sesión actual");

        return tiendaId;
    }
}
