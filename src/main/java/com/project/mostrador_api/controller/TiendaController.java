package com.project.mostrador_api.controller;

import com.project.mostrador_api.dto.tiendaDTO.TiendaPerfilRequestDTO;
import com.project.mostrador_api.dto.tiendaDTO.TiendaResponseDTO;
import com.project.mostrador_api.service.TiendaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/dashboard/tienda")
@RequiredArgsConstructor
public class TiendaController {

    private final TiendaService tiendaService;

    @GetMapping
    public ResponseEntity<TiendaResponseDTO> obtenerMiTienda()
    {
        return ResponseEntity.ok(tiendaService.obtenerMiTienda());
    }

    @PutMapping
    public ResponseEntity<TiendaResponseDTO> actualizarPerfil(@Valid @RequestBody TiendaPerfilRequestDTO dto)
    {
        return ResponseEntity.ok(tiendaService.actualizarPerfil(dto));
    }

    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TiendaResponseDTO> actualizarLogo(@RequestParam("file") MultipartFile file)
    {
        return ResponseEntity.ok(tiendaService.actualizarLogo(file));
    }
}
