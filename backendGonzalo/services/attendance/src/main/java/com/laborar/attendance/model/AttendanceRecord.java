package com.laborar.attendance.model;

import com.laborar.attendance.model.enums.EstadoAsistencia;
import com.laborar.attendance.model.enums.FuenteMarca;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Registro de fichaje diario (una fila por empleado por día).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "attendance_record",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "fecha"}))
public class AttendanceRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(name = "employee_id", columnDefinition = "uuid", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_entrada")
    private LocalTime horaEntrada;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuente_entrada", length = 20)
    private FuenteMarca fuenteEntrada;

    @Column(name = "hora_salida")
    private LocalTime horaSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuente_salida", length = 20)
    private FuenteMarca fuenteSalida;

    /** Minutos netos trabajados = (salida - entrada) - suma de breaks. Se calcula al fichar salida. */
    @Column(name = "total_minutos")
    private Integer totalMinutos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAsistencia estado = EstadoAsistencia.SIN_MARCAR;

    @Column(length = 500)
    private String observaciones;

    @Column(length = 500)
    private String justificacion;

    /** Permiso asociado si el día es AUSENTE_JUST (ref a MS-3, sin FK). */
    @Column(name = "permiso_id", columnDefinition = "uuid")
    private UUID permisoId;

    /** Quién generó/cargó el registro (empleado que fichó, o RRHH en carga manual). */
    @Column(name = "created_by", columnDefinition = "uuid")
    private UUID createdBy;

    @OneToMany(mappedBy = "attendanceRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("inicio ASC")
    private List<AttendanceBreak> breaks = new ArrayList<>();
}
