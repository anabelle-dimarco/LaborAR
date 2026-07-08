package com.laborar.permissions.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Banco de días de permiso de un empleado por año. Lo carga RRHH; el sistema descuenta al aprobar.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "leave_balance",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "anio"}))
public class LeaveBalance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(name = "employee_id", columnDefinition = "uuid", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private int anio;

    @Column(name = "dias_total_anual", nullable = false)
    private int diasTotalAnual;

    @Column(name = "dias_consumidos", nullable = false)
    private int diasConsumidos = 0;

    /** Días disponibles = total - consumidos (calculado, no se persiste). */
    @Transient
    public int getDiasDisponibles() {
        return diasTotalAnual - diasConsumidos;
    }
}
