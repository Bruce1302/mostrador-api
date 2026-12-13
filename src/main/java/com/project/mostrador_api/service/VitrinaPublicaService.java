package com.project.mostrador_api.service;

import com.project.mostrador_api.dto.categoriaDTO.CategoriaResponseDTO;
import com.project.mostrador_api.dto.productoDTO.ProductoResponseDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaPublicaResponseDTO;
import com.project.mostrador_api.entity.Producto;
import com.project.mostrador_api.entity.ProductoImagen;
import com.project.mostrador_api.entity.Tienda;
import com.project.mostrador_api.enums.EstadoTienda;
import com.project.mostrador_api.exception.BusinessException;
import com.project.mostrador_api.exception.RecursoNoEncontradoException;
import com.project.mostrador_api.mapper.CategoriaMapper;
import com.project.mostrador_api.mapper.ProductoMapper;
import com.project.mostrador_api.mapper.TiendaMapper;
import com.project.mostrador_api.repository.CategoriaRepository;
import com.project.mostrador_api.repository.ProductoImagenRepository;
import com.project.mostrador_api.repository.ProductoRepository;
import com.project.mostrador_api.repository.TiendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VitrinaPublicaService {

    private final TiendaRepository tiendaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository productoImagenRepository;
    private final TiendaMapper tiendaMapper;
    private final CategoriaMapper categoriaMapper;
    private final ProductoMapper productoMapper;

    @Transactional(readOnly = true)
    public TiendaPublicaResponseDTO obtenerTiendaPorSlug(String slug)
    {
        Tienda tienda = buscarTiendaVisible(slug);
        return tiendaMapper.toPublicDto(tienda);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarCategorias(String slug)
    {
        Tienda tienda = buscarTiendaActiva(slug);
        return categoriaMapper.toDtoList(
                categoriaRepository.findByTiendaIdAndActivoTrueOrderByNombreAsc(tienda.getId())
        );
    }

    @Transactional(readOnly = true)
    public Page<ProductoResponseDTO> listarProductos( String slug, UUID categoriaId, String buscar, boolean soloDisponibles, Pageable pageable)
    {
        Tienda tienda = buscarTiendaActiva(slug);
        String filtroBuscar = (buscar != null && !buscar.isBlank()) ? buscar.trim() : "";

        Page<Producto> pagina = productoRepository.listarParaVitrinaPublica(tienda.getId(), categoriaId, filtroBuscar, soloDisponibles, pageable);

        List<UUID> productoIds = pagina.getContent().stream()
                .map(Producto::getId)
                .toList();

        Map<UUID, List<String>> imagenesPorProducto = productoIds.isEmpty()
                ? Collections.emptyMap()
                : productoImagenRepository.findByProductoIdInOrderByProductoIdAscOrdenAsc(productoIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                img -> img.getProducto().getId(),
                                Collectors.mapping(ProductoImagen::getUrl, Collectors.toList())
                        ));

        return pagina.map(producto -> {
            ProductoResponseDTO dto = productoMapper.toDto(producto);
            dto.setImagenes(imagenesPorProducto.getOrDefault(producto.getId(), List.of()));
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerDetalleProducto(String slug, UUID productoId)
    {
        Tienda tienda = buscarTiendaActiva(slug);

        Producto producto = productoRepository.findByIdAndTiendaIdAndActivoTrue(productoId, tienda.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado en esta tienda"));

        List<String> urls = productoImagenRepository.findByProductoIdOrderByOrdenAsc(producto.getId())
                .stream()
                .map(ProductoImagen::getUrl)
                .toList();

        ProductoResponseDTO dto = productoMapper.toDto(producto);
        dto.setImagenes(urls);
        return dto;
    }

    private Tienda buscarTiendaVisible(String slug)
    {
        Tienda tienda = tiendaRepository.findBySlugIgnoreCaseAndActivoTrue(slug.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tienda no encontrada"));

        if (tienda.getEstado() == EstadoTienda.SUSPENDIDA)
            throw new RecursoNoEncontradoException("Tienda no disponible");

        return tienda;
    }

    private Tienda buscarTiendaActiva(String slug)
    {
        Tienda tienda = buscarTiendaVisible(slug);

        if (tienda.getEstado() == EstadoTienda.PAUSADA)
            throw new BusinessException("Esta tienda se encuentra temporalmente pausada");

        return tienda;
    }
}
