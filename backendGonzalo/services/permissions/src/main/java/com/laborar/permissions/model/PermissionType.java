package com.laborar.permissions.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Tipo de permiso (catálogo parametrizable). Cada tipo define cómo se comporta el permiso.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permission_type")
public class PermissionType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    /** Si consume días del banco de días de permiso (LeaveBalance). Vacaciones = false. */
    @Column(name = "consume_dias", nullable = false)
    private boolean consumeDias;

    /** Si las horas del permiso deben recuperarse. */
    @Column(nullable = false)
    private boolean recuperable;

    /** Si requiere adjuntar un justificativo (documento en MS-1). */
    @Column(name = "requiere_adjunto", nullable = false)
    private boolean requiereAdjunto;

    /** Si puede auto-aprobarse cuando se pide con ≥48h de antelación. */
    @Column(name = "auto_aprobable", nullable = false)
    private boolean autoAprobable;

    @Column(nullable = false)
    private boolean activo = true;
}
