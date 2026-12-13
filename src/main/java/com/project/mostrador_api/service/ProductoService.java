package com.project.mostrador_api.service;

import com.project.mostrador_api.dto.productoDTO.ProductoRequestDTO;
import com.project.mostrador_api.dto.productoDTO.ProductoResponseDTO;
import com.project.mostrador_api.entity.Categoria;
import com.project.mostrador_api.entity.Producto;
import com.project.mostrador_api.entity.ProductoImagen;
import com.project.mostrador_api.exception.BusinessException;
import com.project.mostrador_api.exception.RecursoNoEncontradoException;
import com.project.mostrador_api.mapper.ProductoMapper;
import com.project.mostrador_api.repository.CategoriaRepository;
import com.project.mostrador_api.repository.ProductoImagenRepository;
import com.project.mostrador_api.repository.ProductoRepository;
import com.project.mostrador_api.repository.TiendaRepository;
import com.project.mostrador_api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final int MAX_IMAGENES = 4;

    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository productoImagenRepository;
    private final CategoriaRepository categoriaRepository;
    private final TiendaRepository tiendaRepository;
    private final ProductoMapper productoMapper;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public Page<ProductoResponseDTO> listar(UUID categoriaId, String buscar, Pageable pageable)
    {
        String filtroBuscar = (buscar != null && !buscar.isBlank()) ? buscar.trim() : null;
        Page<Producto> pagina = productoRepository.listarParaDashboard(categoriaId, filtroBuscar, pageable);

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

        return pagina.map(producto -> construirResponse(
                producto,
                imagenesPorProducto.getOrDefault(producto.getId(), List.of())
        ));
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(UUID id)
    {
        Producto producto = buscarProductoActual(id);
        List<String> urls = productoImagenRepository.findByProductoIdOrderByOrdenAsc(id)
                .stream()
                .map(ProductoImagen::getUrl)
                .toList();
        return construirResponse(producto, urls);
    }

    @Transactional
    public ProductoResponseDTO crear(ProductoRequestDTO dto, List<MultipartFile> files)
    {
        UUID tiendaId = obtenerTiendaIdActual();
        List<MultipartFile> archivosValidos = filtrarArchivosValidos(files);

        if (archivosValidos.isEmpty() || archivosValidos.size() > MAX_IMAGENES)
            throw new BusinessException("Debes subir entre 1 y 4 imágenes por producto");


        Producto producto = productoMapper.toEntity(dto);
        producto.setNombre(dto.getNombre().trim());
        producto.setTienda(tiendaRepository.getReferenceById(tiendaId));
        producto.setCategoria(resolverCategoria(dto.getCategoriaId()));
        producto.setDisponible(dto.getDisponible() != null ? dto.getDisponible() : true);
        producto.setDestacado(dto.getDestacado() != null ? dto.getDestacado() : false);

        String carpeta = "tiendas/" + tiendaId + "/productos";
        List<String> urlsSubidas = new ArrayList<>();

        try {
            for (MultipartFile file : archivosValidos)
                urlsSubidas.add(storageService.subirImagen(file, carpeta));

            Producto guardado = productoRepository.save(producto);
            guardarImagenesOrdenadas(guardado, urlsSubidas);

            return construirResponse(guardado, urlsSubidas);

        }
        catch (Exception ex) {
            // Si falla la BD, limpiamos de R2 las imágenes que alcanzaron a subirse
            urlsSubidas.forEach(storageService::eliminarImagen);
            throw ex;
        }
    }

    @Transactional
    public ProductoResponseDTO actualizar(UUID id, ProductoRequestDTO dto, List<MultipartFile> files)
    {
        UUID tiendaId = obtenerTiendaIdActual();
        Producto producto = buscarProductoActual(id);

        List<ProductoImagen> imagenesActuales = productoImagenRepository.findByProductoIdOrderByOrdenAsc(id);
        Set<String> urlsActualesSet = imagenesActuales.stream()
                .map(ProductoImagen::getUrl)
                .collect(Collectors.toSet());

        // URLs antiguas que el dueño decidió conservar (ignoramos cualquiera que no perteneciera al producto)
        List<String> urlsConservadas = dto.getImagenes() == null
                ? List.of()
                : dto.getImagenes().stream()
                        .filter(urlsActualesSet::contains)
                        .distinct()
                        .toList();

        List<MultipartFile> archivosNuevos = filtrarArchivosValidos(files);

        int totalImagenes = urlsConservadas.size() + archivosNuevos.size();

        if (totalImagenes < 1 || totalImagenes > MAX_IMAGENES)
            throw new BusinessException("El producto debe tener entre 1 y 4 imágenes en total");

        String carpeta = "tiendas/" + tiendaId + "/productos";
        List<String> urlsRecienSubidas = new ArrayList<>();

        try {
            for (MultipartFile file : archivosNuevos)
                urlsRecienSubidas.add(storageService.subirImagen(file, carpeta));

            List<String> urlsFinales = new ArrayList<>(urlsConservadas);
            urlsFinales.addAll(urlsRecienSubidas);

            producto.setNombre(dto.getNombre().trim());
            producto.setPrecio(dto.getPrecio());
            producto.setCategoria(resolverCategoria(dto.getCategoriaId()));
            producto.setDescripcionCorta(dto.getDescripcionCorta());
            producto.setTallas(dto.getTallas());
            producto.setColores(dto.getColores());
            producto.setSabores(dto.getSabores());
            producto.setMedidas(dto.getMedidas());
            producto.setMaterial(dto.getMaterial());
            producto.setDetallesExtra(dto.getDetallesExtra());

            if (dto.getDisponible() != null)
                producto.setDisponible(dto.getDisponible());

            if (dto.getDestacado() != null)
                producto.setDestacado(dto.getDestacado());


            Producto actualizado = productoRepository.save(producto);

            // Reemplazamos filas de imagen respetando el índice único (producto_id, orden)
            productoImagenRepository.deleteByProductoId(id);
            productoImagenRepository.flush();
            guardarImagenesOrdenadas(actualizado, urlsFinales);

            // Eliminamos de R2 las fotos anteriores que ya no están en urlsConservadas
            Set<String> conservadasSet = new HashSet<>(urlsConservadas);
            imagenesActuales.stream()
                    .map(ProductoImagen::getUrl)
                    .filter(url -> !conservadasSet.contains(url))
                    .forEach(storageService::eliminarImagen);

            return construirResponse(actualizado, urlsFinales);
        }
        catch (Exception ex) {
            urlsRecienSubidas.forEach(storageService::eliminarImagen);
            throw ex;
        }
    }

    @Transactional
    public ProductoResponseDTO cambiarDisponibilidad(UUID id, Boolean disponible)
    {
        Producto producto = buscarProductoActual(id);
        boolean nuevoEstado = (disponible != null) ? disponible : !Boolean.TRUE.equals(producto.getDisponible());
        producto.setDisponible(nuevoEstado);
        Producto actualizado = productoRepository.save(producto);

        List<String> urls = productoImagenRepository.findByProductoIdOrderByOrdenAsc(id)
                .stream()
                .map(ProductoImagen::getUrl)
                .toList();

        return construirResponse(actualizado, urls);
    }

    @Transactional
    public ProductoResponseDTO cambiarDestacado(UUID id, Boolean destacado)
    {
        Producto producto = buscarProductoActual(id);

        boolean nuevoEstado = (destacado != null) ? destacado : !Boolean.TRUE.equals(producto.getDestacado());
        producto.setDestacado(nuevoEstado);
        Producto actualizado = productoRepository.save(producto);

        List<String> urls = productoImagenRepository.findByProductoIdOrderByOrdenAsc(id)
                .stream()
                .map(ProductoImagen::getUrl)
                .toList();

        return construirResponse(actualizado, urls);
    }

    @Transactional
    public void eliminar(UUID id)
    {
        Producto producto = buscarProductoActual(id);
        List<ProductoImagen> imagenes = productoImagenRepository.findByProductoIdOrderByOrdenAsc(id);

        productoImagenRepository.deleteByProductoId(id);
        productoRepository.delete(producto);

        imagenes.forEach(img -> storageService.eliminarImagen(img.getUrl()));
    }

    private Producto buscarProductoActual(UUID id)
    {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private Categoria resolverCategoria(UUID categoriaId)
    {
        if (categoriaId == null)
            return null;

        // con el tenantFilter findById solo encuentra categorías que pertenezcan a la misma tienda
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría seleccionada no existe en tu tienda"));
    }

    private void guardarImagenesOrdenadas(Producto producto, List<String> urls)
    {
        List<ProductoImagen> entidades = new ArrayList<>();

        for (int i = 0; i < urls.size(); i++)
        {
            entidades.add(ProductoImagen.builder()
                    .producto(producto)
                    .url(urls.get(i))
                    .orden(i + 1)
                    .build());
        }

        productoImagenRepository.saveAll(entidades);
    }

    private List<MultipartFile> filtrarArchivosValidos(List<MultipartFile> files)
    {
        if (files == null)
            return List.of();

        return files.stream()
                .filter(f -> f != null && !f.isEmpty())
                .toList();
    }

    private ProductoResponseDTO construirResponse(Producto producto, List<String> urls)
    {
        ProductoResponseDTO dto = productoMapper.toDto(producto);
        dto.setImagenes(urls);
        return dto;
    }

    private UUID obtenerTiendaIdActual()
    {
        UUID tiendaId = TenantContext.getCurrentTenant();

        if (tiendaId == null)
            throw new BusinessException("No se pudo identificar la tienda en la sesión actual");

        return tiendaId;
    }
}
