package com.project.mostrador_api.dto.categoriaDTO;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaResponseDTO {

    private UUID id;
    private UUID tiendaId;
    private String nombre;

}
