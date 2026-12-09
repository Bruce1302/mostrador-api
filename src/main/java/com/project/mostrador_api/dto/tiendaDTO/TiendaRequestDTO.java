package com.project.mostrador_api.dto.tiendaDTO;

import com.project.mostrador_api.enums.EstadoTienda;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiendaRequestDTO {

    @NotBlank(message = "El codigo de tienda es obligatorio")
    private String codigoTienda;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El slug es obligatorio")
    private String slug;

    private EstadoTienda estado;

    @NotBlank(message = "El numero de WhatsApp es obligatorio")
    private String whatsapp;

    private String horario;

    private String direccion;

    private String logoUrl;

    @Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "El color primario debe ser un codigo hexadecimal valido"
    )
    private String colorPrimario;

    @Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "El color secundario debe ser un codigo hexadecimal valido"
    )
    private String colorSecundario;
}

