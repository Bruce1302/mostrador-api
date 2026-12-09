package com.project.mostrador_api.dto.productoDTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoRequestDTO {

    private UUID categoriaId;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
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
