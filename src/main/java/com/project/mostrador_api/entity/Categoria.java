package com.project.mostrador_api.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;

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
    name = "categoria",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_categoria_tienda_nombre",
            columnNames = {"tienda_id", "nombre"}
        )
    },
    indexes = {
        @Index(name = "idx_categoria_tienda", columnList = "tienda_id")
    }
)
public class Categoria extends AuditoriaBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tienda_id", nullable = false)
    private Tienda tienda;

    @Column(name = "nombre", nullable = false)
    private String nombre;
}
