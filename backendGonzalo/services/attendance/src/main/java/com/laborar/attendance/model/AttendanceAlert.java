package com.laborar.attendance.model;

import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Irregularidad de asistencia detectada (generada por el motor de alertas — próxima iteración).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "attendance_alert")
public class AttendanceAlert extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(name = "employee_id", columnDefinition = "uuid", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoAlerta tipo;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 500)
    private String detalle;

    @Column(length = 500)
    private String justificacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAlerta estado = EstadoAlerta.ACTIVA;

    @Column(name = "attendance_record_id", columnDefinition = "uuid")
    private UUID attendanceRecordId;
}
