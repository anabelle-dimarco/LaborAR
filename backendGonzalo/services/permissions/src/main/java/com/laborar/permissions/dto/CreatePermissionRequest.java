package com.laborar.permissions.dto;

import com.laborar.permissions.model.enums.DuracionPermiso;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Solicitud de un permiso (empleado). Capa: dto (contrato).
 * El empleado solicitante sale del JWT, no del body. Según la duración: HORAS/DIA_COMPLETO usan una
 * fecha; VARIOS_DIAS usa el rango desde/hasta.
 */
public record CreatePermissionRequest(
        @NotNull(message = "El tipo de permiso es obligatorio")
        UUID tipoId,

        @NotNull(message = "La duración es obligatoria")
        DuracionPermiso duracion,

        @NotNull(message = "La fecha desde es obligatoria")
        LocalDate fechaDesde,

        /** Solo para VARIOS_DIAS. Si no viene, se asume = fechaDesde. */
        LocalDate fechaHasta,

        /** Requerido para duración HORAS. */
        Integer horasSolicitadas,

        String detalles,

        /** Referencia al documento justificativo cargado en MS-1. */
        UUID adjuntoDocumentId
) {
}
