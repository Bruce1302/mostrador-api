package com.project.mostrador_api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "producto_imagen",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_producto_imagen_orden",
            columnNames = {"producto_id", "orden"}
        )
    },
    indexes = {
        @Index(name = "idx_producto_imagen_producto", columnList = "producto_id, orden")
    }
)
public class ProductoImagen {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "orden", nullable = false)
    private Integer orden;

}
