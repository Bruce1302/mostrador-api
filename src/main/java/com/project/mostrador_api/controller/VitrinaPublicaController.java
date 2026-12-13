package com.project.mostrador_api.controller;

import com.project.mostrador_api.dto.categoriaDTO.CategoriaResponseDTO;
import com.project.mostrador_api.dto.productoDTO.ProductoResponseDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaPublicaResponseDTO;
import com.project.mostrador_api.service.VitrinaPublicaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/public/tiendas/{slug}")
@RequiredArgsConstructor
public class VitrinaPublicaController {

    private final VitrinaPublicaService vitrinaPublicaService;

    @GetMapping
    public ResponseEntity<TiendaPublicaResponseDTO> obtenerTienda(@PathVariable String slug)
    {
        return ResponseEntity.ok(vitrinaPublicaService.obtenerTiendaPorSlug(slug));
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> listarCategorias(@PathVariable String slug)
    {
        return ResponseEntity.ok(vitrinaPublicaService.listarCategorias(slug));
    }

    @GetMapping("/productos")
    public ResponseEntity<Page<ProductoResponseDTO>> listarProductos(
            @PathVariable String slug,
            @RequestParam(required = false) UUID categoriaId,
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "false") boolean soloDisponibles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    )
    {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
                vitrinaPublicaService.listarProductos(slug, categoriaId, buscar, soloDisponibles, pageable)
        );
    }

    @GetMapping("/productos/{productoId}")
    public ResponseEntity<ProductoResponseDTO> obtenerDetalleProducto(@PathVariable String slug, @PathVariable UUID productoId)
    {
        return ResponseEntity.ok(vitrinaPublicaService.obtenerDetalleProducto(slug, productoId));
    }
}
