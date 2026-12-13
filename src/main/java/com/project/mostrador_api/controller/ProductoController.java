package com.project.mostrador_api.controller;

import com.project.mostrador_api.dto.productoDTO.ProductoRequestDTO;
import com.project.mostrador_api.dto.productoDTO.ProductoResponseDTO;
import com.project.mostrador_api.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/dashboard/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<Page<ProductoResponseDTO>> listar(
            @RequestParam(required = false) UUID categoriaId,
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    )
    {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(productoService.listar(categoriaId, buscar, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable UUID id)
    {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductoResponseDTO> crear(@RequestPart("producto") @Valid ProductoRequestDTO dto, @RequestPart("files") List<MultipartFile> files)
    {
        ProductoResponseDTO creado = productoService.crear(dto, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductoResponseDTO> actualizar(@PathVariable UUID id, @RequestPart("producto") @Valid ProductoRequestDTO dto, @RequestPart(value = "files", required = false) List<MultipartFile> files)
    {
        return ResponseEntity.ok(productoService.actualizar(id, dto, files));
    }

    @PatchMapping("/{id}/disponible")
    public ResponseEntity<ProductoResponseDTO> cambiarDisponibilidad(@PathVariable UUID id, @RequestParam(required = false) Boolean disponible)
    {
        return ResponseEntity.ok(productoService.cambiarDisponibilidad(id, disponible));
    }

    @PatchMapping("/{id}/destacado")
    public ResponseEntity<ProductoResponseDTO> cambiarDestacado(@PathVariable UUID id, @RequestParam(required = false) Boolean destacado)
    {
        return ResponseEntity.ok(productoService.cambiarDestacado(id, destacado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id)
    {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

