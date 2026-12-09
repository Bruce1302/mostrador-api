package com.project.mostrador_api.dto.productoDTO;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoResponseDTO {

    private UUID id;
    private UUID tiendaId;
    private UUID categoriaId;
    private String categoriaNombre;
    private String nombre;
    private BigDecimal precio;
    private String descripcionCorta;
    private String tallas;
    private String colores;
    private String sabores;
    private String medidas;
    private String tamanos;
    private String material;
    private String detallesExtra;
    private Boolean disponible;
    private Boolean destacado;
    private List<String> imagenes;
}
