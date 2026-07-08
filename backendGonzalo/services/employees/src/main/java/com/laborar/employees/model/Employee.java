package com.laborar.employees.model;

import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.model.enums.Modalidad;
import com.laborar.employees.model.enums.Pais;
import com.laborar.employees.model.enums.Turno;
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
import java.util.UUID;

/**
 * Empleado — entidad núcleo del sistema y identidad maestra referenciada por el resto de MS.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employee")
public class Employee extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String legajo;

    @Column(name = "nombre_completo", nullable = false, length = 160)
    private String nombreCompleto;

    @Column(length = 120)
    private String cargo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private Area area;

    /** Supervisor directo (auto-referencia: jerarquía de mando). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private Employee supervisor;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Modalidad modalidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEmpleado estado = EstadoEmpleado.ACTIVO;

    @Column(length = 20)
    private String dni;

    @Column(length = 20)
    private String cuil;

    @Column(unique = true, length = 160)
    private String email;

    @Column(length = 40)
    private String telefono;

    @Column(length = 120)
    private String ubicacion;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(length = 120)
    private String equipo;

    // ---- Ubicación / zona horaria (para el cálculo de asistencia en MS-2) ----
    @Enumerated(EnumType.STRING)
    @Column(length = 3)
    private Pais pais;

    /** Zona horaria IANA. Se deriva del país si no se especifica; admite override. */
    @Column(name = "zona_horaria", length = 64)
    private String zonaHoraria;

    // ---- Datos de contrato ----
    @Column(name = "horas_semanales")
    private Integer horasSemanales;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Turno turno;
}
