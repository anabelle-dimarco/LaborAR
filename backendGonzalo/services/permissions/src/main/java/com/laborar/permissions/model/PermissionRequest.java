package com.laborar.permissions.model;

import com.laborar.permissions.model.enums.DuracionPermiso;
import com.laborar.permissions.model.enums.EstadoPermiso;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Solicitud de permiso/ausencia. Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permission_request")
public class PermissionRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(name = "employee_id", columnDefinition = "uuid", nullable = false)
    private UUID employeeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_id", nullable = false)
    private PermissionType tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DuracionPermiso duracion;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta", nullable = false)
    private LocalDate fechaHasta;

    /** Solo para duración HORAS. */
    @Column(name = "horas_solicitadas")
    private Integer horasSolicitadas;

    @Column(length = 1000)
    private String detalles;

    // ---- Recuperación de horas ----
    @Column(name = "horas_a_recuperar")
    private Integer horasARecuperar;

    @Column(name = "horas_recuperadas", nullable = false)
    private int horasRecuperadas = 0;

    /** Días hábiles consumidos del banco (se calcula al aprobar, si el tipo consume días). */
    @Column(name = "dias_consumidos")
    private Integer diasConsumidos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPermiso estado = EstadoPermiso.PENDIENTE;

    @Column(name = "aprobador_id", columnDefinition = "uuid")
    private UUID aprobadorId;

    @Column(name = "motivo_rechazo", length = 500)
    private String motivoRechazo;

    /** Referencia al documento justificativo en MS-1 (sin FK física). */
    @Column(name = "adjunto_document_id", columnDefinition = "uuid")
    private UUID adjuntoDocumentId;

    /** Historial de eventos de recuperación de horas (qué día y cuántas). */
    @OneToMany(mappedBy = "permissionRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha ASC")
    private List<RecuperacionHoras> recuperaciones = new ArrayList<>();
}
