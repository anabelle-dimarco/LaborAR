package com.laborar.employees.model;

import com.laborar.employees.model.enums.AreaNivel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Área / unidad organizacional. Jerárquica mediante auto-referencia ({@code parent}),
 * soporta el organigrama de 3 niveles (DIRECCION → SUPERVISION → SUBAREA).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "area")
public class Area extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nombre;

    /** Área padre en la jerarquía (null = raíz / Dirección). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Area parent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AreaNivel nivel;

    /**
     * Líder del área (soft-ref a {@code employee.id}). Se modela como UUID y no como relación JPA
     * para evitar el ciclo Employee→Area→Employee en el mapeo.
     */
    @Column(name = "lider_empleado_id", columnDefinition = "uuid")
    private UUID liderEmpleadoId;

    @Column(length = 500)
    private String descripcion;
}
