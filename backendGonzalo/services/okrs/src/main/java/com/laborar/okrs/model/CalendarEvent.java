package com.laborar.okrs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Evento del calendario de tareas (agenda). Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "calendar_event")
public class CalendarEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    /** Tarea vinculada (opcional, ref lógica a task.id). */
    @Column(name = "task_id", columnDefinition = "uuid")
    private UUID taskId;

    /** Agenda de qué empleado (opcional, ref a MS-1). */
    @Column(name = "employee_id", columnDefinition = "uuid")
    private UUID employeeId;
}
