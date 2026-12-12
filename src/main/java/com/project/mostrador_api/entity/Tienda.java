package com.project.mostrador_api.entity;
import com.project.mostrador_api.enums.EstadoTienda;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "tienda",
    indexes = {
        @Index(name = "idx_tienda_slug", columnList = "slug", unique = true),
        @Index(name = "idx_tienda_estado", columnList = "estado"),
        @Index(name = "idx_tienda_codigo", columnList = "codigo_tienda", unique = true)
    }
)
public class Tienda extends AuditoriaBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_tienda", nullable = false, unique = true)
    private String codigoTienda;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    @Builder.Default
    private EstadoTienda estado = EstadoTienda.ACTIVA;

    @Column(name = "whatsapp", nullable = false, length = 25)
    private String whatsapp;

    @Column(name = "horario", length = 150)
    private String horario;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "color_primario", length = 20)
    @Builder.Default
    private String colorPrimario = "#0F172A";

    @Column(name = "color_secundario", length = 20)
    @Builder.Default
    private String colorSecundario = "#F59E0B";
}
