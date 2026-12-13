package com.project.mostrador_api.dto.tiendaDTO;

import com.project.mostrador_api.enums.EstadoTienda;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiendaPublicaResponseDTO {

    private UUID id;
    private String nombre;
    private String slug;
    private EstadoTienda estado;
    private String whatsapp;
    private String horario;
    private String direccion;
    private String logoUrl;
    private String colorPrimario;
    private String colorSecundario;
}
