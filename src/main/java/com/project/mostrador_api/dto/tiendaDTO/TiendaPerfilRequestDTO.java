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
public class TiendaPerfilRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El slug es obligatorio")
    @Pattern(
        regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
        message = "El slug solo puede contener letras minúsculas, números y guiones medios"
    )
    private String slug;

    private EstadoTienda estado;

    @NotBlank(message = "El número de WhatsApp es obligatorio")
    private String whatsapp;

    private String horario;

    private String direccion;

    @Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "El color primario debe ser un código hexadecimal válido"
    )
    private String colorPrimario;

    @Pattern(
        regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$",
        message = "El color secundario debe ser un código hexadecimal válido"
    )
    private String colorSecundario;
}
