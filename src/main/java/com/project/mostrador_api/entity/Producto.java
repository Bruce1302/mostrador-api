package com.project.mostrador_api.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;
import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Filter(name = "tenantFilter", condition = "tienda_id = :tenantId")
@Table(
    name = "producto",
    indexes = {
        @Index(name = "idx_producto_tienda", columnList = "tienda_id"),
        @Index(name = "idx_producto_categoria", columnList = "categoria_id"),
        @Index(
            name = "idx_producto_vitrina",
            columnList = "tienda_id, activo, disponible, destacado, fecha_creacion"
        )
    }
)
public class Producto extends AuditoriaBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tienda_id", nullable = false)
    private Tienda tienda;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "categoria_id", nullable = true)
    private Categoria categoria;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "descripcion_corta")
    private String descripcionCorta;

    @Column(name = "tallas")
    private String tallas;

    @Column(name = "colores")
    private String colores;

    @Column(name = "medidas")
    private String medidas;

    @Column(name = "tamanos")
    private String tamanos;

    @Column(name = "material")
    private String material;

    @Column(name = "sabores")
    private String sabores;

    @Column(name = "detalles_extra")
    private String detallesExtra;

    @Column(name = "disponible", nullable = false)
    @Builder.Default
    private Boolean disponible = true;

    @Column(name = "destacado", nullable = false)
    @Builder.Default
    private Boolean destacado = false;
}
