package com.laborar.attendance.model;

import com.laborar.attendance.model.enums.MotivoDia;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Un día concreto del horario mensual: si es laborable, sus horas pactadas y el motivo.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "work_schedule_day")
public class WorkScheduleDay {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_schedule_id", nullable = false)
    private WorkSchedule workSchedule;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "es_laborable", nullable = false)
    private boolean esLaborable;

    /** Hora de entrada pactada (local). Null si no laborable. */
    @Column(name = "hora_entrada")
    private LocalTime horaEntrada;

    /** Hora de salida pactada (local). Null si no laborable. */
    @Column(name = "hora_salida")
    private LocalTime horaSalida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MotivoDia motivo = MotivoDia.NORMAL;
}
