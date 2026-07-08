package com.laborar.permissions.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Evento de recuperación de horas de un permiso: qué día y cuántas horas recuperó el empleado.
 * La fecha PUEDE ser sábado/domingo (la recuperación sí se permite en fin de semana).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "recuperacion_horas")
public class RecuperacionHoras extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permission_request_id", nullable = false)
    private PermissionRequest permissionRequest;

    /** Día en que se recuperaron las horas (puede ser fin de semana). */
    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private int horas;

    /** Supervisor que registró la recuperación (ref a MS-1, opcional hasta tener auth). */
    @Column(name = "registrado_por_id", columnDefinition = "uuid")
    private UUID registradoPorId;
}
