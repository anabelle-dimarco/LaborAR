package com.laborar.attendance.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Horario mensual de un empleado (por empleado, jornada flexible día a día).
 * Guarda la zona horaria (snapshot desde MS-1) para poder calcular tarde/ausente localmente.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "work_schedule",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "anio", "mes"}))
public class WorkSchedule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    /** Empleado (ref a MS-1, sin FK física entre bases de microservicios). */
    @Column(name = "employee_id", columnDefinition = "uuid", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private int anio;

    /** Mes 1-12. */
    @Column(nullable = false)
    private int mes;

    /** Zona horaria IANA del empleado (snapshot desde MS-1). */
    @Column(name = "zona_horaria", nullable = false, length = 64)
    private String zonaHoraria;

    /** Tolerancia de tardanza en minutos (default de negocio: 30). */
    @Column(name = "tolerancia_min", nullable = false)
    private int toleranciaMin = 30;

    @OneToMany(mappedBy = "workSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkScheduleDay> dias = new ArrayList<>();
}
